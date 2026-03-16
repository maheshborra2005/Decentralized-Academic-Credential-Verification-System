import React, { useState } from 'react';
import {
  Box,
  Container,
  Typography,
  Paper,
  Alert,
  Divider,
} from '@mui/material';
import VerificationForm from './verification/VerificationForm';
import VerificationResult from './verification/VerificationResult';
import { VerificationResponse } from '../types';

const VerificationDemo: React.FC = () => {
  const [verificationResult, setVerificationResult] = useState<VerificationResponse | null>(null);

  const handleVerificationResult = (result: VerificationResponse) => {
    setVerificationResult(result);
  };

  const handleBackToForm = () => {
    setVerificationResult(null);
  };

  return (
    <Container maxWidth="md" sx={{ py: 4 }}>
      <Typography variant="h3" component="h1" gutterBottom align="center">
        Academic Credential Verification
      </Typography>
      
      <Typography variant="h6" color="text.secondary" align="center" sx={{ mb: 4 }}>
        Verify the authenticity of academic credentials using blockchain technology
      </Typography>

      <Paper elevation={3} sx={{ p: 3, mb: 3 }}>
        <Alert severity="info" sx={{ mb: 3 }}>
          <Typography variant="body2">
            <strong>New Verification Method Available!</strong><br />
            You can now verify credentials using just the transaction hash and college code. 
            This is the recommended method as it doesn't require storing sensitive data.
          </Typography>
        </Alert>

        <Divider sx={{ mb: 3 }} />

        {!verificationResult ? (
          <VerificationForm onVerificationResult={handleVerificationResult} />
        ) : (
          <VerificationResult 
            result={verificationResult} 
            onBack={handleBackToForm}
          />
        )}
      </Paper>

      <Paper elevation={1} sx={{ p: 2, bgcolor: 'grey.50' }}>
        <Typography variant="h6" gutterBottom>
          How to Use
        </Typography>
        <Typography variant="body2" component="div">
          <strong>Transaction + College Code (Recommended):</strong>
          <ul>
            <li>Enter the blockchain transaction hash (starts with 0x)</li>
            <li>Enter the college/university code (e.g., TU, MIT, etc.)</li>
            <li>Click "Verify Credential" to check authenticity</li>
          </ul>
          
          <strong>Other Methods:</strong>
          <ul>
            <li><strong>Hash Verification:</strong> Use the original credential hash if available</li>
            <li><strong>Share Link:</strong> Use a shareable link provided by the credential holder</li>
            <li><strong>QR Code:</strong> Scan a QR code containing credential information</li>
          </ul>
        </Typography>
      </Paper>
    </Container>
  );
};

export default VerificationDemo;