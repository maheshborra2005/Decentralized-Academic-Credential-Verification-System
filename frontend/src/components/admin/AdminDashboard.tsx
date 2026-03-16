import React, { useState, useEffect } from 'react';
import {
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
  AdminPanelSettings as AdminIcon,
  People as PeopleIcon,
  School as SchoolIcon,
  Assignment as IssuerIcon,
  Security as SecurityIcon,
  Search as SearchIcon
} from '@mui/icons-material';
import { useAuth } from '../../contexts/AuthContext';
import { authApi } from '../../services/authApi';
import { UserRole } from '../../types';

interface StaffUser {
  userId: number;
  email: string;
  role: UserRole;
  isActive: boolean;
  universityId?: number;
  fullName?: string;
  createdAt?: string | Date | number;
}

interface CreateStaffRequest {
  email: string;
  password: string;
  role: UserRole;
  universityId: number;
  fullName?: string;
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
      id={`admin-tabpanel-${index}`}
      aria-labelledby={`admin-tab-${index}`}
      {...other}
    >
      {value === index && <Box sx={{ p: 3 }}>{children}</Box>}
    </div>
  );
}

const AdminDashboard: React.FC = () => {
  const { user } = useAuth();
  const [tabValue, setTabValue] = useState(0);
  const [staffUsers, setStaffUsers] = useState<StaffUser[]>([]);
  const [loading, setLoading] = useState(false);
  const [openDialog, setOpenDialog] = useState(false);
  const [editingUser, setEditingUser] = useState<StaffUser | null>(null);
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
  const [roleFilter, setRoleFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('');

  // Form state
  const [staffForm, setStaffForm] = useState<CreateStaffRequest>({
    email: '',
    password: '',
    role: UserRole.ISSUER,
    universityId: 1,
    fullName: ''
  });

  useEffect(() => {
    loadStaffUsers();
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const loadStaffUsers = async () => {
    setLoading(true);
    try {
      // Mock data - replace with actual API call
      const mockUsers: StaffUser[] = [
        { 
          userId: 1, 
          email: 'admin@techuniversity.edu', 
          role: UserRole.ADMIN, 
          isActive: true, 
          universityId: 1,
          fullName: 'John Admin',
          createdAt: new Date('2024-01-15')
        },
        { 
          userId: 2, 
          email: 'issuer@techuniversity.edu', 
          role: UserRole.ISSUER, 
          isActive: true, 
          universityId: 1,
          fullName: 'Jane Issuer',
          createdAt: new Date('2024-02-10')
        },
        { 
          userId: 3, 
          email: 'verifier@techuniversity.edu', 
          role: UserRole.VERIFIER, 
          isActive: false, 
          universityId: 1,
          fullName: 'Bob Verifier',
          createdAt: new Date('2024-03-05')
        },
      ];
      
      // Sort by most recent first
      const sortedUsers = mockUsers.sort((a, b) => {
        const dateA = new Date(a.createdAt || 0);
        const dateB = new Date(b.createdAt || 0);
        return dateB.getTime() - dateA.getTime();
      });
      
      setStaffUsers(sortedUsers);
    } catch (error) {
      console.error('Error loading staff users:', error);
      showSnackbar('Error loading staff users', 'error');
    } finally {
      setLoading(false);
    }
  };

  const showSnackbar = (message: string, severity: 'success' | 'error') => {
    setSnackbar({ open: true, message, severity });
  };

  const handleTabChange = (event: React.SyntheticEvent, newValue: number) => {
    setTabValue(newValue);
    setPage(0);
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
    setRoleFilter('');
    setStatusFilter('');
    setPage(0);
  };

  // Filtered data
  const filteredUsers = staffUsers.filter(user => {
    const matchesSearch = !search || 
      user.email.toLowerCase().includes(search.toLowerCase()) ||
      user.fullName?.toLowerCase().includes(search.toLowerCase());
    
    const matchesRole = !roleFilter || user.role === roleFilter;
    const matchesStatus = !statusFilter || 
      (statusFilter === 'active' && user.isActive) ||
      (statusFilter === 'inactive' && !user.isActive);
    
    return matchesSearch && matchesRole && matchesStatus;
  });

  const paginatedUsers = filteredUsers.slice(page * rowsPerPage, page * rowsPerPage + rowsPerPage);

  const formatDate = (dateString: string | Date | number | undefined) => {
    if (!dateString) return 'N/A';
    
    try {
      const date = new Date(dateString);
      if (isNaN(date.getTime())) return 'Invalid Date';
      
      return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
      });
    } catch (error) {
      return 'Invalid Date';
    }
  };

  const handleCreateUser = async () => {
    try {
      setLoading(true);
      if (editingUser) {
        // Update user logic here
        showSnackbar('User updated successfully', 'success');
      } else {
        const response = await authApi.registerOperationalUser({
          email: staffForm.email,
          password: staffForm.password,
          role: staffForm.role,
          universityId: staffForm.universityId,
        });
        
        if (response.token) {
          showSnackbar('User created successfully', 'success');
          loadStaffUsers();
        }
      }
      setOpenDialog(false);
      setEditingUser(null);
      setStaffForm({
        email: '',
        password: '',
        role: UserRole.ISSUER,
        universityId: 1,
        fullName: ''
      });
    } catch (error: any) {
      console.error('Error saving user:', error);
      showSnackbar(error.response?.data?.message || 'Error saving user', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleEditUser = (user: StaffUser) => {
    setEditingUser(user);
    setStaffForm({
      email: user.email,
      password: '',
      role: user.role,
      universityId: user.universityId || 1,
      fullName: user.fullName || ''
    });
    setOpenDialog(true);
  };

  const handleDeleteUser = async (userId: number) => {
    if (window.confirm('Are you sure you want to delete this user?')) {
      try {
        setLoading(true);
        // Delete user logic here
        showSnackbar('User deleted successfully', 'success');
        loadStaffUsers();
      } catch (error) {
        console.error('Error deleting user:', error);
        showSnackbar('Error deleting user', 'error');
      } finally {
        setLoading(false);
      }
    }
  };

  const getRoleColor = (role: UserRole) => {
    switch (role) {
      case UserRole.ADMIN:
        return '#667eea';
      case UserRole.ISSUER:
        return '#4facfe';
      case UserRole.VERIFIER:
        return '#43a047';
      default:
        return '#9e9e9e';
    }
  };

  return (
    <Box sx={{ width: '100%', px: 3, py: 2 }}>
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
          Admin Dashboard
        </Typography>
        <Typography 
          variant="subtitle1" 
          sx={{
            color: 'rgba(255,255,255,0.9)',
            fontWeight: 300,
            textShadow: '0 1px 2px rgba(0,0,0,0.2)',
          }}
        >
          Welcome, {user?.fullName || user?.email}! Manage staff users and system settings.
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
                    {staffUsers.length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Staff Users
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
                    {staffUsers.filter(user => user.isActive).length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Active Users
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
                    1
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Universities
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
                    {staffUsers.filter(user => user.role === UserRole.ISSUER).length}
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.9 }}>
                    Issuers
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
          <Tab label="Staff Management" />
        </Tabs>

        <TabPanel value={tabValue} index={0}>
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
                      Search Staff
                    </Typography>
                    <TextField
                      fullWidth
                      placeholder="Type name or email..."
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
                      Filter by Role
                    </Typography>
                    <FormControl fullWidth>
                      <Select
                        value={roleFilter}
                        onChange={(e) => {
                          setRoleFilter(e.target.value);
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
                          All Roles
                        </MenuItem>
                        <MenuItem value={UserRole.ADMIN} sx={{ fontWeight: 500 }}>
                          Admin
                        </MenuItem>
                        <MenuItem value={UserRole.ISSUER} sx={{ fontWeight: 500 }}>
                          Issuer
                        </MenuItem>
                        <MenuItem value={UserRole.VERIFIER} sx={{ fontWeight: 500 }}>
                          Verifier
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
                    Add Staff User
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
                      <TableCell>Full Name</TableCell>
                      <TableCell>Email</TableCell>
                      <TableCell>Role</TableCell>
                      <TableCell>Status</TableCell>
                      <TableCell>Created Date</TableCell>
                      <TableCell align="center">Actions</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody sx={{ backgroundColor: 'white' }}>
                    {paginatedUsers.map((user, index) => (
                      <TableRow 
                        key={user.userId}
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
                          {user.fullName || 'N/A'}
                        </TableCell>
                        <TableCell>
                          <Typography variant="body2" sx={{ 
                            color: '#5a6c7d',
                            fontWeight: 500,
                          }}>
                            {user.email}
                          </Typography>
                        </TableCell>
                        <TableCell>
                          <Chip 
                            label={user.role} 
                            size="small" 
                            sx={{ 
                              backgroundColor: getRoleColor(user.role),
                              color: 'white',
                              fontWeight: 700,
                              fontSize: '0.8rem',
                              letterSpacing: '0.5px',
                              boxShadow: `0 2px 8px ${getRoleColor(user.role)}40`,
                              '&:hover': {
                                transform: 'translateY(-1px)',
                                boxShadow: `0 4px 12px ${getRoleColor(user.role)}60`,
                              }
                            }}
                          />
                        </TableCell>
                        <TableCell>
                          <Chip 
                            label={user.isActive ? 'Active' : 'Inactive'} 
                            size="small"
                            sx={{ 
                              backgroundColor: user.isActive ? '#4caf50' : '#f44336',
                              color: 'white',
                              fontWeight: 700,
                              fontSize: '0.8rem',
                              boxShadow: user.isActive 
                                ? '0 2px 8px rgba(76, 175, 80, 0.3)' 
                                : '0 2px 8px rgba(244, 67, 54, 0.3)',
                              '&:hover': {
                                transform: 'translateY(-1px)',
                                boxShadow: user.isActive 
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
                            {formatDate(user.createdAt)}
                          </Typography>
                        </TableCell>
                        <TableCell align="center">
                          <Box sx={{ display: 'flex', gap: 1, justifyContent: 'center' }}>
                            <IconButton 
                              onClick={() => handleEditUser(user)} 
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
                              onClick={() => handleDeleteUser(user.userId)} 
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
                    {paginatedUsers.length === 0 && !loading && (
                      <TableRow sx={{ backgroundColor: 'white' }}>
                        <TableCell colSpan={6} align="center" sx={{ py: 6, backgroundColor: 'white' }}>
                          <Box sx={{ 
                            display: 'flex', 
                            flexDirection: 'column', 
                            alignItems: 'center', 
                            gap: 2,
                            color: '#9e9e9e',
                          }}>
                            <PeopleIcon sx={{ fontSize: 48, opacity: 0.5 }} />
                            <Typography variant="h6" sx={{ fontWeight: 500 }}>
                              No staff users found
                            </Typography>
                            <Typography variant="body2">
                              Try adjusting your search criteria or add a new staff user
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
                  count={filteredUsers.length}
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
        </TabPanel>
      </Paper>

      {/* Create/Edit Staff Dialog */}
      <Dialog 
        open={openDialog} 
        onClose={() => setOpenDialog(false)} 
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
          {editingUser ? 'Edit Staff User' : 'Add New Staff User'}
        </DialogTitle>
        <DialogContent sx={{ pt: 2 }}>
          <TextField
            autoFocus
            margin="dense"
            label="Full Name"
            fullWidth
            variant="outlined"
            value={staffForm.fullName}
            onChange={(e) => setStaffForm({ ...staffForm, fullName: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Email"
            type="email"
            fullWidth
            variant="outlined"
            value={staffForm.email}
            onChange={(e) => setStaffForm({ ...staffForm, email: e.target.value })}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            label="Password"
            type="password"
            fullWidth
            variant="outlined"
            value={staffForm.password}
            onChange={(e) => setStaffForm({ ...staffForm, password: e.target.value })}
            sx={{ mb: 2 }}
            helperText={editingUser ? "Leave blank to keep current password" : "Password must be at least 8 characters"}
          />
          <FormControl fullWidth margin="dense" sx={{ mb: 2 }}>
            <Select
              value={staffForm.role}
              onChange={(e) => setStaffForm({ ...staffForm, role: e.target.value as UserRole })}
              displayEmpty
            >
              <MenuItem value={UserRole.ADMIN}>Admin</MenuItem>
              <MenuItem value={UserRole.ISSUER}>Issuer</MenuItem>
              <MenuItem value={UserRole.VERIFIER}>Verifier</MenuItem>
            </Select>
          </FormControl>
          <TextField
            margin="dense"
            label="University ID"
            type="number"
            fullWidth
            variant="outlined"
            value={staffForm.universityId}
            onChange={(e) => setStaffForm({ ...staffForm, universityId: parseInt(e.target.value) || 1 })}
          />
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
            onClick={handleCreateUser} 
            variant="contained" 
            disabled={loading}
            sx={{ minWidth: 120 }}
          >
            {loading ? <CircularProgress size={20} /> : (editingUser ? 'Update' : 'Create')}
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
    </Box>
  );
};

export default AdminDashboard;