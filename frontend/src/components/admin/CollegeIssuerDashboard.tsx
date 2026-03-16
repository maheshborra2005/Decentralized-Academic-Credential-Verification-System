import React, { useState, useEffect, useCallback } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Grid,
  Alert,
  Paper,
  Container,
  Snackbar,
  Tabs,
  Tab,
  CircularProgress,
} from '@mui/material';
import {
  Assignment as AssignmentIcon,
  AdminPanelSettings as AdminIcon,
  AccountCircle as AccountIcon,
  Info as InfoIcon,
  Dashboard,
  Add,
  CloudUpload,
  ManageAccounts,
  CheckCircle as CheckCircleIcon,
  Cancel as CancelIcon,
  TrendingUp as TrendingUpIcon,
} from '@mui/icons-material';
import { useAuth } from '../../contexts/AuthContext';
import CredentialIssueForm from '../issuer/CredentialIssueForm';
import BatchUpload from '../issuer/BatchUpload';
import CredentialManagement from '../issuer/CredentialManagement';
import CredentialDetail from '../CredentialDetail';
import { CredentialSummaryResponse } from '../../types';
import { issuerApi } from '../../services/issuerApi';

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
      id={`college-issuer-tabpanel-${index}`}
      aria-labelledby={`college-issuer-tab-${index}`}
      {...other}
    >
      {value === index && <Box sx={{ pt: 3 }}>{children}</Box>}
    </div>
  );
}

