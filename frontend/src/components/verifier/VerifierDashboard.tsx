import React, { useState, useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Grid,
  Chip,
  Button,
  Alert,
  CircularProgress,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  IconButton,
  Tooltip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  InputAdornment,
} from '@mui/material';
import {
  Verified,
  Search,
  History,
  Analytics,
  QrCodeScanner,
  Visibility,
  Download,
} from '@mui/icons-material';
import { verificationService } from '../../services/verificationService';
import { VerificationResponse } from '../../types';
import VerificationResult from '../verification/VerificationResult';
import QRCodeScanner from '../verification/QRCodeScanner';

interface VerificationHistory {
  id: number;
  credentialHash: string;
  status: string;
  verificationDate: string;
  ipAddress: string;
  studentName?: string;
  issuerName?: string;
}

const VerifierDashboard: React.FC = () => {
  const [verificationResult, setVerificationResult] = useState<VerificationResponse | null>(null);
  const [verificationHistory, setVerificationHistory] = useState<VerificationHistory[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [searchInput, setSearchInput] = useState('');
  const [showScanner, setShowScanner] = useState(false);
  const [showHistory, setShowHistory] = useState(false);
  const [stats, setStats] = useState({
    totalVerifications: 0,
    successfulVerifications: 0,
    failedVerifications: 0,
    todayVerifications: 0,
  });

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      // Load verification statistics
      // In a real implementation, you'd have an endpoint for verifier statistics
      setStats({
        totalVerifications: 156,
        successfulVerifications: 142,
        failedVerifications: 14,
        todayVerifications: 23,
      });

      // Load recent verification history
      // In a real implementation, you'd have an endpoint for verifier history
      setVerificationHistory([
        {
          id: 1,
          credentialHash: 'a1b2c3d4e5f6...',
          status: 'VERIFIED',
          verificationDate: new Date().toISOString(),
          ipAddress: '192.168.1.100',
          studentName: 'John Doe',
          issuerName: 'Tech University',
        },
        {
          id: 2,
          credentialHash: 'f6e5d4c3b2a1...',
          status: 'NOT_FOUND',
          verificationDate: new Date(Date.now() - 3600000).toISOString(),
          ipAddress: '192.168.1.101',
        },
      ]);
    } catch (error) {
      console.error('Failed to load dashboard data:', error);
    }
  };

  const handleVerification = async (input: string) => {
    if (!input.trim()) {
      setError('Please enter a credential hash or share link');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const result = await verificationService.verifyCredential(input.trim());
      setVerificationResult(result);
      
      // Refresh dashboard data after verification
      loadDashboardData();
    } catch (err: any) {
      setError(err.message || 'Verification failed. Please check the input and try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleQRCodeScan = (data: string) => {
    setShowScanner(false);
    handleVerification(data);
  };

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    handleVerification(searchInput);
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString();
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'VERIFIED':
        return 'success';
      case 'REVOKED':
        return 'error';
      case 'NOT_FOUND':
      case 'INVALID':
        return 'warning';
      default:
        return 'default';
    }
  };

  if (verificationResult) {
    return (
      <VerificationResult
        result={verificationResult}
        onBack={() => setVerificationResult(null)}
      />
    );
  }

  return (
    <Box>
      <Typography variant="h4" component="h1" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
        <Verified color="primary" sx={{ fontSize: 40 }} />
        Verifier Dashboard
      </Typography>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {/* Statistics Cards */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Typography variant="h4" color="primary">
                {stats.totalVerifications}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Total Verifications
              </Typography>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Typography variant="h4" color="success.main">
                {stats.successfulVerifications}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Successful
              </Typography>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Typography variant="h4" color="error.main">
                {stats.failedVerifications}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Failed
              </Typography>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Typography variant="h4" color="info.main">
                {stats.todayVerifications}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Today
              </Typography>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Quick Verification */}
      <Card sx={{ mb: 4 }}>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Quick Verification
          </Typography>
          
          <Box component="form" onSubmit={handleSearchSubmit} sx={{ mb: 2 }}>
            <TextField
              fullWidth
              label="Credential Hash or Share Link"
              placeholder="Enter credential hash or paste share link"
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              disabled={loading}
              InputProps={{
                endAdornment: (
                  <InputAdornment position="end">
                    <Button
                      type="submit"
                      variant="contained"
                      disabled={loading || !searchInput.trim()}
                      startIcon={loading ? <CircularProgress size={20} /> : <Search />}
                    >
                      Verify
                    </Button>
                  </InputAdornment>
                ),
              }}
            />
          </Box>

          <Box display="flex" gap={2}>
            <Button
              variant="outlined"
              startIcon={<QrCodeScanner />}
              onClick={() => setShowScanner(true)}
              disabled={loading}
            >
              Scan QR Code
            </Button>
            
            <Button
              variant="outlined"
              startIcon={<History />}
              onClick={() => setShowHistory(true)}
            >
              View History
            </Button>
            
            <Button
              variant="outlined"
              startIcon={<Analytics />}
              onClick={() => {/* Open analytics */}}
            >
              Analytics
            </Button>
          </Box>
        </CardContent>
      </Card>

      {/* Recent Verifications */}
      <Card>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Recent Verifications
          </Typography>
          
          <TableContainer component={Paper} variant="outlined">
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Credential Hash</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Student</TableCell>
                  <TableCell>Issuer</TableCell>
                  <TableCell>Date</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {verificationHistory.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={6} align="center">
                      <Typography variant="body2" color="text.secondary">
                        No recent verifications
                      </Typography>
                    </TableCell>
                  </TableRow>
                ) : (
                  verificationHistory.map((verification) => (
                    <TableRow key={verification.id} hover>
                      <TableCell>
                        <Typography variant="body2" fontFamily="monospace">
                          {verification.credentialHash}
                        </Typography>
                      </TableCell>
                      <TableCell>
                        <Chip
                          label={verification.status}
                          color={getStatusColor(verification.status) as any}
                          size="small"
                        />
                      </TableCell>
                      <TableCell>
                        {verification.studentName || '-'}
                      </TableCell>
                      <TableCell>
                        {verification.issuerName || '-'}
                      </TableCell>
                      <TableCell>
                        {formatDate(verification.verificationDate)}
                      </TableCell>
                      <TableCell align="right">
                        <Tooltip title="View Details">
                          <IconButton
                            size="small"
                            onClick={() => handleVerification(verification.credentialHash)}
                          >
                            <Visibility />
                          </IconButton>
                        </Tooltip>
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </TableContainer>
        </CardContent>
      </Card>

      {/* QR Scanner Dialog */}
      <Dialog open={showScanner} onClose={() => setShowScanner(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Scan QR Code</DialogTitle>
        <DialogContent>
          <QRCodeScanner
            onScan={handleQRCodeScan}
            onClose={() => setShowScanner(false)}
          />
        </DialogContent>
      </Dialog>

      {/* History Dialog */}
      <Dialog open={showHistory} onClose={() => setShowHistory(false)} maxWidth="lg" fullWidth>
        <DialogTitle>Verification History</DialogTitle>
        <DialogContent>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Complete history of all verification attempts
          </Typography>
          
          <TableContainer component={Paper} variant="outlined">
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Date</TableCell>
                  <TableCell>Credential Hash</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Student</TableCell>
                  <TableCell>Issuer</TableCell>
                  <TableCell>IP Address</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {verificationHistory.map((verification) => (
                  <TableRow key={verification.id} hover>
                    <TableCell>
                      {formatDate(verification.verificationDate)}
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" fontFamily="monospace">
                        {verification.credentialHash}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Chip
                        label={verification.status}
                        color={getStatusColor(verification.status) as any}
                        size="small"
                      />
                    </TableCell>
                    <TableCell>
                      {verification.studentName || '-'}
                    </TableCell>
                    <TableCell>
                      {verification.issuerName || '-'}
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" fontFamily="monospace">
                        {verification.ipAddress}
                      </Typography>
                    </TableCell>
                    <TableCell align="right">
                      <Tooltip title="View Details">
                        <IconButton
                          size="small"
                          onClick={() => {
                            setShowHistory(false);
                            handleVerification(verification.credentialHash);
                          }}
                        >
                          <Visibility />
                        </IconButton>
                      </Tooltip>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setShowHistory(false)}>Close</Button>
          <Button startIcon={<Download />} variant="outlined">
            Export History
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default VerifierDashboard;