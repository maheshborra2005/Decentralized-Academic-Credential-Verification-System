import React, { useState, useEffect } from 'react';
import {
  Box,
  Container,
  Typography,
  Tabs,
  Tab,
  Paper,
  Grid,
  Card,
  CardContent,
  Alert,
  Snackbar,
  CircularProgress,
} from '@mui/material';
import {
  Dashboard,
  Add,
  CloudUpload,
  ManageAccounts,
  Assignment as AssignmentIcon,
  CheckCircle as CheckCircleIcon,
  Cancel as CancelIcon,
  TrendingUp as TrendingUpIcon,
  School as SchoolIcon,
} from '@mui/icons-material';
import { useAuth } from '../../contexts/AuthContext';
import CredentialIssueForm from './CredentialIssueForm';
import BatchUpload from './BatchUpload';
import CredentialManagement from './CredentialManagement';
import CredentialDetail from '../CredentialDetail';
import { CredentialSummaryResponse } from '../../types';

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
      id={`issuer-tabpanel-${index}`}
      aria-labelledby={`issuer-tab-${index}`}
      {...other}
    >
      {value === index && <Box sx={{ pt: 3 }}>{children}</Box>}
    </div>
  );
}

const IssuerDashboard: React.FC = () => {
  const { user } = useAuth();
  const [tabValue, setTabValue] = useState(0);
  const [selectedCredential, setSelectedCredential] = useState<CredentialSummaryResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [snackbar, setSnackbar] = useState({ 
    open: false, 
    message: '', 
    severity: 'success' as 'success' | 'error' 
  });

  // Real statistics from API
  const [statistics, setStatistics] = useState({
    totalCredentials: 0,
    issuedThisMonth: 0,
    revokedCredentials: 0,
    successRate: 0,
  });

  useEffect(() => {
    loadStatistics();
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const loadStatistics = async () => {
    setLoading(true);
    try {
      // Get all issued credentials for the current user
      const { issuerApi } = await import('../../services/issuerApi');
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
        revokedCredentials,
        successRate: Math.round(successRate * 10) / 10, // Round to 1 decimal place
      });
      
      if (totalCredentials === 0) {
        showSnackbar('No credentials found. Issue your first credential to see statistics.', 'success');
      }
    } catch (error) {
      console.error('Error loading statistics:', error);
      showSnackbar('Error loading statistics', 'error');
      // Set default values on error
      setStatistics({
        totalCredentials: 0,
        issuedThisMonth: 0,
        revokedCredentials: 0,
        successRate: 0,
      });
    } finally {
      setLoading(false);
    }
  };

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
    setTabValue(2);
    // Refresh statistics
    loadStatistics();
    showSnackbar('Credential issued successfully!', 'success');
  };

  const handleBatchCompleted = (batchId: string) => {
    // Switch to management tab to show the batch results
    setTabValue(2);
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
          <Dashboard 
            sx={{ 
              fontSize: 40,
              color: 'white',
              filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
            }} 
          />
          Issuer Dashboard
        </Typography>
        <Typography 
          variant="subtitle1" 
          sx={{
            color: 'rgba(255,255,255,0.9)',
            fontWeight: 300,
            textShadow: '0 1px 2px rgba(0,0,0,0.2)',
          }}
        >
          Welcome, {user?.fullName}! Issue and manage academic credentials for {user?.universityShortCode} University.
        </Typography>
      </Box>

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
                    {loading ? <CircularProgress size={24} sx={{ color: 'white' }} /> : statistics.revokedCredentials}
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

      {/* Enhanced Quick Actions Alert */}
      <Alert 
        severity="info" 
        sx={{ 
          mb: 3,
          background: 'linear-gradient(135deg, rgba(33, 150, 243, 0.15) 0%, rgba(33, 150, 243, 0.05) 100%)',
          backdropFilter: 'blur(20px)',
          border: '1px solid rgba(33, 150, 243, 0.3)',
          borderRadius: 3,
          boxShadow: '0 8px 32px rgba(33, 150, 243, 0.1)',
          '& .MuiAlert-icon': { color: '#2196f3' },
          '& .MuiAlert-message': { color: 'white' }
        }}
      >
        <Typography variant="body1" sx={{ fontWeight: 600, mb: 1 }}>
          🚀 Enhanced Credential Management System
        </Typography>
        <Typography variant="body2" sx={{ fontWeight: 400, opacity: 0.9 }}>
          <strong>Issue Credential:</strong> Create individual credentials with advanced validation • 
          <strong> Batch Upload:</strong> Process multiple credentials efficiently • 
          <strong> Manage Credentials:</strong> Advanced search, filtering, and date range analysis
        </Typography>
      </Alert>

      {/* Main Content */}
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
            aria-label="issuer dashboard tabs"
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
              icon={<Add sx={{ fontSize: 24 }} />}
              label="Issue Credential"
              id="issuer-tab-0"
              aria-controls="issuer-tabpanel-0"
              iconPosition="start"
            />
            <Tab
              icon={<CloudUpload sx={{ fontSize: 24 }} />}
              label="Batch Upload"
              id="issuer-tab-1"
              aria-controls="issuer-tabpanel-1"
              iconPosition="start"
            />
            <Tab
              icon={<ManageAccounts sx={{ fontSize: 24 }} />}
              label="Manage Credentials"
              id="issuer-tab-2"
              aria-controls="issuer-tabpanel-2"
              iconPosition="start"
            />
          </Tabs>
        </Box>

        <TabPanel value={tabValue} index={0}>
          <CredentialIssueForm onCredentialIssued={handleCredentialIssued} />
        </TabPanel>

        <TabPanel value={tabValue} index={1}>
          <BatchUpload onBatchCompleted={handleBatchCompleted} />
        </TabPanel>

        <TabPanel value={tabValue} index={2}>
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

      {/* University Info Footer */}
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
            variant="h6" 
            sx={{ 
              color: 'white', 
              fontWeight: 600,
              textShadow: '0 2px 4px rgba(0,0,0,0.3)',
              mb: 2,
              display: 'flex',
              alignItems: 'center',
              gap: 1
            }}
          >
            <SchoolIcon sx={{ fontSize: 28 }} />
            University Information
          </Typography>
          <Grid container spacing={3}>
            <Grid item xs={12} sm={6}>
              <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 1 }}>
                Institution
              </Typography>
              <Typography variant="h6" sx={{ 
                color: 'white',
                backgroundColor: 'rgba(255,255,255,0.1)',
                px: 2,
                py: 1,
                borderRadius: 2,
                fontWeight: 500
              }}>
                {user?.universityShortCode} University
              </Typography>
            </Grid>
            <Grid item xs={12} sm={6}>
              <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)', mb: 1 }}>
                Issuer Role
              </Typography>
              <Typography variant="h6" sx={{ 
                color: 'white',
                backgroundColor: 'rgba(255,255,255,0.1)',
                px: 2,
                py: 1,
                borderRadius: 2,
                fontWeight: 500
              }}>
                Academic Credential Issuer
              </Typography>
            </Grid>
          </Grid>
        </Box>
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

export default IssuerDashboard;