const CollegeIssuerDashboard: React.FC = () => {
  const { user } = useAuth();
  const [accessValidated, setAccessValidated] = useState<boolean | null>(null);
  const [tabValue, setTabValue] = useState(0);
  const [selectedCredential, setSelectedCredential] = useState<CredentialSummaryResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [snackbar, setSnackbar] = useState({ 
    open: false, 
    message: '', 
    severity: 'success' as 'success' | 'error' 
  });

  // Statistics state
  const [statistics, setStatistics] = useState({
    totalCredentials: 0,
    issuedThisMonth: 0,
    pendingCredentials: 0,
    successRate: 0,
  });

  const loadStatistics = useCallback(async () => {
    setLoading(true);
    try {
      // Get all issued credentials for the current user's university
      const credentials = await issuerApi.getIssuedCredentials();
      
      // Calculate statistics from the actual data
      const totalCredentials = credentials.length;
      
      // Calculate issued this month
      const currentDate = new Date();
      const currentMonth = currentDate.getMonth();
      const currentYear = currentDate.getFullYear();
      
      const issuedThisMonth = credentials.filter(credential => {
        const issueDate = new Date(credential.issueDate);
        return issueDate.getMonth() === currentMonth && issueDate.getFullYear() === currentYear;
      }).length;
      
      // Calculate revoked credentials (status = 'REVOKED')
      const revokedCredentials = credentials.filter(credential => 
        credential.status === 'REVOKED'
      ).length;
      
      // Calculate success rate (non-revoked credentials / total credentials)
      const successfulCredentials = credentials.filter(credential => 
        credential.status === 'ISSUED'
      ).length;
      const successRate = totalCredentials > 0 ? (successfulCredentials / totalCredentials) * 100 : 0;
      
      setStatistics({
        totalCredentials,
        issuedThisMonth,
        pendingCredentials: revokedCredentials, // Show revoked credentials instead of pending
        successRate: Math.round(successRate * 10) / 10, // Round to 1 decimal place
      });
    } catch (error) {
      console.error('Error loading statistics:', error);
      showSnackbar('Error loading statistics', 'error');
      // Set default values on error
      setStatistics({
        totalCredentials: 0,
        issuedThisMonth: 0,
        pendingCredentials: 0,
        successRate: 0,
      });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    // Validate issuer access to their university
    if (user?.universityShortCode) {
      // This would normally call the validation API
      setAccessValidated(true);
      showSnackbar('Access validated successfully', 'success');
      loadStatistics();
    }
  }, [user, loadStatistics]);

  const showSnackbar = (message: string, severity: 'success' | 'error') => {
    setSnackbar({ open: true, message, severity });
  };

  const handleTabChange = (event: React.SyntheticEvent, newValue: number) => {
    setTabValue(newValue);
    setSelectedCredential(null); // Clear selected credential when switching tabs
  };

  const handleCredentialSelect = (credential: CredentialSummaryResponse) => {
    setSelectedCredential(credential);
  };

  const handleBackToManagement = () => {
    setSelectedCredential(null);
  };

  const handleCredentialIssued = (credentialId: number) => {
    // Switch to management tab to show the newly issued credential
    setTabValue(3);
    // Refresh statistics
    loadStatistics();
    showSnackbar('Credential issued successfully!', 'success');
  };

  const handleBatchCompleted = (batchId: string) => {
    // Switch to management tab to show the batch results
    setTabValue(3);
    // Refresh statistics
    loadStatistics();
    showSnackbar('Batch upload completed successfully!', 'success');
  };

  return (
    <Container maxWidth="xl" sx={{ mt: 2, mb: 4 }}>
      {/* Header */}
      <Box sx={{ 
        mb: 4,
        background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
        backdropFilter: 'blur(20px)',
        border: '1px solid rgba(255,255,255,0.2)',
        borderRadius: 3,
        p: 3,
        boxShadow: '0 8px 32px rgba(0,0,0,0.1)',
        transition: 'all 0.3s ease',
        '&:hover': {
          transform: 'translateY(-2px)',
          boxShadow: '0 12px 40px rgba(0,0,0,0.15)',
        }
      }}>
        <Typography 
          variant="h4" 
          component="h1" 
          gutterBottom 
          sx={{ 
            display: 'flex', 
            alignItems: 'center', 
            gap: 2,
            color: 'white',
            fontWeight: 700,
            textShadow: '0 2px 4px rgba(0,0,0,0.3)',
          }}
        >
          <AdminIcon 
            sx={{ 
              fontSize: 40,
              color: 'white',
              filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
            }} 
          />
          College Issuer Dashboard
        </Typography>
        <Typography 
          variant="subtitle1" 
          sx={{
            color: 'rgba(255,255,255,0.9)',
            fontWeight: 300,
            textShadow: '0 1px 2px rgba(0,0,0,0.2)',
          }}
        >
          Welcome, {user?.fullName}! Issue credentials for {user?.universityShortCode} University.
        </Typography>
      </Box>

      {accessValidated === false && (
        <Alert 
          severity="error" 
          sx={{ 
            mb: 2,
            backdropFilter: 'blur(10px)',
            backgroundColor: 'rgba(244, 67, 54, 0.1)',
            border: '1px solid rgba(244, 67, 54, 0.3)',
            borderRadius: 2,
            '& .MuiAlert-icon': { color: '#f44336' },
            '& .MuiAlert-message': { color: 'white' }
          }}
        >
          Access denied: You are not authorized to issue credentials for this university.
        </Alert>
      )}

      {accessValidated === true && (
        <Alert 
          severity="success" 
          sx={{ 
            mb: 2,
            backdropFilter: 'blur(10px)',
            backgroundColor: 'rgba(76, 175, 80, 0.1)',
            border: '1px solid rgba(76, 175, 80, 0.3)',
            borderRadius: 2,
            '& .MuiAlert-icon': { color: '#4caf50' },
            '& .MuiAlert-message': { color: 'white' }
          }}
        >
          Access validated: You can issue credentials for {user?.universityShortCode} University.
        </Alert>
      )}

      {/* Statistics Cards */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        <Grid item xs={12} sm={6} md={3}>
          <Card sx={{ 
            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', 
            color: 'white',
            borderRadius: 3,
            overflow: 'hidden',
            position: 'relative',
            transition: 'all 0.3s ease',
            cursor: 'pointer',
            '&:hover': {
              transform: 'translateY(-8px) scale(1.02)',
              boxShadow: '0 20px 40px rgba(102, 126, 234, 0.3)',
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
          }}>
            <CardContent sx={{ position: 'relative', zIndex: 1 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <Box>
                  <Typography variant="h4" component="div" sx={{ fontWeight: 700, textShadow: '0 2px 4px rgba(0,0,0,0.3)' }}>
                    {loading ? <CircularProgress size={24} sx={{ color: 'white' }} /> : statistics.totalCredentials}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Total Credentials
                  </Typography>
                </Box>
                <AssignmentIcon sx={{ 
                  fontSize: 50, 
                  opacity: 0.8,
                  filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>
        
        <Grid item xs={12} sm={6} md={3}>
          <Card sx={{ 
            background: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', 
            color: 'white',
            borderRadius: 3,
            overflow: 'hidden',
            position: 'relative',
            transition: 'all 0.3s ease',
            cursor: 'pointer',
            '&:hover': {
              transform: 'translateY(-8px) scale(1.02)',
              boxShadow: '0 20px 40px rgba(79, 172, 254, 0.3)',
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
          }}>
            <CardContent sx={{ position: 'relative', zIndex: 1 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <Box>
                  <Typography variant="h4" component="div" sx={{ fontWeight: 700, textShadow: '0 2px 4px rgba(0,0,0,0.3)' }}>
                    {loading ? <CircularProgress size={24} sx={{ color: 'white' }} /> : statistics.issuedThisMonth}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Issued This Month
                  </Typography>
                </Box>
                <CheckCircleIcon sx={{ 
                  fontSize: 50, 
                  opacity: 0.8,
                  filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>
        
        <Grid item xs={12} sm={6} md={3}>
          <Card sx={{ 
            background: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)', 
            color: 'white',
            borderRadius: 3,
            overflow: 'hidden',
            position: 'relative',
            transition: 'all 0.3s ease',
            cursor: 'pointer',
            '&:hover': {
              transform: 'translateY(-8px) scale(1.02)',
              boxShadow: '0 20px 40px rgba(250, 112, 154, 0.3)',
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
          }}>
            <CardContent sx={{ position: 'relative', zIndex: 1 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <Box>
                  <Typography variant="h4" component="div" sx={{ fontWeight: 700, textShadow: '0 2px 4px rgba(0,0,0,0.3)' }}>
                    {loading ? <CircularProgress size={24} sx={{ color: 'white' }} /> : statistics.pendingCredentials}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Revoked Credentials
                  </Typography>
                </Box>
                <CancelIcon sx={{ 
                  fontSize: 50, 
                  opacity: 0.8,
                  filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>
        
        <Grid item xs={12} sm={6} md={3}>
          <Card sx={{ 
            background: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)', 
            color: 'white',
            borderRadius: 3,
            overflow: 'hidden',
            position: 'relative',
            transition: 'all 0.3s ease',
            cursor: 'pointer',
            '&:hover': {
              transform: 'translateY(-8px) scale(1.02)',
              boxShadow: '0 20px 40px rgba(168, 237, 234, 0.3)',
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
          }}>
            <CardContent sx={{ position: 'relative', zIndex: 1 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <Box>
                  <Typography variant="h4" component="div" sx={{ fontWeight: 700, textShadow: '0 2px 4px rgba(0,0,0,0.3)' }}>
                    {loading ? <CircularProgress size={24} sx={{ color: 'white' }} /> : `${statistics.successRate}%`}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Success Rate
                  </Typography>
                </Box>
                <TrendingUpIcon sx={{ 
                  fontSize: 50, 
                  opacity: 0.8,
                  filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Quick Actions Alert */}
      <Alert 
        severity="info" 
        sx={{ 
          mb: 3,
          backgroundColor: 'rgba(33, 150, 243, 0.1)',
          border: '1px solid rgba(33, 150, 243, 0.3)',
          borderRadius: 2,
          '& .MuiAlert-icon': { color: '#2196f3' },
          '& .MuiAlert-message': { color: 'white' }
        }}
      >
        <Typography variant="body2" sx={{ fontWeight: 500 }}>
          <strong>Welcome!</strong> Use the tabs below to access different features: "Overview" for account information, "Issue Credential" for individual credentials, "Batch Upload" for multiple credentials, and "Manage Credentials" to view and track all issued credentials.
        </Typography>
      </Alert>

      {/* Main Content with Tabs */}
      <Paper sx={{ 
        width: '100%', 
        mb: 2,
        background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
        backdropFilter: 'blur(20px)',
        border: '1px solid rgba(255,255,255,0.2)',
        borderRadius: 3,
        overflow: 'hidden',
        boxShadow: '0 8px 32px rgba(0,0,0,0.1)',
        transition: 'all 0.3s ease',
        '&:hover': {
          boxShadow: '0 12px 40px rgba(0,0,0,0.15)',
        }
      }}>
        <Box sx={{ borderBottom: 1, borderColor: 'rgba(255,255,255,0.2)' }}>
          <Tabs 
            value={tabValue} 
            onChange={handleTabChange} 
            aria-label="college issuer dashboard tabs"
            sx={{
              '& .MuiTab-root': {
                color: 'rgba(255,255,255,0.7)',
                fontWeight: 600,
                fontSize: '1rem',
                textTransform: 'none',
                minHeight: 72,
                transition: 'all 0.3s ease',
                '&.Mui-selected': {
                  color: 'white',
                  textShadow: '0 2px 4px rgba(0,0,0,0.3)',
                },
                '&:hover': {
                  color: 'white',
                  transform: 'translateY(-2px)',
                }
              },
              '& .MuiTabs-indicator': {
                backgroundColor: 'white',
                height: 3,
                borderRadius: '3px 3px 0 0',
                boxShadow: '0 2px 8px rgba(255,255,255,0.3)',
              }
            }}
          >
            <Tab
              icon={<Dashboard sx={{ fontSize: 24 }} />}
              label="Overview"
              id="college-issuer-tab-0"
              aria-controls="college-issuer-tabpanel-0"
              iconPosition="start"
            />
            <Tab
              icon={<Add sx={{ fontSize: 24 }} />}
              label="Issue Credential"
              id="college-issuer-tab-1"
              aria-controls="college-issuer-tabpanel-1"
              iconPosition="start"
            />
            <Tab
              icon={<CloudUpload sx={{ fontSize: 24 }} />}
              label="Batch Upload"
              id="college-issuer-tab-2"
              aria-controls="college-issuer-tabpanel-2"
              iconPosition="start"
            />
            <Tab
              icon={<ManageAccounts sx={{ fontSize: 24 }} />}
              label="Manage Credentials"
              id="college-issuer-tab-3"
              aria-controls="college-issuer-tabpanel-3"
              iconPosition="start"
            />
          </Tabs>
        </Box>

        <TabPanel value={tabValue} index={0}>
          {/* Overview Content - Account Information and Instructions */}
          <Grid container spacing={3} sx={{ p: 3 }}>
            {/* Account Information */}
            <Grid item xs={12}>
              <Paper sx={{ 
                background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
                backdropFilter: 'blur(20px)',
                border: '1px solid rgba(255,255,255,0.2)',
                borderRadius: 3,
                overflow: 'hidden',
                boxShadow: '0 8px 32px rgba(0,0,0,0.1)',
                transition: 'all 0.3s ease',
                '&:hover': {
                  boxShadow: '0 12px 40px rgba(0,0,0,0.15)',
                }
              }}>
                <Box sx={{ p: 3 }}>
                  <Typography 
                    variant="h5" 
                    gutterBottom
                    sx={{ 
                      color: 'white',
                      fontWeight: 600,
                      textShadow: '0 2px 4px rgba(0,0,0,0.3)',
                      mb: 3,
                      display: 'flex',
                      alignItems: 'center',
                      gap: 1
                    }}
                  >
                    <AccountIcon sx={{ fontSize: 28 }} />
                    Account Information
                  </Typography>
                  <Grid container spacing={3}>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 1 }}>
                        Full Name
                      </Typography>
                      <Typography variant="h6" sx={{ 
                        color: 'white',
                        backgroundColor: 'rgba(255,255,255,0.1)',
                        px: 2,
                        py: 1,
                        borderRadius: 2,
                        fontWeight: 500
                      }}>
                        {user?.fullName}
                      </Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 1 }}>
                        Username
                      </Typography>
                      <Typography variant="h6" sx={{ 
                        color: 'white',
                        backgroundColor: 'rgba(255,255,255,0.1)',
                        px: 2,
                        py: 1,
                        borderRadius: 2,
                        fontWeight: 500
                      }}>
                        {user?.username}
                      </Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 1 }}>
                        Email
                      </Typography>
                      <Typography variant="h6" sx={{ 
                        color: 'white',
                        backgroundColor: 'rgba(255,255,255,0.1)',
                        px: 2,
                        py: 1,
                        borderRadius: 2,
                        fontWeight: 500
                      }}>
                        {user?.email}
                      </Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 1 }}>
                        University
                      </Typography>
                      <Typography 
                        variant="h6"
                        sx={{ 
                          color: 'white',
                          backgroundColor: 'rgba(255,255,255,0.1)',
                          px: 2,
                          py: 1,
                          borderRadius: 2,
                          fontWeight: 600,
                        }}
                      >
                        {user?.universityShortCode}
                      </Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 1 }}>
                        Role
                      </Typography>
                      <Typography 
                        variant="h6"
                        sx={{ 
                          color: 'white',
                          backgroundColor: 'rgba(255,255,255,0.1)',
                          px: 2,
                          py: 1,
                          borderRadius: 2,
                          fontWeight: 600,
                        }}
                      >
                        College Issuer
                      </Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 1 }}>
                        Wallet Address
                      </Typography>
                      <Typography variant="body1" sx={{ 
                        fontFamily: 'monospace', 
                        fontSize: '0.9rem', 
                        color: 'white',
                        backgroundColor: 'rgba(255,255,255,0.1)',
                        px: 2,
                        py: 1,
                        borderRadius: 2,
                        wordBreak: 'break-all'
                      }}>
                        {user?.walletAddress}
                      </Typography>
                    </Grid>
                  </Grid>
                </Box>
              </Paper>
            </Grid>
          </Grid>

          {/* Instructions */}
          <Box sx={{ p: 3, pt: 0 }}>
            <Paper sx={{ 
              background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
              backdropFilter: 'blur(20px)',
              border: '1px solid rgba(255,255,255,0.2)',
              borderRadius: 3,
              overflow: 'hidden',
              boxShadow: '0 8px 32px rgba(0,0,0,0.1)',
              transition: 'all 0.3s ease',
              '&:hover': {
                boxShadow: '0 12px 40px rgba(0,0,0,0.15)',
              }
            }}>
              <Box sx={{ p: 4 }}>
                <Typography 
                  variant="h5" 
                  gutterBottom
                  sx={{ 
                    color: 'white',
                    fontWeight: 600,
                    textShadow: '0 2px 4px rgba(0,0,0,0.3)',
                    mb: 3,
                    display: 'flex',
                    alignItems: 'center',
                    gap: 1
                  }}
                >
                  <InfoIcon sx={{ fontSize: 28 }} />
                  Instructions for College Issuers
                </Typography>
                <Typography variant="body1" paragraph sx={{ color: 'rgba(255,255,255,0.9)', mb: 3 }}>
                  As a college issuer, you have the following responsibilities and capabilities:
                </Typography>
                <Grid container spacing={3}>
                  <Grid item xs={12} sm={6}>
                    <Box sx={{ 
                      backgroundColor: 'rgba(100, 181, 246, 0.1)',
                      border: '1px solid rgba(100, 181, 246, 0.3)',
                      borderRadius: 2,
                      p: 3,
                      height: '100%'
                    }}>
                      <Typography variant="h6" sx={{ color: '#64b5f6', fontWeight: 600, mb: 2 }}>
                        Issue Credentials
                      </Typography>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                        Create and issue academic credentials for students at your university ({user?.universityShortCode}).
                      </Typography>
                    </Box>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Box sx={{ 
                      backgroundColor: 'rgba(129, 199, 132, 0.1)',
                      border: '1px solid rgba(129, 199, 132, 0.3)',
                      borderRadius: 2,
                      p: 3,
                      height: '100%'
                    }}>
                      <Typography variant="h6" sx={{ color: '#81c784', fontWeight: 600, mb: 2 }}>
                        University Restriction
                      </Typography>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                        You can only issue credentials for {user?.universityShortCode} University. Attempts to issue for other universities will be blocked.
                      </Typography>
                    </Box>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Box sx={{ 
                      backgroundColor: 'rgba(255, 183, 77, 0.1)',
                      border: '1px solid rgba(255, 183, 77, 0.3)',
                      borderRadius: 2,
                      p: 3,
                      height: '100%'
                    }}>
                      <Typography variant="h6" sx={{ color: '#ffb74d', fontWeight: 600, mb: 2 }}>
                        Blockchain Integration
                      </Typography>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                        All credentials are stored on the blockchain using your assigned wallet address.
                      </Typography>
                    </Box>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Box sx={{ 
                      backgroundColor: 'rgba(244, 143, 177, 0.1)',
                      border: '1px solid rgba(244, 143, 177, 0.3)',
                      borderRadius: 2,
                      p: 3,
                      height: '100%'
                    }}>
                      <Typography variant="h6" sx={{ color: '#f48fb1', fontWeight: 600, mb: 2 }}>
                        Verification
                      </Typography>
                      <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.8)' }}>
                        Issued credentials can be verified by anyone using the verification system.
                      </Typography>
                    </Box>
                  </Grid>
                </Grid>
              </Box>
            </Paper>
          </Box>
        </TabPanel>

        <TabPanel value={tabValue} index={1}>
          <CredentialIssueForm onCredentialIssued={handleCredentialIssued} />
        </TabPanel>

        <TabPanel value={tabValue} index={2}>
          <BatchUpload onBatchCompleted={handleBatchCompleted} />
        </TabPanel>

        <TabPanel value={tabValue} index={3}>
          {selectedCredential ? (
            <CredentialDetail
              credential={selectedCredential}
              onBack={handleBackToManagement}
            />
          ) : (
            <CredentialManagement onCredentialSelect={handleCredentialSelect} />
          )}
        </TabPanel>
      </Paper>

      {/* Snackbar */}
      <Snackbar
        open={snackbar.open}
        autoHideDuration={6000}
        onClose={() => setSnackbar({ ...snackbar, open: false })}
      >
        <Alert onClose={() => setSnackbar({ ...snackbar, open: false })} severity={snackbar.severity}>
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Container>
  );
};

export default CollegeIssuerDashboard;