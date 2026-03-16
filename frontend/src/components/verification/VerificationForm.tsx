import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  Typography,
  Alert,
  CircularProgress,
  Tabs,
  Tab,
  InputAdornment,
  IconButton,
  Tooltip,
  Grid,
} from '@mui/material';
import {
  QrCodeScanner,
  Link as LinkIcon,
  ContentPaste,
  Receipt,
} from '@mui/icons-material';
import { verificationService } from '../../services/verificationService';
import { VerificationResponse } from '../../types';
import QRCodeScanner from './QRCodeScanner';

interface VerificationFormProps {
  onVerificationResult?: (result: VerificationResponse) => void;
}

interface TabPanelProps {
  children?: React.ReactNode;
  index: number;
  value: number;
}

function TabPanel(props: TabPanelProps) {
  const { children, value, index, ...other } = props;

  return (
    <div
      role="tabpanel"
      hidden={value !== index}
      id={`verification-tabpanel-${index}`}
      aria-labelledby={`verification-tab-${index}`}
      {...other}
    >
      {value === index && <Box sx={{ pt: 3 }}>{children}</Box>}
    </div>
  );
}

const VerificationForm: React.FC<VerificationFormProps> = ({ onVerificationResult }) => {
  const [tabValue, setTabValue] = useState(0);
  const [linkInput, setLinkInput] = useState('');
  const [transactionHash, setTransactionHash] = useState('');
  const [collegeCode, setCollegeCode] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [showScanner, setShowScanner] = useState(false);

  const handleTabChange = (event: React.SyntheticEvent, newValue: number) => {
    setTabValue(newValue);
    setError(null);
  };

  const handleVerifyByTransaction = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!transactionHash.trim()) {
      setError('Please enter a transaction hash');
      return;
    }

    if (!collegeCode.trim()) {
      setError('Please enter a college code');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const result = await verificationService.verifyByTransaction(transactionHash.trim(), collegeCode.trim().toUpperCase());
      onVerificationResult?.(result);
    } catch (err: any) {
      setError(err.message || 'Verification failed. Please check the transaction hash and college code.');
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyByLink = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!linkInput.trim()) {
      setError('Please enter a share link');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const result = await verificationService.verifyByShareLink(linkInput.trim());
      onVerificationResult?.(result);
    } catch (err: any) {
      setError(err.message || 'Verification failed. Please check the link and try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleQRCodeScan = async (data: string) => {
    setLoading(true);
    setError(null);
    setShowScanner(false);

    try {
      const result = await verificationService.verifyByQRCode(data);
      onVerificationResult?.(result);
    } catch (err: any) {
      setError(err.message || 'Verification failed. Please try scanning again.');
    } finally {
      setLoading(false);
    }
  };

  const handlePasteFromClipboard = async (inputType: 'link' | 'transaction') => {
    try {
      const text = await navigator.clipboard.readText();
      if (inputType === 'link') {
        setLinkInput(text);
      } else if (inputType === 'transaction') {
        setTransactionHash(text);
      }
    } catch (error) {
      console.error('Failed to read clipboard:', error);
    }
  };

  if (showScanner) {
    return (
      <Card>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Scan QR Code
          </Typography>
          <QRCodeScanner
            onScan={handleQRCodeScan}
            onClose={() => setShowScanner(false)}
          />
        </CardContent>
      </Card>
    );
  }

  return (
    <Box 
      sx={{ 
        minHeight: '100vh',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        p: 3,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        position: 'relative',
        '&::before': {
          content: '""',
          position: 'absolute',
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          background: 'radial-gradient(circle at 20% 80%, rgba(120, 119, 198, 0.3) 0%, transparent 50%), radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.1) 0%, transparent 50%)',
          pointerEvents: 'none',
        }
      }}
    >
      <Card 
        sx={{ 
          maxWidth: 600,
          width: '100%',
          background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
          backdropFilter: 'blur(20px)',
          border: '1px solid rgba(255,255,255,0.2)',
          borderRadius: 4,
          boxShadow: '0 25px 50px rgba(0,0,0,0.3)',
          position: 'relative',
          zIndex: 1,
          animation: 'slideInUp 0.8s ease-out',
          '@keyframes slideInUp': {
            '0%': { opacity: 0, transform: 'translateY(50px)' },
            '100%': { opacity: 1, transform: 'translateY(0)' }
          }
        }}
      >
      <CardContent sx={{ p: 4 }}>
        <Typography 
          variant="h4" 
          component="h1" 
          gutterBottom 
          align="center"
          sx={{ 
            color: 'white',
            fontWeight: 700,
            textShadow: '0 4px 8px rgba(0,0,0,0.3)',
            mb: 2
          }}
        >
          Verify Academic Credential
        </Typography>
        
        <Typography 
          variant="body1" 
          align="center" 
          sx={{ 
            mb: 4,
            color: 'rgba(255,255,255,0.8)',
            textShadow: '0 2px 4px rgba(0,0,0,0.2)'
          }}
        >
          Verify credentials using transaction hash, share link, or QR code
        </Typography>

        {error && (
          <Alert 
            severity="error" 
            sx={{ 
              mb: 3,
              backdropFilter: 'blur(10px)',
              backgroundColor: 'rgba(244, 67, 54, 0.1)',
              border: '1px solid rgba(244, 67, 54, 0.3)',
              borderRadius: 2,
              '& .MuiAlert-icon': { color: '#f44336' },
              '& .MuiAlert-message': { color: 'white' }
            }}
          >
            {error}
          </Alert>
        )}

        <Box 
          sx={{ 
            borderBottom: 1, 
            borderColor: 'rgba(255,255,255,0.2)', 
            mb: 3,
            background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
            backdropFilter: 'blur(10px)',
            borderRadius: 2,
            p: 1
          }}
        >
          <Tabs 
            value={tabValue} 
            onChange={handleTabChange} 
            variant="fullWidth"
            sx={{
              '& .MuiTab-root': {
                color: 'rgba(255,255,255,0.7)',
                fontWeight: 600,
                textTransform: 'none',
                transition: 'all 0.3s ease',
                minWidth: 0,
                flex: 1,
                '&:hover': {
                  color: 'white',
                  transform: 'translateY(-2px)',
                },
                '&.Mui-selected': {
                  color: 'white',
                  background: 'linear-gradient(135deg, rgba(255,255,255,0.2) 0%, rgba(255,255,255,0.1) 100%)',
                  borderRadius: 1,
                }
              },
              '& .MuiTabs-indicator': {
                backgroundColor: 'white',
                height: 3,
                borderRadius: 2,
              }
            }}
          >
            <Tab icon={<Receipt />} label="Transaction Hash" />
            <Tab icon={<LinkIcon />} label="Share Link" />
            <Tab icon={<QrCodeScanner />} label="QR Code" />
          </Tabs>
        </Box>

        <TabPanel value={tabValue} index={0}>
          <Box component="form" onSubmit={handleVerifyByTransaction}>
            <Typography 
              variant="h6" 
              gutterBottom 
              sx={{ 
                color: '#64b5f6',
                fontWeight: 600,
                textShadow: '0 2px 4px rgba(0,0,0,0.3)'
              }}
            >
              Credential Verification (Recommended)
            </Typography>
            <Typography 
              variant="body2" 
              sx={{ 
                mb: 3,
                color: 'rgba(255,255,255,0.8)'
              }}
            >
              Enter the transaction hash from the blockchain and college code to verify credentials.
            </Typography>
            
            <Grid container spacing={2}>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Transaction Hash"
                  placeholder="Enter the blockchain transaction hash (0x...)"
                  value={transactionHash}
                  onChange={(e) => setTransactionHash(e.target.value)}
                  disabled={loading}
                  margin="normal"
                  sx={{
                    '& .MuiOutlinedInput-root': {
                      backgroundColor: 'rgba(255,255,255,0.1)',
                      backdropFilter: 'blur(10px)',
                      borderRadius: 2,
                      '& fieldset': {
                        borderColor: 'rgba(255,255,255,0.3)',
                      },
                      '&:hover fieldset': {
                        borderColor: 'rgba(255,255,255,0.5)',
                      },
                      '&.Mui-focused fieldset': {
                        borderColor: '#64b5f6',
                      },
                      '& input': {
                        color: 'white',
                      }
                    },
                    '& .MuiInputLabel-root': {
                      color: 'rgba(255,255,255,0.7)',
                      '&.Mui-focused': {
                        color: '#64b5f6',
                      }
                    },
                    '& .MuiFormHelperText-root': {
                      color: 'rgba(255,255,255,0.6)',
                    }
                  }}
                  InputProps={{
                    endAdornment: (
                      <InputAdornment position="end">
                        <Tooltip title="Paste from clipboard">
                          <IconButton
                            onClick={() => handlePasteFromClipboard('transaction')}
                            disabled={loading}
                            sx={{ color: 'rgba(255,255,255,0.7)' }}
                          >
                            <ContentPaste />
                          </IconButton>
                        </Tooltip>
                      </InputAdornment>
                    ),
                  }}
                  helperText="The transaction hash from when the credential was issued on the blockchain"
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="College Code"
                  placeholder="Enter the college/university code (e.g., TU, MIT)"
                  value={collegeCode}
                  onChange={(e) => setCollegeCode(e.target.value.toUpperCase())}
                  disabled={loading}
                  margin="normal"
                  sx={{
                    '& .MuiOutlinedInput-root': {
                      backgroundColor: 'rgba(255,255,255,0.1)',
                      backdropFilter: 'blur(10px)',
                      borderRadius: 2,
                      '& fieldset': {
                        borderColor: 'rgba(255,255,255,0.3)',
                      },
                      '&:hover fieldset': {
                        borderColor: 'rgba(255,255,255,0.5)',
                      },
                      '&.Mui-focused fieldset': {
                        borderColor: '#64b5f6',
                      },
                      '& input': {
                        color: 'white',
                      }
                    },
                    '& .MuiInputLabel-root': {
                      color: 'rgba(255,255,255,0.7)',
                      '&.Mui-focused': {
                        color: '#64b5f6',
                      }
                    },
                    '& .MuiFormHelperText-root': {
                      color: 'rgba(255,255,255,0.6)',
                    }
                  }}
                  helperText="The short code of the issuing college or university"
                />
              </Grid>
            </Grid>
            
            <Button
              type="submit"
              fullWidth
              variant="contained"
              sx={{ 
                mt: 4,
                py: 2,
                background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                border: '1px solid rgba(255,255,255,0.2)',
                backdropFilter: 'blur(10px)',
                borderRadius: 2,
                fontWeight: 600,
                fontSize: '1.1rem',
                textTransform: 'none',
                transition: 'all 0.3s ease',
                '&:hover': {
                  background: 'linear-gradient(135deg, #764ba2 0%, #667eea 100%)',
                  transform: 'translateY(-2px)',
                  boxShadow: '0 15px 30px rgba(0,0,0,0.4)',
                },
                '&:disabled': {
                  background: 'rgba(255,255,255,0.1)',
                  color: 'rgba(255,255,255,0.5)',
                }
              }}
              disabled={loading || !transactionHash.trim() || !collegeCode.trim()}
              startIcon={loading ? <CircularProgress size={20} sx={{ color: 'white' }} /> : <Receipt />}
            >
              {loading ? 'Verifying...' : 'Verify Credential'}
            </Button>
          </Box>
        </TabPanel>

        <TabPanel value={tabValue} index={1}>
          <Box component="form" onSubmit={handleVerifyByLink}>
            <TextField
              fullWidth
              label="Share Link"
              placeholder="Paste the shareable verification link"
              value={linkInput}
              onChange={(e) => setLinkInput(e.target.value)}
              disabled={loading}
              margin="normal"
              InputProps={{
                endAdornment: (
                  <InputAdornment position="end">
                    <Tooltip title="Paste from clipboard">
                      <IconButton
                        onClick={() => handlePasteFromClipboard('link')}
                        disabled={loading}
                      >
                        <ContentPaste />
                      </IconButton>
                    </Tooltip>
                  </InputAdornment>
                ),
              }}
              helperText="Share links are generated by credential holders for easy verification"
            />
            
            <Button
              type="submit"
              fullWidth
              variant="contained"
              sx={{ mt: 3 }}
              disabled={loading || !linkInput.trim()}
              startIcon={loading ? <CircularProgress size={20} /> : <LinkIcon />}
            >
              {loading ? 'Verifying...' : 'Verify Link'}
            </Button>
          </Box>
        </TabPanel>

        <TabPanel value={tabValue} index={2}>
          <Box textAlign="center">
            <Typography variant="body1" gutterBottom>
              Use your device's camera to scan a QR code containing credential information
            </Typography>
            
            <Button
              variant="contained"
              size="large"
              startIcon={<QrCodeScanner />}
              onClick={() => setShowScanner(true)}
              disabled={loading}
              sx={{ mt: 2 }}
            >
              Open QR Scanner
            </Button>
          </Box>
        </TabPanel>
      </CardContent>
    </Card>
    </Box>
  );
};

export default VerificationForm;