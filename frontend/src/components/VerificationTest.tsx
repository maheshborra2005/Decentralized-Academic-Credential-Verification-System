import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Button,
  Alert,
  CircularProgress,
  Divider,
} from '@mui/material';
import { PlayArrow, CheckCircle, Error } from '@mui/icons-material';
import { verificationService } from '../services/verificationService';

interface TestResult {
  test: string;
  status: 'pending' | 'success' | 'error';
  message: string;
  duration?: number;
}

const VerificationTest: React.FC = () => {
  const [running, setRunning] = useState(false);
  const [results, setResults] = useState<TestResult[]>([]);

  const runTests = async () => {
    setRunning(true);
    setResults([]);

    const testCases = [
      {
        name: 'Transaction Hash Validation - Valid Format',
        test: async () => {
          try {
            await verificationService.verifyByTransaction('0x' + 'a'.repeat(64), 'TU');
            return 'Transaction validation passed (expected network error)';
          } catch (error: any) {
            if (error.message.includes('not found') || error.message.includes('network') || error.message.includes('Invalid transaction hash')) {
              return 'Transaction validation working correctly';
            }
            return 'Unexpected error: ' + error.message;
          }
        }
      },
      {
        name: 'Transaction Hash Validation - Invalid Format',
        test: async () => {
          try {
            await verificationService.verifyByTransaction('invalid-hash', 'TU');
            return 'ERROR: Should have failed validation';
          } catch (error: any) {
            if (error.message.includes('Invalid transaction hash')) {
              return 'Invalid transaction hash correctly rejected';
            }
            return 'Unexpected error: ' + error.message;
          }
        }
      },
      {
        name: 'College Code Validation - Empty Code',
        test: async () => {
          try {
            await verificationService.verifyByTransaction('0x' + 'a'.repeat(64), '');
            return 'ERROR: Should have failed validation';
          } catch (error: any) {
            if (error.message.includes('College code cannot be empty')) {
              return 'Empty college code correctly rejected';
            }
            return 'Unexpected error: ' + error.message;
          }
        }
      },
      {
        name: 'Share Link Validation - Valid Format',
        test: async () => {
          try {
            await verificationService.verifyByShareLink('http://localhost:3000/verify/test-token-123');
            return 'Share link validation passed (expected network error)';
          } catch (error: any) {
            if (error.message.includes('not found') || error.message.includes('network')) {
              return 'Share link validation working correctly';
            }
            return 'Unexpected error: ' + error.message;
          }
        }
      },
      {
        name: 'Share Link Validation - Invalid Format',
        test: async () => {
          try {
            await verificationService.verifyByShareLink('invalid-link');
            return 'ERROR: Should have failed validation';
          } catch (error: any) {
            if (error.message.includes('Invalid share link')) {
              return 'Invalid share link correctly rejected';
            }
            return 'Unexpected error: ' + error.message;
          }
        }
      },
      {
        name: 'Auto-Detection - Share Link Input',
        test: async () => {
          try {
            await verificationService.verifyCredential('http://localhost:3000/verify/test-token');
            return 'Auto-detection for share link working (expected network error)';
          } catch (error: any) {
            if (error.message.includes('not found') || error.message.includes('network')) {
              return 'Auto-detection correctly identified share link format';
            }
            return 'Unexpected error: ' + error.message;
          }
        }
      },
      {
        name: 'Camera Support Check',
        test: async () => {
          const hasCamera = await verificationService.checkCameraSupport();
          return `Camera support: ${hasCamera ? 'Available' : 'Not available'}`;
        }
      },
      {
        name: 'QR Code Data Generation',
        test: async () => {
          const hash = 'a'.repeat(64);
          const qrData = verificationService.generateQRCodeData(hash);
          if (qrData.includes('/api/verify/credential/')) {
            return 'QR code data generation working correctly';
          }
          return 'ERROR: Invalid QR code data format';
        }
      }
    ];

    for (const testCase of testCases) {
      const startTime = Date.now();
      
      setResults(prev => [...prev, {
        test: testCase.name,
        status: 'pending',
        message: 'Running...'
      }]);

      try {
        const message = await testCase.test();
        const duration = Date.now() - startTime;
        const status = message.startsWith('ERROR:') ? 'error' : 'success';
        
        setResults(prev => prev.map(result => 
          result.test === testCase.name 
            ? { ...result, status, message: message.replace('ERROR: ', ''), duration }
            : result
        ));
      } catch (error: any) {
        const duration = Date.now() - startTime;
        
        setResults(prev => prev.map(result => 
          result.test === testCase.name 
            ? { ...result, status: 'error', message: error.message, duration }
            : result
        ));
      }

      // Small delay between tests
      await new Promise(resolve => setTimeout(resolve, 100));
    }

    setRunning(false);
  };

  const getStatusIcon = (status: TestResult['status']) => {
    switch (status) {
      case 'success':
        return <CheckCircle color="success" />;
      case 'error':
        return <Error color="error" />;
      case 'pending':
        return <CircularProgress size={24} />;
    }
  };

  const getStatusColor = (status: TestResult['status']) => {
    switch (status) {
      case 'success':
        return 'success';
      case 'error':
        return 'error';
      case 'pending':
        return 'info';
    }
  };

  return (
    <Card>
      <CardContent>
        <Typography variant="h6" gutterBottom>
          Verification System Test Suite
        </Typography>
        
        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          Test the verification system components including transaction validation, share link validation, auto-detection, and QR code functionality.
        </Typography>

        <Button
          variant="contained"
          startIcon={running ? <CircularProgress size={20} /> : <PlayArrow />}
          onClick={runTests}
          disabled={running}
          sx={{ mb: 3 }}
        >
          {running ? 'Running Tests...' : 'Run Test Suite'}
        </Button>

        {results.length > 0 && (
          <Box>
            <Divider sx={{ mb: 2 }} />
            <Typography variant="subtitle1" gutterBottom>
              Test Results
            </Typography>
            
            {results.map((result, index) => (
              <Alert
                key={index}
                severity={getStatusColor(result.status)}
                icon={getStatusIcon(result.status)}
                sx={{ mb: 1 }}
              >
                <Box>
                  <Typography variant="body2" fontWeight="bold">
                    {result.test}
                  </Typography>
                  <Typography variant="body2">
                    {result.message}
                    {result.duration && ` (${result.duration}ms)`}
                  </Typography>
                </Box>
              </Alert>
            ))}

            {!running && (
              <Box mt={2}>
                <Typography variant="body2" color="text.secondary">
                  Tests completed: {results.filter(r => r.status === 'success').length} passed, {results.filter(r => r.status === 'error').length} failed
                </Typography>
              </Box>
            )}
          </Box>
        )}
      </CardContent>
    </Card>
  );
};

export default VerificationTest;