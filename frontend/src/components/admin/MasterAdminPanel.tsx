import React, { useState, useEffect, useMemo, useCallback } from 'react';
import {
  Container,
  Grid,
  Card,
  CardContent,
  Typography,
  Button,
  Box,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  IconButton,
  Chip,
  Alert,
  Snackbar,
  CircularProgress,
  Tabs,
  Tab,
  TablePagination,
  InputAdornment,
  FormControl,
  Select,
  MenuItem
} from '@mui/material';
import {
  Add as AddIcon,
  Edit as EditIcon,
  Delete as DeleteIcon,
  School as SchoolIcon,
  AdminPanelSettings as AdminIcon,
  Business as UniversityIcon,
  Assignment as IssuerIcon,
  Search as SearchIcon
} from '@mui/icons-material';
import { useAuth } from '../../contexts/AuthContext';
import { adminApi } from '../../services/adminApi';

interface University {
  id: number;
  name: string;
  shortCode: string;
  country?: string;
  address?: string;
  website?: string;
  createdAt?: string | Date | number;
}

interface CollegeAdmin {
  id: number;
  username: string;
  fullName: string;
  email: string;
  walletAddress: string;
  universityShortCode: string;
  createdAt: string | Date | number;
  isActive: boolean;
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
      id={`simple-tabpanel-${index}`}
      aria-labelledby={`simple-tab-${index}`}
      {...other}
    >
      {value === index && <Box sx={{ p: 3 }}>{children}</Box>}
    </div>
  );
}

