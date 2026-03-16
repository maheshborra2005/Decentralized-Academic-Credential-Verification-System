import React, { useState, useEffect } from 'react';
import {
  Container,
  Box,
  Typography,
  AppBar,
  Toolbar,
  Button,
  TextField,
  InputAdornment,
  IconButton,
  Tooltip,
  Alert,
  Fab,
  Card,
  CardContent,
  Grid,
  Zoom,
  Fade,
} from '@mui/material';
import { 
  Verified, 
  Home, 
  Search, 
  ContentPaste, 
  Speed,
  Security,
  VerifiedUser,
  Timeline,
  QrCodeScanner,
  Link as LinkIcon,
  Receipt,
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import VerificationForm from '../components/verification/VerificationForm';
import VerificationResult from '../components/verification/VerificationResult';
import VerificationTest from '../components/VerificationTest';
import { verificationService } from '../services/verificationService';
import { VerificationResponse } from '../types';

const VerificationPage: React.FC = () => {
  const [verificationResult, setVerificationResult] = useState<VerificationResponse | null>(null);
  const [quickInput, setQuickInput] = useState('');
  const [quickLoading, setQuickLoading] = useState(false);
  const [quickError, setQuickError] = useState<string | null>(null);
  const [showQuickVerify, setShowQuickVerify] = useState(false);
  const [showTestSuite, setShowTestSuite] = useState(false);
  const navigate = useNavigate();

  // Check if user has something in clipboard on page load
  useEffect(() => {
    checkClipboardForCredential();
  }, []);

  const checkClipboardForCredential = async () => {
    try {
      if (navigator.clipboard && navigator.clipboard.readText) {
        const clipboardText = await navigator.clipboard.readText();
        if (clipboardText && (
          clipboardText.length === 64 && /^[a-fA-F0-9]+$/.test(clipboardText) || // Hash
          clipboardText.includes('/verify/') || // Share link
          clipboardText.includes('credential') // Potential credential data
        )) {
          setQuickInput(clipboardText);
          setShowQuickVerify(true);
        }
      }
    } catch (error) {
      // Ignore clipboard access errors
    }
  };

  const handleQuickVerify = async () => {
    if (!quickInput.trim()) {
      setQuickError('Please enter a credential hash or share link');
      return;
    }

    setQuickLoading(true);
    setQuickError(null);

    try {
      const result = await verificationService.verifyCredential(quickInput.trim());
      setVerificationResult(result);
      setShowQuickVerify(false);
    } catch (err: any) {
      setQuickError(err.message || 'Verification failed. Please check the input and try again.');
    } finally {
      setQuickLoading(false);
    }
  };

  const handlePasteFromClipboard = async () => {
    try {
      const text = await navigator.clipboard.readText();
      setQuickInput(text);
    } catch (error) {
      console.error('Failed to read clipboard:', error);
    }
  };

  const handleVerificationResult = (result: VerificationResponse) => {
    setVerificationResult(result);
  };

  const handleBackToForm = () => {
    setVerificationResult(null);
    setShowQuickVerify(false);
    setQuickInput('');
    setQuickError(null);
  };

  const handleGoHome = () => {
    navigate('/');
  };

  return (
    <Box sx={{ 
      minHeight: '100vh',
      background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
      position: 'relative',
      '&::before': {
        content: '""',
        position: 'absolute',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        background: `
          radial-gradient(circle at 20% 80%, rgba(120, 119, 198, 0.3) 0%, transparent 50%),
          radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.15) 0%, transparent 50%),
          radial-gradient(circle at 40% 40%, rgba(120, 119, 198, 0.2) 0%, transparent 50%)
        `,
        pointerEvents: 'none',
      }
    }}>
      <AppBar 
        position="static" 
        sx={{ 
          background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
          backdropFilter: 'blur(20px)',
          border: '1px solid rgba(255,255,255,0.2)',
          boxShadow: '0 8px 32px rgba(0,0,0,0.1)',
        }}
      >
        <Toolbar>
          <Verified sx={{ mr: 2, fontSize: 32 }} />
          <Typography 
            variant="h6" 
            component="div" 
            sx={{ 
              flexGrow: 1,
              fontWeight: 600,
              textShadow: '0 2px 4px rgba(0,0,0,0.3)',
            }}
          >
            Academic Credential Verification Portal
          </Typography>
          
          <Button
            color="inherit"
            startIcon={<Home />}
            onClick={handleGoHome}
            sx={{
              mr: 2,
              border: '1px solid rgba(255,255,255,0.2)',
              borderRadius: 2,
              px: 2,
              transition: 'all 0.3s ease',
              '&:hover': {
                background: 'rgba(255,255,255,0.1)',
                transform: 'translateY(-2px)',
              }
            }}
          >
            Home
          </Button>
          
          <Button
            color="inherit"
            onClick={() => setShowTestSuite(!showTestSuite)}
            sx={{
              border: '1px solid rgba(255,255,255,0.2)',
              borderRadius: 2,
              px: 2,
              transition: 'all 0.3s ease',
              '&:hover': {
                background: 'rgba(255,255,255,0.1)',
                transform: 'translateY(-2px)',
              }
            }}
          >
            {showTestSuite ? 'Hide Tests' : 'Test Suite'}
          </Button>
        </Toolbar>
      </AppBar>

      <Container maxWidth="lg" sx={{ py: 4, position: 'relative', zIndex: 1 }}>
        {/* Quick Verification Alert */}
        {showQuickVerify && !verificationResult && (
          <Fade in timeout={500}>
            <Alert 
              severity="info" 
              sx={{ 
                mb: 3,
                background: 'linear-gradient(135deg, rgba(33, 150, 243, 0.1) 0%, rgba(33, 150, 243, 0.05) 100%)',
                backdropFilter: 'blur(20px)',
                border: '1px solid rgba(33, 150, 243, 0.3)',
                borderRadius: 3,
                color: 'white',
                '& .MuiAlert-icon': { color: '#2196f3' }
              }}
              action={
                <Box display="flex" gap={1}>
                  <Button 
                    color="inherit" 
                    size="small" 
                    onClick={handleQuickVerify}
                    disabled={quickLoading}
                    sx={{ 
                      color: 'white',
                      border: '1px solid rgba(255,255,255,0.3)',
                      '&:hover': { background: 'rgba(255,255,255,0.1)' }
                    }}
                  >
                    Verify Now
                  </Button>
                  <Button 
                    color="inherit" 
                    size="small" 
                    onClick={() => setShowQuickVerify(false)}
                    sx={{ 
                      color: 'white',
                      '&:hover': { background: 'rgba(255,255,255,0.1)' }
                    }}
                  >
                    Dismiss
                  </Button>
                </Box>
              }
            >
              <Typography variant="body2" sx={{ fontWeight: 500 }}>
                🎯 Detected potential credential data in clipboard. Click "Verify Now" for quick verification.
              </Typography>
            </Alert>
          </Fade>
        )}

        {/* Quick Verification Input */}
        {showQuickVerify && !verificationResult && (
          <Zoom in timeout={600}>
            <Card sx={{ 
              mb: 4,
              background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
              backdropFilter: 'blur(20px)',
              border: '1px solid rgba(255,255,255,0.2)',
              borderRadius: 3,
            }}>
              <CardContent sx={{ p: 3 }}>
                <Typography variant="h6" gutterBottom sx={{ color: 'white', fontWeight: 600 }}>
                  ⚡ Quick Verification
                </Typography>
                <TextField
                  fullWidth
                  label="Credential Hash or Share Link"
                  placeholder="Paste credential hash or share link here"
                  value={quickInput}
                  onChange={(e) => setQuickInput(e.target.value)}
                  disabled={quickLoading}
                  error={!!quickError}
                  helperText={quickError}
                  sx={{
                    '& .MuiOutlinedInput-root': {
                      backgroundColor: 'rgba(255,255,255,0.1)',
                      backdropFilter: 'blur(10px)',
                      borderRadius: 2,
                      '& fieldset': { borderColor: 'rgba(255,255,255,0.3)' },
                      '&:hover fieldset': { borderColor: 'rgba(255,255,255,0.5)' },
                      '&.Mui-focused fieldset': { borderColor: '#64b5f6' },
                      '& input': { color: 'white' }
                    },
                    '& .MuiInputLabel-root': {
                      color: 'rgba(255,255,255,0.7)',
                      '&.Mui-focused': { color: '#64b5f6' }
                    },
                    '& .MuiFormHelperText-root': { color: 'rgba(255,255,255,0.6)' }
                  }}
                  InputProps={{
                    endAdornment: (
                      <InputAdornment position="end">
                        <Tooltip title="Paste from clipboard">
                          <IconButton 
                            onClick={handlePasteFromClipboard} 
                            disabled={quickLoading}
                            sx={{ color: 'rgba(255,255,255,0.7)' }}
                          >
                            <ContentPaste />
                          </IconButton>
                        </Tooltip>
                        <Button
                          onClick={handleQuickVerify}
                          disabled={quickLoading || !quickInput.trim()}
                          startIcon={quickLoading ? undefined : <Search />}
                          sx={{
                            ml: 1,
                            background: 'linear-gradient(135deg, #4caf50 0%, #2e7d32 100%)',
                            color: 'white',
                            '&:hover': {
                              background: 'linear-gradient(135deg, #388e3c 0%, #1b5e20 100%)',
                            }
                          }}
                        >
                          {quickLoading ? 'Verifying...' : 'Verify'}
                        </Button>
                      </InputAdornment>
                    ),
                  }}
                  onKeyPress={(e) => {
                    if (e.key === 'Enter') {
                      handleQuickVerify();
                    }
                  }}
                />
              </CardContent>
            </Card>
          </Zoom>
        )}

        {/* Enhanced Header */}
        {!verificationResult && (
          <Fade in timeout={800}>
            <Box mb={6} textAlign="center">
              <Typography 
                variant="h2" 
                component="h1" 
                gutterBottom
                sx={{
                  color: 'white',
                  fontWeight: 800,
                  textShadow: '0 4px 8px rgba(0,0,0,0.3)',
                  mb: 2,
                  background: 'linear-gradient(45deg, #fff, #e3f2fd)',
                  backgroundClip: 'text',
                  WebkitBackgroundClip: 'text',
                  WebkitTextFillColor: 'transparent',
                }}
              >
                🎓 Credential Verification Portal
              </Typography>
              <Typography 
                variant="h5" 
                sx={{ 
                  color: 'rgba(255,255,255,0.9)',
                  fontWeight: 400,
                  textShadow: '0 2px 4px rgba(0,0,0,0.2)',
                  maxWidth: 600,
                  mx: 'auto',
                  lineHeight: 1.4
                }}
              >
                Instantly verify the authenticity of academic credentials using blockchain technology
              </Typography>
            </Box>
          </Fade>
        )}

        {/* Test Suite */}
        {showTestSuite && !verificationResult && (
          <Zoom in timeout={700}>
            <Card sx={{ 
              mb: 4,
              background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
              backdropFilter: 'blur(20px)',
              border: '1px solid rgba(255,255,255,0.2)',
              borderRadius: 3,
            }}>
              <CardContent>
                <VerificationTest />
              </CardContent>
            </Card>
          </Zoom>
        )}

        {/* Main Content */}
        {verificationResult ? (
          <VerificationResult
            result={verificationResult}
            onBack={handleBackToForm}
          />
        ) : (
          <VerificationForm onVerificationResult={handleVerificationResult} />
        )}

        {/* Quick Access FAB */}
        {!showQuickVerify && !verificationResult && (
          <Fab
            color="primary"
            aria-label="quick verify"
            sx={{ 
              position: 'fixed', 
              bottom: 24, 
              right: 24,
              background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
              boxShadow: '0 8px 25px rgba(102, 126, 234, 0.4)',
              '&:hover': {
                background: 'linear-gradient(135deg, #764ba2 0%, #667eea 100%)',
                transform: 'scale(1.1)',
                boxShadow: '0 12px 35px rgba(102, 126, 234, 0.6)',
              },
              transition: 'all 0.3s ease',
            }}
            onClick={() => setShowQuickVerify(true)}
          >
            <Speed />
          </Fab>
        )}

        {/* Enhanced Information Section */}
        {!verificationResult && (
          <Fade in timeout={1000}>
            <Box mt={8}>
              <Typography 
                variant="h4" 
                gutterBottom 
                align="center"
                sx={{
                  color: 'white',
                  fontWeight: 700,
                  textShadow: '0 2px 4px rgba(0,0,0,0.3)',
                  mb: 4
                }}
              >
                🔐 How Blockchain Verification Works
              </Typography>
              
              <Grid container spacing={4}>
                <Grid item xs={12} md={4}>
                  <Zoom in timeout={1100}>
                    <Card sx={{
                      height: '100%',
                      background: 'linear-gradient(135deg, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0.05) 100%)',
                      backdropFilter: 'blur(20px)',
                      border: '1px solid rgba(255,255,255,0.2)',
                      borderRadius: 3,
                      transition: 'all 0.3s ease',
                      '&:hover': {
                        transform: 'translateY(-8px)',
                        boxShadow: '0 20px 40px rgba(0,0,0,0.3)',
                      }
                    }}>
                      <CardContent sx={{ p: 4, textAlign: 'center' }}>
                        <Box
                          sx={{
                            width: 80,
                            height: 80,
                            borderRadius: '50%',
                            background: 'linear-gradient(135deg, #4caf50 0%, #2e7d32 100%)',
                            color: 'white',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            mx: 'auto',
                            mb: 3,
                            boxShadow: '0 8px 25px rgba(76, 175, 80, 0.4)',
                          }}
                        >
                          <Receipt sx={{ fontSize: 40 }} />
                        </Box>
                        <Typography variant="h6" gutterBottom sx={{ color: 'white', fontWeight: 600 }}>
                          1. Enter Credential Information
                        </Typography>
                        <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                          Provide the transaction hash + college code, share link, or scan a QR code from the credential holder.
                        </Typography>
                      </CardContent>
                    </Card>
                  </Zoom>
                </Grid>

                <Grid item xs={12} md={4}>
                  <Zoom in timeout={1200}>
                    <Card sx={{
                      height: '100%',
                      background: 'linear-gradient(135deg, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0.05) 100%)',
                      backdropFilter: 'blur(20px)',
                      border: '1px solid rgba(255,255,255,0.2)',
                      borderRadius: 3,
                      transition: 'all 0.3s ease',
                      '&:hover': {
                        transform: 'translateY(-8px)',
                        boxShadow: '0 20px 40px rgba(0,0,0,0.3)',
                      }
                    }}>
                      <CardContent sx={{ p: 4, textAlign: 'center' }}>
                        <Box
                          sx={{
                            width: 80,
                            height: 80,
                            borderRadius: '50%',
                            background: 'linear-gradient(135deg, #2196f3 0%, #1565c0 100%)',
                            color: 'white',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            mx: 'auto',
                            mb: 3,
                            boxShadow: '0 8px 25px rgba(33, 150, 243, 0.4)',
                          }}
                        >
                          <Security sx={{ fontSize: 40 }} />
                        </Box>
                        <Typography variant="h6" gutterBottom sx={{ color: 'white', fontWeight: 600 }}>
                          2. Blockchain Verification
                        </Typography>
                        <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                          Our system checks the credential against the immutable blockchain record to verify authenticity and integrity.
                        </Typography>
                      </CardContent>
                    </Card>
                  </Zoom>
                </Grid>

                <Grid item xs={12} md={4}>
                  <Zoom in timeout={1300}>
                    <Card sx={{
                      height: '100%',
                      background: 'linear-gradient(135deg, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0.05) 100%)',
                      backdropFilter: 'blur(20px)',
                      border: '1px solid rgba(255,255,255,0.2)',
                      borderRadius: 3,
                      transition: 'all 0.3s ease',
                      '&:hover': {
                        transform: 'translateY(-8px)',
                        boxShadow: '0 20px 40px rgba(0,0,0,0.3)',
                      }
                    }}>
                      <CardContent sx={{ p: 4, textAlign: 'center' }}>
                        <Box
                          sx={{
                            width: 80,
                            height: 80,
                            borderRadius: '50%',
                            background: 'linear-gradient(135deg, #ff9800 0%, #f57c00 100%)',
                            color: 'white',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            mx: 'auto',
                            mb: 3,
                            boxShadow: '0 8px 25px rgba(255, 152, 0, 0.4)',
                          }}
                        >
                          <VerifiedUser sx={{ fontSize: 40 }} />
                        </Box>
                        <Typography variant="h6" gutterBottom sx={{ color: 'white', fontWeight: 600 }}>
                          3. Instant Results
                        </Typography>
                        <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                          Get immediate verification results with detailed credential information and authenticity status.
                        </Typography>
                      </CardContent>
                    </Card>
                  </Zoom>
                </Grid>
              </Grid>

              {/* Additional Features */}
              <Grid container spacing={3} sx={{ mt: 4 }}>
                <Grid item xs={12} md={4}>
                  <Box textAlign="center">
                    <QrCodeScanner sx={{ fontSize: 48, color: '#4caf50', mb: 2 }} />
                    <Typography variant="h6" sx={{ color: 'white', fontWeight: 600, mb: 1 }}>
                      QR Code Support
                    </Typography>
                    <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                      Scan QR codes directly from credential documents for instant verification
                    </Typography>
                  </Box>
                </Grid>
                <Grid item xs={12} md={4}>
                  <Box textAlign="center">
                    <LinkIcon sx={{ fontSize: 48, color: '#2196f3', mb: 2 }} />
                    <Typography variant="h6" sx={{ color: 'white', fontWeight: 600, mb: 1 }}>
                      Share Links
                    </Typography>
                    <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                      Verify credentials using secure share links generated by credential holders
                    </Typography>
                  </Box>
                </Grid>
                <Grid item xs={12} md={4}>
                  <Box textAlign="center">
                    <Timeline sx={{ fontSize: 48, color: '#ff9800', mb: 2 }} />
                    <Typography variant="h6" sx={{ color: 'white', fontWeight: 600, mb: 1 }}>
                      Real-time Verification
                    </Typography>
                    <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                      Instant blockchain verification with detailed credential information
                    </Typography>
                  </Box>
                </Grid>
              </Grid>
            </Box>
          </Fade>
        )}
      </Container>
    </Box>
  );
};

export default VerificationPage;