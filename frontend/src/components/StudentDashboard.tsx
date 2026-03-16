import React, { useState, useEffect } from 'react';
import {
  Box,
  Container,
  Typography,
  Grid,
  Card,
  CardContent,
  Alert,
  CircularProgress,
  Tabs,
  Tab,
  Paper,
} from '@mui/material';
import {
  Dashboard,
  AccountBalanceWallet,
  School,
} from '@mui/icons-material';
import WalletConnection from './WalletConnection';
import CredentialList from './CredentialList';
import CredentialDetail from './CredentialDetail';
import { CredentialSummaryResponse } from '../types';
import studentApi, { StudentResponse } from '../services/studentApi';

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
      id={`student-tabpanel-${index}`}
      aria-labelledby={`student-tab-${index}`}
      {...other}
    >
      {value === index && <Box sx={{ pt: 3 }}>{children}</Box>}
    </div>
  );
}

const StudentDashboard: React.FC = () => {
  const [tabValue, setTabValue] = useState(0);
  const [studentProfile, setStudentProfile] = useState<StudentResponse | null>(null);
  const [selectedCredential, setSelectedCredential] = useState<CredentialSummaryResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    loadStudentProfile();
  }, []);

  const loadStudentProfile = async () => {
    try {
      setLoading(true);
      setError(null);
      const profile = await studentApi.getProfile();
      setStudentProfile(profile);
    } catch (error: any) {
      console.error('Error loading student profile:', error);
      setError(error.response?.data?.message || 'Failed to load profile');
    } finally {
      setLoading(false);
    }
  };

  const handleTabChange = (_event: React.SyntheticEvent, newValue: number) => {
    setTabValue(newValue);
    setSelectedCredential(null); // Clear selected credential when switching tabs
  };

  const handleCredentialSelect = (credential: CredentialSummaryResponse) => {
    setSelectedCredential(credential);
  };

  const handleBackToList = () => {
    setSelectedCredential(null);
  };

  const handleWalletConnected = (_address: string) => {
    // Reload profile to get updated wallet status
    loadStudentProfile();
  };

  const handleWalletDisconnected = () => {
    // Reload profile to get updated wallet status
    loadStudentProfile();
  };

  if (loading) {
    return (
      <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
        <Box display="flex" justifyContent="center" alignItems="center" minHeight={400}>
          <CircularProgress />
        </Box>
      </Container>
    );
  }

  if (error) {
    return (
      <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
        <Alert severity="error">
          {error}
        </Alert>
      </Container>
    );
  }

  return (
    <Box 
      sx={{ 
        minHeight: '100vh',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        position: 'relative',
        py: 4,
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
      <Container maxWidth="xl" sx={{ position: 'relative', zIndex: 1 }}>
        {/* Header Section - Removed duplicate title */}
        <Box 
          mb={6}
          sx={{ 
            textAlign: 'center',
            animation: 'fadeInUp 0.8s ease-out',
            '@keyframes fadeInUp': {
              '0%': { opacity: 0, transform: 'translateY(30px)' },
              '100%': { opacity: 1, transform: 'translateY(0)' }
            }
          }}
        >
          {/* Removed duplicate title and icon - now only in Student Dashboard section */}
        </Box>

        {/* Student Dashboard Title - Left Justified */}
        <Box mb={4} sx={{ pl: 2 }}>
          <Box 
            sx={{ 
              display: 'flex', 
              alignItems: 'center', 
              gap: 2,
              cursor: 'pointer',
              transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
              '&:hover': {
                transform: 'translateX(8px)',
                '& .dashboard-icon': {
                  transform: 'rotate(10deg) scale(1.1)',
                  boxShadow: '0 12px 32px rgba(255,255,255,0.3)',
                },
                '& .dashboard-title': {
                  textShadow: '0 6px 12px rgba(0,0,0,0.4)',
                }
              }
            }}
          >
            <Box
              className="dashboard-icon"
              sx={{
                width: 60,
                height: 60,
                borderRadius: '50%',
                background: 'linear-gradient(135deg, rgba(255,255,255,0.2) 0%, rgba(255,255,255,0.1) 100%)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                backdropFilter: 'blur(10px)',
                border: '2px solid rgba(255,255,255,0.3)',
                boxShadow: '0 8px 32px rgba(0,0,0,0.2)',
                transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                position: 'relative',
                overflow: 'hidden',
                '&::before': {
                  content: '""',
                  position: 'absolute',
                  top: 0,
                  left: 0,
                  right: 0,
                  bottom: 0,
                  background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, transparent 100%)',
                  pointerEvents: 'none',
                }
              }}
            >
              <Dashboard 
                sx={{ 
                  fontSize: 30, 
                  color: 'white',
                  filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                  position: 'relative',
                  zIndex: 1
                }} 
              />
            </Box>
            <Typography 
              className="dashboard-title"
              variant="h3" 
              component="h2" 
              sx={{ 
                color: 'white',
                fontWeight: 800,
                textShadow: '0 4px 8px rgba(0,0,0,0.3)',
                textAlign: 'left',
                fontSize: { xs: '2rem', md: '2.5rem' },
                transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
              }}
            >
              Student Dashboard
            </Typography>
          </Box>
        </Box>

        {/* Profile Summary Cards */}
        {studentProfile && (
          <Grid container spacing={4} mb={6}>
            <Grid item xs={12} lg={6}>
              <Card 
                sx={{ 
                  height: '100%',
                  background: 'linear-gradient(135deg, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0.08) 100%)',
                  backdropFilter: 'blur(20px)',
                  border: '1px solid rgba(255,255,255,0.2)',
                  borderRadius: 4,
                  overflow: 'hidden',
                  position: 'relative',
                  cursor: 'pointer',
                  transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                  '&:hover': {
                    transform: 'translateY(-12px) scale(1.02)',
                    boxShadow: '0 32px 64px rgba(0,0,0,0.4)',
                    border: '1px solid rgba(255,255,255,0.4)',
                    '& .card-icon': {
                      transform: 'rotate(10deg) scale(1.1)',
                      boxShadow: '0 8px 24px rgba(100, 181, 246, 0.5)',
                    },
                    '& .info-box': {
                      transform: 'translateX(4px)',
                      background: 'rgba(255,255,255,0.15)',
                    }
                  },
                  '&::before': {
                    content: '""',
                    position: 'absolute',
                    top: 0,
                    left: 0,
                    right: 0,
                    bottom: 0,
                    background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, transparent 100%)',
                    pointerEvents: 'none',
                  }
                }}
              >
                <CardContent sx={{ p: 4, position: 'relative', zIndex: 1 }}>
                  <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
                    <Box
                      className="card-icon"
                      sx={{
                        width: 50,
                        height: 50,
                        borderRadius: '50%',
                        background: 'linear-gradient(135deg, #64b5f6, #42a5f5)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        mr: 2,
                        boxShadow: '0 4px 16px rgba(100, 181, 246, 0.3)',
                        transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                        filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                      }}
                    >
                      <School sx={{ fontSize: 24, color: 'white' }} />
                    </Box>
                    <Typography 
                      variant="h5" 
                      sx={{ 
                        color: 'white',
                        fontWeight: 700,
                        textShadow: '0 2px 4px rgba(0,0,0,0.3)',
                        textAlign: 'left'
                      }}
                    >
                      Profile Information
                    </Typography>
                  </Box>
                  
                  <Box sx={{ space: 2 }}>
                    <Box 
                      className="info-box"
                      sx={{ 
                        mb: 2, 
                        p: 2, 
                        borderRadius: 2, 
                        background: 'rgba(255,255,255,0.1)',
                        transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                        border: '1px solid rgba(255,255,255,0.1)',
                        '&:hover': {
                          background: 'rgba(255,255,255,0.2)',
                          border: '1px solid rgba(255,255,255,0.3)',
                          transform: 'translateX(2px)',
                        }
                      }}
                    >
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 0.5, textAlign: 'left' }}>
                        Full Name
                      </Typography>
                      <Typography variant="h6" sx={{ color: 'white', fontWeight: 600, textAlign: 'left' }}>
                        {studentProfile.displayName}
                      </Typography>
                    </Box>
                    
                    <Box 
                      className="info-box"
                      sx={{ 
                        mb: 2, 
                        p: 2, 
                        borderRadius: 2, 
                        background: 'rgba(255,255,255,0.1)',
                        transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                        border: '1px solid rgba(255,255,255,0.1)',
                        '&:hover': {
                          background: 'rgba(255,255,255,0.2)',
                          border: '1px solid rgba(255,255,255,0.3)',
                          transform: 'translateX(2px)',
                        }
                      }}
                    >
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 0.5, textAlign: 'left' }}>
                        Email Address
                      </Typography>
                      <Typography variant="body1" sx={{ color: 'white', fontWeight: 500, textAlign: 'left' }}>
                        {studentProfile.primaryEmail}
                      </Typography>
                    </Box>
                    
                    {studentProfile.phoneNo && (
                      <Box 
                        className="info-box"
                        sx={{ 
                          mb: 2, 
                          p: 2, 
                          borderRadius: 2, 
                          background: 'rgba(255,255,255,0.1)',
                          transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                          border: '1px solid rgba(255,255,255,0.1)',
                          '&:hover': {
                            background: 'rgba(255,255,255,0.2)',
                            border: '1px solid rgba(255,255,255,0.3)',
                            transform: 'translateX(2px)',
                          }
                        }}
                      >
                        <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 0.5, textAlign: 'left' }}>
                          Phone Number
                        </Typography>
                        <Typography variant="body1" sx={{ color: 'white', fontWeight: 500, textAlign: 'left' }}>
                          {studentProfile.phoneNo}
                        </Typography>
                      </Box>
                    )}
                    
                    {studentProfile.walletAddress && (
                      <Box 
                        className="info-box"
                        sx={{ 
                          p: 2, 
                          borderRadius: 2, 
                          background: 'rgba(255,255,255,0.1)',
                          transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                          border: '1px solid rgba(255,255,255,0.1)',
                          '&:hover': {
                            background: 'rgba(255,255,255,0.2)',
                            border: '1px solid rgba(255,255,255,0.3)',
                            transform: 'translateX(2px)',
                          }
                        }}
                      >
                        <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 0.5, textAlign: 'left' }}>
                          Wallet Address
                        </Typography>
                        <Typography 
                          variant="body1" 
                          sx={{ 
                            color: 'white', 
                            fontWeight: 500, 
                            textAlign: 'left',
                            fontFamily: 'monospace',
                            fontSize: '0.9rem',
                            wordBreak: 'break-all'
                          }}
                        >
                          {studentProfile.walletAddress}
                        </Typography>
                      </Box>
                    )}
                  </Box>
                </CardContent>
              </Card>
            </Grid>
            
            <Grid item xs={12} lg={6}>
              <Card
                sx={{ 
                  height: '100%',
                  background: 'linear-gradient(135deg, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0.08) 100%)',
                  backdropFilter: 'blur(20px)',
                  border: '1px solid rgba(255,255,255,0.2)',
                  borderRadius: 4,
                  overflow: 'hidden',
                  position: 'relative',
                  cursor: 'pointer',
                  transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                  '&:hover': {
                    transform: 'translateY(-12px) scale(1.02)',
                    boxShadow: '0 32px 64px rgba(0,0,0,0.4)',
                    border: '1px solid rgba(255,255,255,0.4)',
                    '& .card-icon': {
                      transform: 'rotate(-10deg) scale(1.1)',
                      boxShadow: '0 8px 24px rgba(129, 199, 132, 0.5)',
                    }
                  },
                  '&::before': {
                    content: '""',
                    position: 'absolute',
                    top: 0,
                    left: 0,
                    right: 0,
                    bottom: 0,
                    background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, transparent 100%)',
                    pointerEvents: 'none',
                  }
                }}
              >
                <CardContent sx={{ p: 3, height: '100%', position: 'relative', zIndex: 1 }}>
                  <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
                    <Box
                      className="card-icon"
                      sx={{
                        width: 50,
                        height: 50,
                        borderRadius: '50%',
                        background: 'linear-gradient(135deg, #81c784, #66bb6a)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        mr: 2,
                        boxShadow: '0 4px 16px rgba(129, 199, 132, 0.3)',
                        transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                        filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                      }}
                    >
                      <AccountBalanceWallet sx={{ fontSize: 24, color: 'white' }} />
                    </Box>
                    <Typography 
                      variant="h5" 
                      sx={{ 
                        color: 'white',
                        fontWeight: 700,
                        textShadow: '0 2px 4px rgba(0,0,0,0.3)'
                      }}
                    >
                      Wallet Connection
                    </Typography>
                  </Box>
                  
                  <Box sx={{ height: 'auto', minHeight: '200px' }}>
                    <WalletConnection
                      onWalletConnected={handleWalletConnected}
                      onWalletDisconnected={handleWalletDisconnected}
                    />
                  </Box>
                </CardContent>
              </Card>
            </Grid>
          </Grid>
        )}

        {/* Main Content Tabs */}
        <Paper 
          sx={{ 
            width: '100%',
            background: 'linear-gradient(135deg, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0.08) 100%)',
            backdropFilter: 'blur(20px)',
            border: '1px solid rgba(255,255,255,0.2)',
            borderRadius: 4,
            overflow: 'hidden',
            position: 'relative',
            minHeight: '600px',
            transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
            '&:hover': {
              boxShadow: '0 25px 50px rgba(0,0,0,0.3)',
              border: '1px solid rgba(255,255,255,0.3)',
              transform: 'translateY(-4px)',
            },
            '&::before': {
              content: '""',
              position: 'absolute',
              top: 0,
              left: 0,
              right: 0,
              bottom: 0,
              background: 'linear-gradient(135deg, rgba(255,255,255,0.05) 0%, transparent 100%)',
              pointerEvents: 'none',
            }
          }}
        >
          <Box 
            sx={{ 
              borderBottom: 1, 
              borderColor: 'rgba(255,255,255,0.2)',
              background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
              px: 2,
              py: 1,
              position: 'relative',
              zIndex: 1
            }}
          >
            <Tabs 
              value={tabValue} 
              onChange={handleTabChange} 
              aria-label="student dashboard tabs"
              sx={{
                '& .MuiTab-root': {
                  color: 'rgba(255,255,255,0.7)',
                  fontWeight: 600,
                  textTransform: 'none',
                  fontSize: '1.1rem',
                  minHeight: 72,
                  px: 4,
                  transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                  position: 'relative',
                  overflow: 'hidden',
                  '&:hover': {
                    color: 'white',
                    transform: 'translateY(-3px)',
                    background: 'rgba(255,255,255,0.15)',
                    borderRadius: 2,
                    boxShadow: '0 8px 24px rgba(0,0,0,0.2)',
                    '& .MuiSvgIcon-root': {
                      transform: 'scale(1.1) rotate(5deg)',
                    }
                  },
                  '&.Mui-selected': {
                    color: 'white',
                    background: 'linear-gradient(135deg, rgba(255,255,255,0.25) 0%, rgba(255,255,255,0.15) 100%)',
                    borderRadius: 2,
                    fontWeight: 700,
                    boxShadow: '0 4px 16px rgba(0,0,0,0.2)',
                    '&:hover': {
                      transform: 'translateY(-2px)',
                      boxShadow: '0 8px 24px rgba(0,0,0,0.3)',
                    }
                  },
                  '& .MuiSvgIcon-root': {
                    transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                    filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                  }
                },
                '& .MuiTabs-indicator': {
                  backgroundColor: 'white',
                  height: 4,
                  borderRadius: 2,
                  boxShadow: '0 2px 8px rgba(255,255,255,0.3)',
                }
              }}
            >
              <Tab
                icon={<School sx={{ fontSize: 28 }} />}
                label="My Credentials"
                id="student-tab-0"
                aria-controls="student-tabpanel-0"
                iconPosition="start"
                sx={{ gap: 2 }}
              />
              <Tab
                icon={<AccountBalanceWallet sx={{ fontSize: 28 }} />}
                label="Wallet Management"
                id="student-tab-1"
                aria-controls="student-tabpanel-1"
                iconPosition="start"
                sx={{ gap: 2 }}
              />
            </Tabs>
          </Box>

          {/* Tab Content */}
          <Box sx={{ p: 4, position: 'relative', zIndex: 1 }}>
            <TabPanel value={tabValue} index={0}>
              {selectedCredential ? (
                <CredentialDetail
                  credential={selectedCredential}
                  onBack={handleBackToList}
                />
              ) : (
                <CredentialList onCredentialSelect={handleCredentialSelect} />
              )}
            </TabPanel>

            <TabPanel value={tabValue} index={1}>
              <Box sx={{ maxWidth: 800, mx: 'auto' }}>
                <WalletConnection
                  onWalletConnected={handleWalletConnected}
                  onWalletDisconnected={handleWalletDisconnected}
                />
                
                {studentProfile?.walletConnected && (
                  <Box 
                    mt={4} 
                    sx={{ 
                      p: 3, 
                      borderRadius: 3, 
                      background: 'linear-gradient(135deg, rgba(76, 175, 80, 0.2) 0%, rgba(76, 175, 80, 0.1) 100%)',
                      border: '1px solid rgba(76, 175, 80, 0.3)',
                      backdropFilter: 'blur(10px)',
                      position: 'relative',
                      overflow: 'hidden',
                      transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                      cursor: 'pointer',
                      '&:hover': {
                        transform: 'translateY(-4px)',
                        boxShadow: '0 12px 32px rgba(76, 175, 80, 0.3)',
                        border: '1px solid rgba(76, 175, 80, 0.5)',
                        background: 'linear-gradient(135deg, rgba(76, 175, 80, 0.3) 0%, rgba(76, 175, 80, 0.15) 100%)',
                        '& .MuiSvgIcon-root': {
                          transform: 'scale(1.1) rotate(10deg)',
                        }
                      },
                      '&::before': {
                        content: '""',
                        position: 'absolute',
                        top: 0,
                        left: 0,
                        right: 0,
                        bottom: 0,
                        background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, transparent 100%)',
                        pointerEvents: 'none',
                      }
                    }}
                  >
                    <Typography 
                      variant="h6" 
                      sx={{ 
                        color: 'white', 
                        fontWeight: 600, 
                        mb: 1,
                        display: 'flex',
                        alignItems: 'center',
                        gap: 1,
                        position: 'relative',
                        zIndex: 1
                      }}
                    >
                      <AccountBalanceWallet 
                        sx={{ 
                          color: '#4caf50',
                          transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                          filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                        }} 
                      />
                      Wallet Connected Successfully
                    </Typography>
                    <Typography 
                      variant="body1" 
                      sx={{ 
                        color: 'rgba(255,255,255,0.9)',
                        position: 'relative',
                        zIndex: 1
                      }}
                    >
                      Your wallet is connected and ready to receive credentials. All new credentials will be securely linked to your wallet address.
                    </Typography>
                  </Box>
                )}
              </Box>
            </TabPanel>
          </Box>
        </Paper>
      </Container>
    </Box>
  );
};

export default StudentDashboard;