const MasterAdminPanel: React.FC = () => {
  const { user } = useAuth();
  const [tabValue, setTabValue] = useState(0);
  const [universities, setUniversities] = useState<University[]>([]);
  const [collegeAdmins, setCollegeAdmins] = useState<CollegeAdmin[]>([]);
  const [loading, setLoading] = useState(false);
  const [openUniversityDialog, setOpenUniversityDialog] = useState(false);
  const [openAdminDialog, setOpenAdminDialog] = useState(false);
  const [editingUniversity, setEditingUniversity] = useState<University | null>(null);
  const [snackbar, setSnackbar] = useState({ 
    open: false, 
    message: '', 
    severity: 'success' as 'success' | 'error' 
  });

  // Pagination states
  const [universityPage, setUniversityPage] = useState(0);
  const [universityRowsPerPage, setUniversityRowsPerPage] = useState(10);
  const [adminPage, setAdminPage] = useState(0);
  const [adminRowsPerPage, setAdminRowsPerPage] = useState(10);

  // Search and filter states
  const [universitySearch, setUniversitySearch] = useState('');
  const [universityCountryFilter, setUniversityCountryFilter] = useState('');
  const [adminSearch, setAdminSearch] = useState('');
  const [adminStatusFilter, setAdminStatusFilter] = useState('');

  // Form states
  const [universityForm, setUniversityForm] = useState({
    name: '',
    shortCode: '',
    country: '',
    address: '',
    website: ''
  });

  const [adminForm, setAdminForm] = useState({
    username: '',
    password: '',
    fullName: '',
    email: '',
    walletAddress: '',
    privateKey: '',
    universityShortCode: ''
  });

  // Optimized filtered data with memoization
  const filteredUniversities = useMemo(() => {
    if (!universities.length) return [];
    
    return universities.filter(university => {
      // Early return for empty filters
      if (!universitySearch && !universityCountryFilter) return true;
      
      const matchesSearch = !universitySearch || 
        university.name.toLowerCase().includes(universitySearch.toLowerCase()) ||
        university.shortCode.toLowerCase().includes(universitySearch.toLowerCase());
      
      const matchesCountry = !universityCountryFilter || 
        university.country?.toLowerCase().includes(universityCountryFilter.toLowerCase());
      
      return matchesSearch && matchesCountry;
    });
  }, [universities, universitySearch, universityCountryFilter]);

  const filteredAdmins = useMemo(() => {
    if (!collegeAdmins.length) return [];
    
    return collegeAdmins.filter(admin => {
      // Early return for empty filters
      if (!adminSearch && !adminStatusFilter) return true;
      
      const matchesSearch = !adminSearch || 
        admin.fullName.toLowerCase().includes(adminSearch.toLowerCase()) ||
        admin.username.toLowerCase().includes(adminSearch.toLowerCase()) ||
        admin.email.toLowerCase().includes(adminSearch.toLowerCase());
      
      const matchesStatus = !adminStatusFilter || 
        (adminStatusFilter === 'active' && admin.isActive) ||
        (adminStatusFilter === 'inactive' && !admin.isActive);
      
      return matchesSearch && matchesStatus;
    });
  }, [collegeAdmins, adminSearch, adminStatusFilter]);

  const paginatedUniversities = useMemo(() => {
    const startIndex = universityPage * universityRowsPerPage;
    return filteredUniversities.slice(startIndex, startIndex + universityRowsPerPage);
  }, [filteredUniversities, universityPage, universityRowsPerPage]);

  const paginatedAdmins = useMemo(() => {
    const startIndex = adminPage * adminRowsPerPage;
    return filteredAdmins.slice(startIndex, startIndex + adminRowsPerPage);
  }, [filteredAdmins, adminPage, adminRowsPerPage]);

  // Get unique countries and universities for filters
  const availableCountries = useMemo(() => {
    const countries = universities
      .map(u => u.country)
      .filter(Boolean)
      .filter((country, index, arr) => arr.indexOf(country) === index)
      .sort();
    return countries;
  }, [universities]);

  useEffect(() => {
    loadData();
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const loadData = async () => {
    setLoading(true);
    try {
      // Load data in parallel but with error handling for each
      const [universitiesResult, adminsResult] = await Promise.allSettled([
        adminApi.getAllUniversitiesForManagement(),
        adminApi.getAllCollegeAdmins()
      ]);
      
      // Handle universities data
      if (universitiesResult.status === 'fulfilled') {
        const universitiesData = universitiesResult.value.universities || [];
        
        const sortedUniversities = universitiesData.sort((a, b) => {
          // Handle missing createdAt fields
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
          
          // Sort by most recent first (descending order)
          return dateB.getTime() - dateA.getTime();
        });
        
        setUniversities(sortedUniversities);
      } else {
        console.error('Failed to load universities:', universitiesResult.reason);
        setUniversities([]);
      }
      
      // Handle admins data
      if (adminsResult.status === 'fulfilled') {
        const adminsData = adminsResult.value.admins || [];
        
        const sortedAdmins = adminsData.sort((a, b) => {
          let dateA: Date, dateB: Date;
          
          if (typeof a.createdAt === 'number') {
            const timestampA = a.createdAt < 10000000000 ? a.createdAt * 1000 : a.createdAt;
            dateA = new Date(timestampA);
          } else {
            dateA = new Date(a.createdAt);
          }
          
          if (typeof b.createdAt === 'number') {
            const timestampB = b.createdAt < 10000000000 ? b.createdAt * 1000 : b.createdAt;
            dateB = new Date(timestampB);
          } else {
            dateB = new Date(b.createdAt);
          }
          
          // Sort by most recent first (descending order)
          return dateB.getTime() - dateA.getTime();
        });
        
        setCollegeAdmins(sortedAdmins);
      } else {
        console.error('Failed to load admins:', adminsResult.reason);
        setCollegeAdmins([]);
      }
      
    } catch (error) {
      console.error('Error loading data:', error);
      showSnackbar('Error loading data', 'error');
      // Set empty arrays to prevent UI issues
      setUniversities([]);
      setCollegeAdmins([]);
    } finally {
      setLoading(false);
    }
  };

  const showSnackbar = (message: string, severity: 'success' | 'error') => {
    setSnackbar({ open: true, message, severity });
  };

  const handleTabChange = (event: React.SyntheticEvent, newValue: number) => {
    setTabValue(newValue);
    // Reset pagination when switching tabs
    setUniversityPage(0);
    setAdminPage(0);
  };

  // Pagination handlers
  const handleUniversityPageChange = (_: unknown, newPage: number) => {
    setUniversityPage(newPage);
  };

  const handleUniversityRowsPerPageChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setUniversityRowsPerPage(parseInt(event.target.value, 10));
    setUniversityPage(0);
  };

  const handleAdminPageChange = (_: unknown, newPage: number) => {
    setAdminPage(newPage);
  };

  const handleAdminRowsPerPageChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setAdminRowsPerPage(parseInt(event.target.value, 10));
    setAdminPage(0);
  };

  const handleUniversitySearchChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setUniversitySearch(event.target.value);
    setUniversityPage(0);
  };

  const handleAdminSearchChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setAdminSearch(event.target.value);
    setAdminPage(0);
  };

  const clearUniversityFilters = () => {
    setUniversitySearch('');
    setUniversityCountryFilter('');
    setUniversityPage(0);
  };

  const clearAdminFilters = () => {
    setAdminSearch('');
    setAdminStatusFilter('');
    setAdminPage(0);
  };

  // Optimized date formatting with memoization
  const formatDate = useCallback((dateString: string | Date | number | undefined) => {
    if (!dateString) return 'N/A';
    
    try {
      let date: Date;
      
      if (typeof dateString === 'number') {
        // Handle Unix timestamp (seconds or milliseconds)
        // If the number is less than 10^10, it's likely in seconds, so convert to milliseconds
        const timestamp = dateString < 10000000000 ? dateString * 1000 : dateString;
        date = new Date(timestamp);
      } else if (typeof dateString === 'string') {
        // Handle different string formats
        if (dateString.includes('T') || dateString.includes('Z')) {
          // ISO format (e.g., "2024-01-13T10:30:00Z" or "2024-01-13T10:30:00.123Z")
          date = new Date(dateString);
        } else if (dateString.match(/^\d+$/)) {
          // Unix timestamp string (milliseconds)
          const timestamp = parseInt(dateString);
          const finalTimestamp = timestamp < 10000000000 ? timestamp * 1000 : timestamp;
          date = new Date(finalTimestamp);
        } else {
          // Try parsing as-is
          date = new Date(dateString);
        }
      } else {
        date = dateString;
      }
      
      // Check if date is valid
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

  const handleCreateUniversity = async () => {
    try {
      setLoading(true);
      if (editingUniversity) {
        await adminApi.updateUniversity(editingUniversity.id, universityForm);
        showSnackbar('University updated successfully', 'success');
      } else {
        await adminApi.createUniversity(universityForm);
        showSnackbar('University created successfully', 'success');
      }
      setOpenUniversityDialog(false);
      setEditingUniversity(null);
      setUniversityForm({ name: '', shortCode: '', country: '', address: '', website: '' });
      loadData();
    } catch (error) {
      console.error('Error saving university:', error);
      showSnackbar('Error saving university', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateAdmin = async () => {
    try {
      setLoading(true);
      await adminApi.createCollegeAdmin(adminForm);
      showSnackbar('College Admin created successfully', 'success');
      setOpenAdminDialog(false);
      setAdminForm({
        username: '',
        password: '',
        fullName: '',
        email: '',
        walletAddress: '',
        privateKey: '',
        universityShortCode: ''
      });
      loadData();
    } catch (error) {
      console.error('Error creating admin:', error);
      showSnackbar('Error creating admin', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleEditUniversity = (university: University) => {
    setEditingUniversity(university);
    setUniversityForm({
      name: university.name,
      shortCode: university.shortCode,
      country: university.country || '',
      address: university.address || '',
      website: university.website || ''
    });
    setOpenUniversityDialog(true);
  };

  const handleDeleteUniversity = async (universityId: number) => {
    if (window.confirm('Are you sure you want to delete this university?')) {
      try {
        setLoading(true);
        await adminApi.deleteUniversity(universityId);
        showSnackbar('University deleted successfully', 'success');
        loadData();
      } catch (error) {
        console.error('Error deleting university:', error);
        showSnackbar('Error deleting university', 'error');
      } finally {
        setLoading(false);
      }
    }
  };

  const handleDeactivateAdmin = async (adminId: number) => {
    if (window.confirm('Are you sure you want to deactivate this admin?')) {
      try {
        setLoading(true);
        await adminApi.deactivateCollegeAdmin(adminId);
        showSnackbar('Admin deactivated successfully', 'success');
        loadData();
      } catch (error) {
        console.error('Error deactivating admin:', error);
        showSnackbar('Error deactivating admin', 'error');
      } finally {
        setLoading(false);
      }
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
          Master Admin Dashboard
        </Typography>
        <Typography 
          variant="subtitle1" 
          sx={{
            color: 'rgba(255,255,255,0.9)',
            fontWeight: 300,
            textShadow: '0 1px 2px rgba(0,0,0,0.2)',
          }}
        >
          Welcome, {user?.fullName}! Manage universities and college administrators.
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
                    {universities.length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Universities
                  </Typography>
                </Box>
                <UniversityIcon sx={{ 
                  fontSize: 50, 
                  opacity: 0.8,
                  filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                  transition: 'all 0.3s ease',
                }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <Card sx={{ 
            background: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', 
            color: 'white',
            borderRadius: 3,
            overflow: 'hidden',
            position: 'relative',
            transition: 'all 0.3s ease',
            cursor: 'pointer',
            '&:hover': {
              transform: 'translateY(-8px) scale(1.02)',
              boxShadow: '0 20px 40px rgba(240, 147, 251, 0.3)',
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
                    {collegeAdmins.length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    College Admins
                  </Typography>
                </Box>
                <AdminIcon sx={{ 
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
                    {collegeAdmins.filter(admin => admin.isActive).length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Active Admins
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
                    {availableCountries.length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Countries
                  </Typography>
                </Box>
                <IssuerIcon sx={{ 
                  fontSize: 50, 
                  opacity: 0.8,
                  filter: 'drop-shadow(0 2px 4px rgba(0,0,0,0.3))',
                }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Tabs */}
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
        <Tabs 
          value={tabValue} 
          onChange={handleTabChange} 
          aria-label="admin tabs"
          sx={{
            '& .MuiTab-root': {
              color: 'rgba(255,255,255,0.7)',
              fontWeight: 600,
              fontSize: '1rem',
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
          <Tab label="Account" />
          <Tab label="Universities" />
          <Tab label="College Admins" />
        </Tabs>

        {/* Account Tab */}
        <TabPanel value={tabValue} index={0}>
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
                        Master Admin
                      </Typography>
                    </Grid>
                    <Grid item xs={12}>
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
        </TabPanel>

        {/* Universities Tab */}
        <TabPanel value={tabValue} index={1}>

          {/* Search and Filter Controls for Universities */}
          <Box sx={{ mb: 4 }}>
            {/* Search and Filter Controls */}
            <Box sx={{
              backgroundColor: 'rgba(255,255,255,0.95)',
              borderRadius: '20px',
              p: 4,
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
                      Search Universities
                    </Typography>
                    <TextField
                      fullWidth
                      placeholder="Type university name or code..."
                      value={universitySearch}
                      onChange={handleUniversitySearchChange}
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
                      Filter by Country
                    </Typography>
                    <FormControl fullWidth>
                      <Select
                        value={universityCountryFilter}
                        onChange={(e) => {
                          setUniversityCountryFilter(e.target.value);
                          setUniversityPage(0);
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
                          All Countries
                        </MenuItem>
                        {availableCountries.map((country) => (
                          <MenuItem key={country} value={country} sx={{ fontWeight: 500 }}>
                            {country}
                          </MenuItem>
                        ))}
                      </Select>
                    </FormControl>
                  </Box>
                  
                  {/* Clear Button - directly adjacent */}
                  <Button
                    variant="outlined"
                    onClick={clearUniversityFilters}
                    sx={{
                      borderRadius: '12px',
                      borderColor: '#e5e7eb',
                      color: '#6b7280',
                      fontWeight: 600,
                      textTransform: 'none',
                      px: 2,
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
                    onClick={() => setOpenUniversityDialog(true)}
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
                    Add University
                  </Button>
                </Box>
              </Box>
            </Box>
          </Box>
          
          {loading ? (
            <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
              <CircularProgress />
            </Box>
          ) : (
            <>
              <TableContainer 
                component={Paper} 
                sx={{ 
                  borderRadius: 4, 
                  overflow: 'hidden',
                  background: 'linear-gradient(135deg, rgba(255,255,255,0.95) 0%, rgba(255,255,255,0.9) 100%)',
                  backdropFilter: 'blur(20px)',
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
                      <TableCell>Name</TableCell>
                      <TableCell>Short Code</TableCell>
                      <TableCell>Country</TableCell>
                      <TableCell>Website</TableCell>
                      <TableCell>Created Date</TableCell>
                      <TableCell align="center">Actions</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {paginatedUniversities.map((university, index) => (
                      <TableRow 
                        key={university.id}
                        sx={{ 
                          backgroundColor: index % 2 === 0 ? 'rgba(255,255,255,0.8)' : 'rgba(248,250,252,0.8)',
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
                          {university.name}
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
                            {university.shortCode}
                          </Typography>
                        </TableCell>
                        <TableCell sx={{ color: '#5a6c7d', fontWeight: 500 }}>
                          {university.country || 'N/A'}
                        </TableCell>
                        <TableCell>
                          {university.website ? (
                            <a 
                              href={university.website} 
                              target="_blank" 
                              rel="noopener noreferrer"
                              style={{ 
                                color: '#1976d2', 
                                textDecoration: 'none',
                                fontWeight: 500,
                                transition: 'all 0.3s ease',
                              }}
                              onMouseEnter={(e) => {
                                const target = e.target as HTMLElement;
                                target.style.color = '#1565c0';
                                target.style.textDecoration = 'underline';
                              }}
                              onMouseLeave={(e) => {
                                const target = e.target as HTMLElement;
                                target.style.color = '#1976d2';
                                target.style.textDecoration = 'none';
                              }}
                            >
                              {university.website.length > 30 
                                ? `${university.website.substring(0, 30)}...` 
                                : university.website}
                            </a>
                          ) : (
                            <Typography variant="body2" sx={{ color: '#9e9e9e', fontStyle: 'italic' }}>
                              N/A
                            </Typography>
                          )}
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
                            {formatDate(university.createdAt)}
                          </Typography>
                        </TableCell>
                        <TableCell align="center">
                          <Box sx={{ display: 'flex', gap: 1, justifyContent: 'center' }}>
                            <IconButton 
                              onClick={() => handleEditUniversity(university)} 
                              size="small"
                              sx={{ 
                                backgroundColor: 'rgba(25, 118, 210, 0.1)',
                                color: '#1976d2',
                                transition: 'all 0.3s ease',
                                '&:hover': { 
                                  backgroundColor: '#1976d2',
                                  color: 'white',
                                  transform: 'translateY(-2px)',
                                  boxShadow: '0 4px 12px rgba(25, 118, 210, 0.3)',
                                }
                              }}
                            >
                              <EditIcon fontSize="small" />
                            </IconButton>
                            <IconButton 
                              onClick={() => handleDeleteUniversity(university.id)} 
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
                          </Box>
                        </TableCell>
                      </TableRow>
                    ))}
                    {paginatedUniversities.length === 0 && !loading && (
                      <TableRow>
                        <TableCell colSpan={6} align="center" sx={{ py: 6 }}>
                          <Box sx={{ 
                            display: 'flex', 
                            flexDirection: 'column', 
                            alignItems: 'center', 
                            gap: 2,
                            color: '#9e9e9e',
                          }}>
                            <SchoolIcon sx={{ fontSize: 48, opacity: 0.5 }} />
                            <Typography variant="h6" sx={{ fontWeight: 500 }}>
                              No universities found
                            </Typography>
                            <Typography variant="body2">
                              Try adjusting your search criteria or add a new university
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
                  count={filteredUniversities.length}
                  rowsPerPage={universityRowsPerPage}
                  page={universityPage}
                  onPageChange={handleUniversityPageChange}
                  onRowsPerPageChange={handleUniversityRowsPerPageChange}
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
        </TabPanel>

        {/* College Admins Tab */}
        <TabPanel value={tabValue} index={2}>

          {/* Search and Filter Controls for Admins */}
          <Box sx={{ mb: 4 }}>
            {/* Search and Filter Controls */}
            <Box sx={{
              backgroundColor: 'rgba(255,255,255,0.95)',
              borderRadius: '20px',
              p: 4,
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
                      Search Admins
                    </Typography>
                    <TextField
                      fullWidth
                      placeholder="Type name, username, or email..."
                      value={adminSearch}
                      onChange={handleAdminSearchChange}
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
                        value={adminStatusFilter}
                        onChange={(e) => {
                          setAdminStatusFilter(e.target.value);
                          setAdminPage(0);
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
                    onClick={clearAdminFilters}
                    sx={{
                      borderRadius: '12px',
                      borderColor: '#e5e7eb',
                      color: '#6b7280',
                      fontWeight: 600,
                      textTransform: 'none',
                      px: 2,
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
                    onClick={() => setOpenAdminDialog(true)}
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
                    Add College Admin
                  </Button>
                </Box>
              </Box>
            </Box>
          </Box>
          
          {loading ? (
            <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
              <CircularProgress />
            </Box>
          ) : (
            <>
              <TableContainer 
                component={Paper} 
                sx={{ 
                  borderRadius: 4, 
                  overflow: 'hidden',
                  background: 'linear-gradient(135deg, rgba(255,255,255,0.95) 0%, rgba(255,255,255,0.9) 100%)',
                  backdropFilter: 'blur(20px)',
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
                      <TableCell>Full Name</TableCell>
                      <TableCell>Username</TableCell>
                      <TableCell>Email</TableCell>
                      <TableCell>University</TableCell>
                      <TableCell>Status</TableCell>
                      <TableCell>Created Date</TableCell>
                      <TableCell align="center">Actions</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {paginatedAdmins.map((admin, index) => (
                      <TableRow 
                        key={admin.id}
                        sx={{ 
                          backgroundColor: index % 2 === 0 ? 'rgba(255,255,255,0.8)' : 'rgba(248,250,252,0.8)',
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
                          {admin.fullName}
                        </TableCell>
                        <TableCell>
                          <Typography variant="body2" sx={{ 
                            fontFamily: 'monospace', 
                            color: '#5a6c7d',
                            backgroundColor: 'rgba(0,0,0,0.04)',
                            px: 1.5,
                            py: 0.5,
                            borderRadius: 2,
                            display: 'inline-block',
                            fontWeight: 500,
                          }}>
                            {admin.username}
                          </Typography>
                        </TableCell>
                        <TableCell>
                          <Typography variant="body2" sx={{ 
                            color: '#5a6c7d',
                            fontWeight: 500,
                          }}>
                            {admin.email}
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
                            {admin.universityShortCode}
                          </Typography>
                        </TableCell>
                        <TableCell>
                          <Chip 
                            label={admin.isActive ? 'Active' : 'Inactive'} 
                            size="small"
                            sx={{ 
                              backgroundColor: admin.isActive ? '#4caf50' : '#f44336',
                              color: 'white',
                              fontWeight: 700,
                              fontSize: '0.8rem',
                              boxShadow: admin.isActive 
                                ? '0 2px 8px rgba(76, 175, 80, 0.3)' 
                                : '0 2px 8px rgba(244, 67, 54, 0.3)',
                              '&:hover': {
                                transform: 'translateY(-1px)',
                                boxShadow: admin.isActive 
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
                            {formatDate(admin.createdAt)}
                          </Typography>
                        </TableCell>
                        <TableCell align="center">
                          {admin.isActive && (
                            <Button
                              size="small"
                              variant="outlined"
                              onClick={() => handleDeactivateAdmin(admin.id)}
                              sx={{ 
                                borderRadius: 3,
                                borderColor: 'rgba(244, 67, 54, 0.5)',
                                color: '#f44336',
                                fontWeight: 600,
                                textTransform: 'none',
                                px: 2,
                                py: 0.5,
                                fontSize: '0.8rem',
                                transition: 'all 0.3s ease',
                                '&:hover': {
                                  borderColor: '#f44336',
                                  backgroundColor: 'rgba(244, 67, 54, 0.1)',
                                  transform: 'translateY(-2px)',
                                  boxShadow: '0 4px 12px rgba(244, 67, 54, 0.2)',
                                }
                              }}
                            >
                              Deactivate
                            </Button>
                          )}
                        </TableCell>
                      </TableRow>
                    ))}
                    {paginatedAdmins.length === 0 && !loading && (
                      <TableRow>
                        <TableCell colSpan={7} align="center" sx={{ py: 6 }}>
                          <Box sx={{ 
                            display: 'flex', 
                            flexDirection: 'column', 
                            alignItems: 'center', 
                            gap: 2,
                            color: '#9e9e9e',
                          }}>
                            <AdminIcon sx={{ fontSize: 48, opacity: 0.5 }} />
                            <Typography variant="h6" sx={{ fontWeight: 500 }}>
                              No college admins found
                            </Typography>
                            <Typography variant="body2">
                              Try adjusting your search criteria or add a new college admin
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
                  count={filteredAdmins.length}
                  rowsPerPage={adminRowsPerPage}
                  page={adminPage}
                  onPageChange={handleAdminPageChange}
                  onRowsPerPageChange={handleAdminRowsPerPageChange}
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
        </TabPanel>
      </Paper>

      {/* University Dialog */}
      <Dialog 
        open={openUniversityDialog} 
        onClose={() => setOpenUniversityDialog(false)} 
        maxWidth="sm" 
        fullWidth
        PaperProps={{
          sx: {
            borderRadius: 3,
            boxShadow: '0 20px 40px rgba(0,0,0,0.1)'
          }
        }}
      >
        <DialogTitle sx={{ pb: 1, fontSize: '1.25rem', fontWeight: 600 }}>
          {editingUniversity ? 'Edit University' : 'Add New University'}
        </DialogTitle>
        <DialogContent sx={{ pt: 2 }}>
          <TextField
            autoFocus
            margin="dense"
            label="University Name"
            fullWidth
            variant="outlined"
            value={universityForm.name}
            onChange={(e) => setUniversityForm({ ...universityForm, name: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Short Code"
            fullWidth
            variant="outlined"
            value={universityForm.shortCode}
            onChange={(e) => setUniversityForm({ ...universityForm, shortCode: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Country"
            fullWidth
            variant="outlined"
            value={universityForm.country}
            onChange={(e) => setUniversityForm({ ...universityForm, country: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Address"
            fullWidth
            variant="outlined"
            multiline
            rows={2}
            value={universityForm.address}
            onChange={(e) => setUniversityForm({ ...universityForm, address: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Website"
            fullWidth
            variant="outlined"
            value={universityForm.website}
            onChange={(e) => setUniversityForm({ ...universityForm, website: e.target.value })}
          />
        </DialogContent>
        <DialogActions sx={{ p: 3, gap: 1 }}>
          <Button 
            onClick={() => setOpenUniversityDialog(false)}
            variant="outlined"
            sx={{ minWidth: 100 }}
          >
            Cancel
          </Button>
          <Button 
            onClick={handleCreateUniversity} 
            variant="contained" 
            disabled={loading}
            sx={{ minWidth: 120 }}
          >
            {loading ? <CircularProgress size={20} /> : (editingUniversity ? 'Update' : 'Create')}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Admin Dialog */}
      <Dialog 
        open={openAdminDialog} 
        onClose={() => setOpenAdminDialog(false)} 
        maxWidth="sm" 
        fullWidth
        PaperProps={{
          sx: {
            borderRadius: 3,
            boxShadow: '0 20px 40px rgba(0,0,0,0.1)'
          }
        }}
      >
        <DialogTitle sx={{ pb: 1, fontSize: '1.25rem', fontWeight: 600 }}>
          Add New College Admin
        </DialogTitle>
        <DialogContent sx={{ pt: 2 }}>
          <TextField
            autoFocus
            margin="dense"
            label="Full Name"
            fullWidth
            variant="outlined"
            value={adminForm.fullName}
            onChange={(e) => setAdminForm({ ...adminForm, fullName: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Username"
            fullWidth
            variant="outlined"
            value={adminForm.username}
            onChange={(e) => setAdminForm({ ...adminForm, username: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Email"
            type="email"
            fullWidth
            variant="outlined"
            value={adminForm.email}
            onChange={(e) => setAdminForm({ ...adminForm, email: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Password"
            type="password"
            fullWidth
            variant="outlined"
            value={adminForm.password}
            onChange={(e) => setAdminForm({ ...adminForm, password: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Wallet Address"
            fullWidth
            variant="outlined"
            value={adminForm.walletAddress}
            onChange={(e) => setAdminForm({ ...adminForm, walletAddress: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Private Key"
            type="password"
            fullWidth
            variant="outlined"
            value={adminForm.privateKey}
            onChange={(e) => setAdminForm({ ...adminForm, privateKey: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="University Short Code"
            fullWidth
            variant="outlined"
            value={adminForm.universityShortCode}
            onChange={(e) => setAdminForm({ ...adminForm, universityShortCode: e.target.value })}
          />
        </DialogContent>
        <DialogActions sx={{ p: 3, gap: 1 }}>
          <Button 
            onClick={() => setOpenAdminDialog(false)}
            variant="outlined"
            sx={{ minWidth: 100 }}
          >
            Cancel
          </Button>
          <Button 
            onClick={handleCreateAdmin} 
            variant="contained" 
            disabled={loading}
            sx={{ minWidth: 120 }}
          >
            {loading ? <CircularProgress size={20} /> : 'Create'}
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

export default MasterAdminPanel;