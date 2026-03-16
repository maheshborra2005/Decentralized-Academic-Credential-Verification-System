import React, { useState, useEffect, useMemo, useCallback } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Button,
  Grid,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Alert,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Chip,
  CircularProgress,
  IconButton,
  Tooltip,
  Container,
  Snackbar,
  TablePagination,
  InputAdornment,
  FormControl,
  Select,
  MenuItem,
} from '@mui/material';
import {
  Add as AddIcon,
  People as PeopleIcon,
  School as SchoolIcon,
  Assignment as AssignmentIcon,
  Delete as DeleteIcon,
  Search as SearchIcon,
  AdminPanelSettings as AdminIcon,
  Security as SecurityIcon,
} from '@mui/icons-material';
import { useAuth } from '../../contexts/AuthContext';
import { adminApi, CreateCollegeIssuerRequest, CollegeIssuer } from '../../services/adminApi';

const CollegeAdminDashboard: React.FC = () => {
  const { user } = useAuth();
  const [collegeIssuers, setCollegeIssuers] = useState<CollegeIssuer[]>([]);
  const [loading, setLoading] = useState(false);
  const [openDialog, setOpenDialog] = useState(false);
  const [tabValue, setTabValue] = useState(0);
  const [snackbar, setSnackbar] = useState({ 
    open: false, 
    message: '', 
    severity: 'success' as 'success' | 'error' 
  });

  // Pagination states
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);

  // Search and filter states
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');

  const [newIssuer, setNewIssuer] = useState<CreateCollegeIssuerRequest>({
    username: '',
    password: '',
    fullName: '',
    email: '',
    walletAddress: '',
    privateKey: '',
  });

  // Optimized filtered data with memoization
  const filteredIssuers = useMemo(() => {
    if (!collegeIssuers.length) return [];
    
    return collegeIssuers.filter(issuer => {
      // Early return for empty filters
      if (!search && !statusFilter) return true;
      
      const matchesSearch = !search || 
        issuer.fullName.toLowerCase().includes(search.toLowerCase()) ||
        issuer.username.toLowerCase().includes(search.toLowerCase()) ||
        issuer.email.toLowerCase().includes(search.toLowerCase());
      
      const matchesStatus = !statusFilter || 
        (statusFilter === 'active' && issuer.isActive) ||
        (statusFilter === 'inactive' && !issuer.isActive);
      
      return matchesSearch && matchesStatus;
    });
  }, [collegeIssuers, search, statusFilter]);

  const paginatedIssuers = useMemo(() => {
    const startIndex = page * rowsPerPage;
    return filteredIssuers.slice(startIndex, startIndex + rowsPerPage);
  }, [filteredIssuers, page, rowsPerPage]);

  useEffect(() => {
    loadCollegeIssuers();
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const showSnackbar = (message: string, severity: 'success' | 'error') => {
    setSnackbar({ open: true, message, severity });
  };

  // Pagination handlers
  const handlePageChange = (_: unknown, newPage: number) => {
    setPage(newPage);
  };

  const handleRowsPerPageChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const handleSearchChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setSearch(event.target.value);
    setPage(0);
  };

  const clearFilters = () => {
    setSearch('');
    setStatusFilter('');
    setPage(0);
  };

  // Optimized date formatting with memoization
  const formatDate = useCallback((dateString: string | Date | number | undefined) => {
    if (!dateString) return 'N/A';
    
    try {
      let date: Date;
      
      if (typeof dateString === 'number') {
        const timestamp = dateString < 10000000000 ? dateString * 1000 : dateString;
        date = new Date(timestamp);
      } else if (typeof dateString === 'string') {
        if (dateString.includes('T') || dateString.includes('Z')) {
          date = new Date(dateString);
        } else if (dateString.match(/^\d+$/)) {
          const timestamp = parseInt(dateString);
          const finalTimestamp = timestamp < 10000000000 ? timestamp * 1000 : timestamp;
          date = new Date(finalTimestamp);
        } else {
          date = new Date(dateString);
        }
      } else {
        date = dateString;
      }
      
      if (isNaN(date.getTime())) {
        console.warn('Invalid date encountered:', dateString);
        return 'Invalid Date';
      }
      
      return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
      });
    } catch (error) {
      console.error('Error formatting date:', dateString, error);
      return 'Invalid Date';
    }
  }, []);

  const loadCollegeIssuers = async () => {
    setLoading(true);
    try {
      const response = await adminApi.getCollegeIssuers();
      const issuersData = response.issuers || [];
      
      // Sort by most recent first
      const sortedIssuers = issuersData.sort((a, b) => {
        let dateA: Date, dateB: Date;
        
        if (typeof a.createdAt === 'number') {
          const timestampA = a.createdAt < 10000000000 ? a.createdAt * 1000 : a.createdAt;
          dateA = new Date(timestampA);
        } else {
          dateA = a.createdAt ? new Date(a.createdAt) : new Date(0);
        }
        
        if (typeof b.createdAt === 'number') {
          const timestampB = b.createdAt < 10000000000 ? b.createdAt * 1000 : b.createdAt;
          dateB = new Date(timestampB);
        } else {
          dateB = b.createdAt ? new Date(b.createdAt) : new Date(0);
        }
        
        return dateB.getTime() - dateA.getTime();
      });
      
      setCollegeIssuers(sortedIssuers);
    } catch (err: any) {
      console.error('Failed to load college issuers:', err);
      showSnackbar('Failed to load college issuers: ' + (err.response?.data?.error || err.message), 'error');
      setCollegeIssuers([]);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateIssuer = async () => {
    if (!newIssuer.username || !newIssuer.password || !newIssuer.fullName || 
        !newIssuer.email || !newIssuer.walletAddress || !newIssuer.privateKey) {
      showSnackbar('All fields are required', 'error');
      return;
    }

    setLoading(true);

    try {
      const response = await adminApi.createCollegeIssuer(newIssuer);
      showSnackbar(response.message || 'College issuer created successfully', 'success');
      setOpenDialog(false);
      setNewIssuer({
        username: '',
        password: '',
        fullName: '',
        email: '',
        walletAddress: '',
        privateKey: '',
      });
      await loadCollegeIssuers();
    } catch (err: any) {
      console.error('Error creating college issuer:', err);
      showSnackbar(err.response?.data?.error || err.message || 'Failed to create college issuer', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleDeactivateIssuer = async (issuerId: number) => {
    if (!window.confirm('Are you sure you want to deactivate this issuer?')) {
      return;
    }

    try {
      setLoading(true);
      await adminApi.deactivateCollegeIssuer(issuerId);
      showSnackbar('College issuer deactivated successfully', 'success');
      await loadCollegeIssuers();
    } catch (err: any) {
      console.error('Error deactivating issuer:', err);
      showSnackbar(err.response?.data?.error || err.message || 'Failed to deactivate issuer', 'error');
    } finally {
      setLoading(false);
    }
  };

  const generateUsername = () => {
    if (user?.universityShortCode && newIssuer.fullName) {
      const username = `${user.universityShortCode.toLowerCase()}_issuer_${newIssuer.fullName.toLowerCase().replace(/\s+/g, '_')}`;
      setNewIssuer(prev => ({ ...prev, username }));
    }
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
          College Admin Dashboard
        </Typography>
        <Typography 
          variant="subtitle1" 
          sx={{
            color: 'rgba(255,255,255,0.9)',
            fontWeight: 300,
            textShadow: '0 1px 2px rgba(0,0,0,0.2)',
          }}
        >
          Welcome, {user?.fullName}! Manage issuers for {user?.universityShortCode} University.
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
                    {collegeIssuers.length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    College Issuers
                  </Typography>
                </Box>
                <PeopleIcon sx={{ 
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
                    {collegeIssuers.filter(issuer => issuer.isActive).length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Active Issuers
                  </Typography>
                </Box>
                <SecurityIcon sx={{ 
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
                    {user?.universityShortCode || 'N/A'}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    University
                  </Typography>
                </Box>
                <SchoolIcon sx={{ 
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
                    {collegeIssuers.filter(issuer => !issuer.isActive).length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Inactive Issuers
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
      </Grid>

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
        {/* Add Tabs */}
        <Box sx={{ borderBottom: 1, borderColor: 'rgba(255,255,255,0.2)' }}>
          <Box sx={{ display: 'flex', px: 3, pt: 2 }}>
            <Button
              variant={tabValue === 0 ? 'contained' : 'text'}
              onClick={() => setTabValue(0)}
              sx={{
                mr: 2,
                color: tabValue === 0 ? 'white' : 'rgba(255,255,255,0.7)',
                backgroundColor: tabValue === 0 ? 'rgba(255,255,255,0.2)' : 'transparent',
                fontWeight: 600,
                textTransform: 'none',
                '&:hover': {
                  backgroundColor: 'rgba(255,255,255,0.1)',
                  color: 'white',
                }
              }}
            >
              Account Information
            </Button>
            <Button
              variant={tabValue === 1 ? 'contained' : 'text'}
              onClick={() => setTabValue(1)}
              sx={{
                color: tabValue === 1 ? 'white' : 'rgba(255,255,255,0.7)',
                backgroundColor: tabValue === 1 ? 'rgba(255,255,255,0.2)' : 'transparent',
                fontWeight: 600,
                textTransform: 'none',
                '&:hover': {
                  backgroundColor: 'rgba(255,255,255,0.1)',
                  color: 'white',
                }
              }}
            >
              Manage Issuers
            </Button>
          </Box>
        </Box>

        {/* Account Information Tab */}
        {tabValue === 0 && (
          <Box sx={{ p: 3 }}>
            <Grid container spacing={3}>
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
                      <AdminIcon sx={{ fontSize: 28 }} />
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
                          College Admin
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
          </Box>
        )}

        {/* Manage Issuers Tab */}
        {tabValue === 1 && (
          <Box sx={{ p: 3 }}>
            <Box sx={{ mb: 3 }}>
              <Typography 
                variant="h5" 
                sx={{ 
                  color: 'white', 
                  fontWeight: 600,
                  textShadow: '0 2px 4px rgba(0,0,0,0.3)',
                  mb: 3
                }}
              >
                College Issuers Management
              </Typography>
            </Box>

          {/* Search and Filter Controls */}
          <Box sx={{ mb: 4 }}>
            <Box sx={{
              backgroundColor: 'rgba(255,255,255,0.95)',
              borderRadius: '20px',
              p: 3,
              boxShadow: '0 20px 60px rgba(0,0,0,0.1)',
              border: '1px solid rgba(255,255,255,0.8)',
              backdropFilter: 'blur(20px)',
            }}>
              <Box sx={{ display: 'flex', gap: 2, alignItems: 'flex-end', flexWrap: 'wrap' }}>
                {/* Search Field */}
                <Box sx={{ flex: '1 1 300px', minWidth: '250px' }}>
                  <Box>
                    <Typography variant="subtitle2" sx={{ 
                      color: '#374151',
                      fontWeight: 600,
                      mb: 1,
                      fontSize: '0.875rem',
                    }}>
                      Search Issuers
                    </Typography>
                    <TextField
                      fullWidth
                      placeholder="Type name, username, or email..."
                      value={search}
                      onChange={handleSearchChange}
                      sx={{
                        '& .MuiOutlinedInput-root': {
                          backgroundColor: 'white',
                          borderRadius: '12px',
                          fontSize: '0.95rem',
                          transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                          '& fieldset': {
                            borderColor: '#e5e7eb',
                            borderWidth: 2,
                          },
                          '&:hover fieldset': {
                            borderColor: '#667eea',
                          },
                          '&.Mui-focused fieldset': {
                            borderColor: '#667eea',
                            boxShadow: '0 0 0 3px rgba(102, 126, 234, 0.1)',
                          },
                        },
                        '& .MuiInputBase-input': {
                          py: 1.5,
                          color: '#374151',
                          fontWeight: 500,
                          '&::placeholder': {
                            color: '#9ca3af',
                            opacity: 1,
                          },
                        },
                      }}
                      InputProps={{
                        startAdornment: (
                          <InputAdornment position="start">
                            <SearchIcon sx={{ color: '#9ca3af', mr: 0.5 }} />
                          </InputAdornment>
                        ),
                      }}
                    />
                  </Box>
                </Box>

                {/* Filter Field and Clear Button */}
                <Box sx={{ flex: '0 0 auto', display: 'flex', gap: 1, alignItems: 'flex-end' }}>
                  <Box sx={{ width: '200px' }}>
                    <Typography variant="subtitle2" sx={{ 
                      color: '#374151',
                      fontWeight: 600,
                      mb: 1,
                      fontSize: '0.875rem',
                    }}>
                      Filter by Status
                    </Typography>
                    <FormControl fullWidth>
                      <Select
                        value={statusFilter}
                        onChange={(e) => {
                          setStatusFilter(e.target.value);
                          setPage(0);
                        }}
                        displayEmpty
                        sx={{
                          backgroundColor: 'white',
                          borderRadius: '12px',
                          fontSize: '0.95rem',
                          '& .MuiOutlinedInput-notchedOutline': {
                            borderColor: '#e5e7eb',
                            borderWidth: 2,
                          },
                          '&:hover .MuiOutlinedInput-notchedOutline': {
                            borderColor: '#667eea',
                          },
                          '&.Mui-focused .MuiOutlinedInput-notchedOutline': {
                            borderColor: '#667eea',
                            boxShadow: '0 0 0 3px rgba(102, 126, 234, 0.1)',
                          },
                          '& .MuiSelect-select': {
                            py: 1.5,
                            color: '#374151',
                            fontWeight: 500,
                          },
                        }}
                      >
                        <MenuItem value="" sx={{ color: '#9ca3af', fontStyle: 'italic' }}>
                          All Status
                        </MenuItem>
                        <MenuItem value="active" sx={{ fontWeight: 500 }}>
                          Active
                        </MenuItem>
                        <MenuItem value="inactive" sx={{ fontWeight: 500 }}>
                          Inactive
                        </MenuItem>
                      </Select>
                    </FormControl>
                  </Box>
                  
                  {/* Clear Button - directly adjacent */}
                  <Button
                    variant="outlined"
                    onClick={clearFilters}
                    sx={{
                      borderRadius: '12px',
                      borderColor: '#e5e7eb',
                      color: '#6b7280',
                      fontWeight: 600,
                      textTransform: 'none',
                      px: 1.5,
                      py: 1.5,
                      fontSize: '0.875rem',
                      borderWidth: 2,
                      height: '56px',
                      transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                      '&:hover': {
                        borderColor: '#f87171',
                        backgroundColor: 'rgba(248, 113, 113, 0.05)',
                        color: '#ef4444',
                        transform: 'translateY(-1px)',
                      },
                    }}
                  >
                    Clear Filters
                  </Button>
                </Box>

                {/* Add Button */}
                <Box sx={{ flex: '0 0 auto' }}>
                  <Button
                    variant="outlined"
                    startIcon={<AddIcon />}
                    onClick={() => setOpenDialog(true)}
                    sx={{
                      borderRadius: '12px',
                      borderColor: '#e5e7eb',
                      color: '#667eea',
                      fontWeight: 600,
                      textTransform: 'none',
                      px: 2,
                      py: 1.5,
                      fontSize: '0.875rem',
                      borderWidth: 2,
                      height: '56px',
                      transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                      '&:hover': {
                        borderColor: '#667eea',
                        backgroundColor: 'rgba(102, 126, 234, 0.05)',
                        color: '#5a67d8',
                        transform: 'translateY(-1px)',
                      },
                    }}
                  >
                    Add College Issuer
                  </Button>
                </Box>
              </Box>
            </Box>
          </Box>
          
          {loading ? (
            <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
              <CircularProgress sx={{ color: 'white' }} />
            </Box>
          ) : (
            <>
              <TableContainer 
                component={Paper} 
                sx={{ 
                  borderRadius: 4, 
                  overflow: 'hidden',
                  background: 'white',
                  border: '1px solid rgba(255,255,255,0.2)',
                  boxShadow: '0 12px 40px rgba(0,0,0,0.1)',
                  transition: 'all 0.3s ease',
                  '&:hover': {
                    boxShadow: '0 16px 50px rgba(0,0,0,0.15)',
                  }
                }}
              >
                <Table sx={{ minWidth: 650 }} size="medium">
                  <TableHead>
                    <TableRow sx={{ 
                      background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                      '& .MuiTableCell-head': {
                        color: 'white',
                        fontWeight: 700,
                        fontSize: '0.95rem',
                        textTransform: 'uppercase',
                        letterSpacing: '0.5px',
                        textShadow: '0 2px 4px rgba(0,0,0,0.3)',
                        borderBottom: 'none',
                        py: 2.5,
                      }
                    }}>
                      <TableCell>Username</TableCell>
                      <TableCell>Full Name</TableCell>
                      <TableCell>Email</TableCell>
                      <TableCell>University</TableCell>
                      <TableCell>Wallet Address</TableCell>
                      <TableCell>Status</TableCell>
                      <TableCell>Created Date</TableCell>
                      <TableCell align="center">Actions</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody sx={{ backgroundColor: 'white' }}>
                    {paginatedIssuers.map((issuer, index) => (
                      <TableRow 
                        key={issuer.id}
                        sx={{ 
                          backgroundColor: index % 2 === 0 ? 'white' : '#f8fafc',
                          transition: 'all 0.3s ease',
                          '&:hover': { 
                            backgroundColor: 'rgba(25, 118, 210, 0.08)',
                            transform: 'translateX(4px)',
                            boxShadow: '4px 0 12px rgba(25, 118, 210, 0.15)',
                          },
                          '& .MuiTableCell-root': {
                            borderBottom: '1px solid rgba(0,0,0,0.06)',
                            py: 2,
                          }
                        }}
                      >
                        <TableCell sx={{ 
                          fontWeight: 600,
                          color: '#2c3e50',
                          fontSize: '0.95rem',
                        }}>
                          {issuer.username}
                        </TableCell>
                        <TableCell>
                          <Typography variant="body2" sx={{ 
                            color: '#5a6c7d',
                            fontWeight: 500,
                          }}>
                            {issuer.fullName}
                          </Typography>
                        </TableCell>
                        <TableCell>
                          <Typography variant="body2" sx={{ 
                            color: '#1976d2',
                            fontWeight: 500,
                          }}>
                            {issuer.email}
                          </Typography>
                        </TableCell>
                        <TableCell>
                          <Typography 
                            variant="body2"
                            sx={{ 
                              color: '#5a6c7d',
                              fontWeight: 600,
                              fontSize: '0.875rem',
                            }}
                          >
                            {issuer.universityShortCode}
                          </Typography>
                        </TableCell>
                        <TableCell>
                          <Typography variant="body2" sx={{ 
                            fontFamily: 'monospace',
                            color: '#5a6c7d',
                            fontWeight: 500,
                            backgroundColor: 'rgba(0,0,0,0.04)',
                            px: 1.5,
                            py: 0.5,
                            borderRadius: 2,
                            display: 'inline-block',
                          }}>
                            {issuer.walletAddress.slice(0, 10)}...
                          </Typography>
                        </TableCell>
                        <TableCell>
                          <Chip 
                            label={issuer.isActive ? 'Active' : 'Inactive'} 
                            size="small"
                            sx={{ 
                              backgroundColor: issuer.isActive ? '#4caf50' : '#f44336',
                              color: 'white',
                              fontWeight: 700,
                              fontSize: '0.8rem',
                              boxShadow: issuer.isActive 
                                ? '0 2px 8px rgba(76, 175, 80, 0.3)' 
                                : '0 2px 8px rgba(244, 67, 54, 0.3)',
                              '&:hover': {
                                transform: 'translateY(-1px)',
                                boxShadow: issuer.isActive 
                                  ? '0 4px 12px rgba(76, 175, 80, 0.4)' 
                                  : '0 4px 12px rgba(244, 67, 54, 0.4)',
                              }
                            }}
                          />
                        </TableCell>
                        <TableCell>
                          <Typography variant="body2" sx={{ 
                            color: '#5a6c7d',
                            fontWeight: 500,
                            backgroundColor: 'rgba(0,0,0,0.04)',
                            px: 1.5,
                            py: 0.5,
                            borderRadius: 2,
                            display: 'inline-block',
                          }}>
                            {formatDate(issuer.createdAt)}
                          </Typography>
                        </TableCell>
                        <TableCell align="center">
                          {issuer.isActive && (
                            <Tooltip title="Deactivate Issuer">
                              <IconButton 
                                onClick={() => handleDeactivateIssuer(issuer.id)} 
                                size="small"
                                sx={{ 
                                  backgroundColor: 'rgba(211, 47, 47, 0.1)',
                                  color: '#d32f2f',
                                  transition: 'all 0.3s ease',
                                  '&:hover': { 
                                    backgroundColor: '#d32f2f',
                                    color: 'white',
                                    transform: 'translateY(-2px)',
                                    boxShadow: '0 4px 12px rgba(211, 47, 47, 0.3)',
                                  }
                                }}
                              >
                                <DeleteIcon fontSize="small" />
                              </IconButton>
                            </Tooltip>
                          )}
                        </TableCell>
                      </TableRow>
                    ))}
                    {paginatedIssuers.length === 0 && !loading && (
                      <TableRow sx={{ backgroundColor: 'white' }}>
                        <TableCell colSpan={8} align="center" sx={{ py: 6, backgroundColor: 'white' }}>
                          <Box sx={{ 
                            display: 'flex', 
                            flexDirection: 'column', 
                            alignItems: 'center', 
                            gap: 2,
                            color: '#9e9e9e',
                          }}>
                            <PeopleIcon sx={{ fontSize: 48, opacity: 0.5 }} />
                            <Typography variant="h6" sx={{ fontWeight: 500 }}>
                              No college issuers found
                            </Typography>
                            <Typography variant="body2">
                              Try adjusting your search criteria or add a new college issuer
                            </Typography>
                          </Box>
                        </TableCell>
                      </TableRow>
                    )}
                  </TableBody>
                </Table>
              </TableContainer>
              <Box sx={{ 
                display: 'flex', 
                justifyContent: 'center',
                mt: 3,
                p: 2,
                background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
                backdropFilter: 'blur(20px)',
                border: '1px solid rgba(255,255,255,0.2)',
                borderRadius: 3,
              }}>
                <TablePagination
                  rowsPerPageOptions={[5, 10, 25]}
                  component="div"
                  count={filteredIssuers.length}
                  rowsPerPage={rowsPerPage}
                  page={page}
                  onPageChange={handlePageChange}
                  onRowsPerPageChange={handleRowsPerPageChange}
                  sx={{
                    color: 'rgba(255,255,255,0.9)',
                    '& .MuiTablePagination-toolbar': {
                      minHeight: '48px',
                      paddingLeft: 1,
                      paddingRight: 1,
                    },
                    '& .MuiTablePagination-selectLabel, & .MuiTablePagination-displayedRows': {
                      fontSize: '0.875rem',
                      fontWeight: 600,
                      color: 'rgba(255,255,255,0.9)',
                    },
                    '& .MuiTablePagination-select': {
                      fontSize: '0.875rem',
                      color: 'rgba(255,255,255,0.9)',
                      backgroundColor: 'rgba(255,255,255,0.1)',
                      borderRadius: 2,
                      '&:focus': {
                        backgroundColor: 'rgba(255,255,255,0.2)',
                      }
                    },
                    '& .MuiTablePagination-actions': {
                      '& .MuiIconButton-root': {
                        padding: '6px',
                        color: 'rgba(255,255,255,0.8)',
                        backgroundColor: 'rgba(255,255,255,0.1)',
                        borderRadius: 2,
                        margin: '0 2px',
                        transition: 'all 0.3s ease',
                        '&:hover': {
                          backgroundColor: 'rgba(255,255,255,0.2)',
                          color: 'white',
                          transform: 'translateY(-1px)',
                        },
                        '&.Mui-disabled': {
                          color: 'rgba(255,255,255,0.3)',
                          backgroundColor: 'transparent',
                        }
                      },
                    },
                    '& .MuiInputBase-root': {
                      color: 'rgba(255,255,255,0.9)',
                    },
                    '& .MuiSelect-icon': {
                      color: 'rgba(255,255,255,0.7)',
                    }
                  }}
                />
              </Box>
            </>
          )}
          </Box>
        )}
      </Paper>

        {/* Create College Issuer Dialog */}
        <Dialog 
          open={openDialog} 
          onClose={() => setOpenDialog(false)} 
          maxWidth="md" 
          fullWidth
          PaperProps={{
            sx: {
              borderRadius: 3,
              boxShadow: '0 20px 40px rgba(0,0,0,0.1)'
            }
          }}
        >
          <DialogTitle sx={{ pb: 1, fontSize: '1.25rem', fontWeight: 600 }}>
            Create New College Issuer
          </DialogTitle>
          <DialogContent sx={{ pt: 2 }}>
            <Box sx={{ pt: 2 }}>
              <Grid container spacing={2}>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Full Name"
                    value={newIssuer.fullName}
                    onChange={(e) => setNewIssuer(prev => ({ ...prev, fullName: e.target.value }))}
                    margin="normal"
                    required
                  />
                </Grid>
                
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Email"
                    type="email"
                    value={newIssuer.email}
                    onChange={(e) => setNewIssuer(prev => ({ ...prev, email: e.target.value }))}
                    margin="normal"
                    required
                  />
                </Grid>

                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Username"
                    value={newIssuer.username}
                    onChange={(e) => setNewIssuer(prev => ({ ...prev, username: e.target.value }))}
                    margin="normal"
                    required
                    helperText={`Auto-generate for ${user?.universityShortCode} university`}
                    InputProps={{
                      endAdornment: (
                        <Button size="small" onClick={generateUsername}>
                          Generate
                        </Button>
                      ),
                    }}
                  />
                </Grid>

                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Password"
                    type="password"
                    value={newIssuer.password}
                    onChange={(e) => setNewIssuer(prev => ({ ...prev, password: e.target.value }))}
                    margin="normal"
                    required
                    helperText="Issuer will use this to login"
                  />
                </Grid>

                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Wallet Address"
                    value={newIssuer.walletAddress}
                    onChange={(e) => setNewIssuer(prev => ({ ...prev, walletAddress: e.target.value }))}
                    margin="normal"
                    required
                    helperText="Enter the Ethereum wallet address"
                  />
                </Grid>

                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Private Key"
                    value={newIssuer.privateKey}
                    onChange={(e) => setNewIssuer(prev => ({ ...prev, privateKey: e.target.value }))}
                    margin="normal"
                    required
                    type="password"
                    helperText="Private key for blockchain transactions"
                  />
                </Grid>
              </Grid>
            </Box>
          </DialogContent>
          <DialogActions sx={{ p: 3, gap: 1 }}>
            <Button 
              onClick={() => setOpenDialog(false)}
              variant="outlined"
              sx={{ minWidth: 100 }}
            >
              Cancel
            </Button>
            <Button
              onClick={handleCreateIssuer}
              variant="contained"
              disabled={loading}
              sx={{ minWidth: 120 }}
            >
              {loading ? <CircularProgress size={20} /> : 'Create Issuer'}
            </Button>
          </DialogActions>
        </Dialog>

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

export default CollegeAdminDashboard;