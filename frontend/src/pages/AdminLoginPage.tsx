import React, { useState, useMemo } from 'react';
import {
  Container,
  Box,
  Typography,
  Button,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  SelectChangeEvent,
} from '@mui/material';
import { 
  ArrowBack as ArrowBackIcon,
  SupervisorAccount as SupervisorAccountIcon,
  School as SchoolIcon,
  Assignment as AssignmentIcon,
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import AdminLoginForm from '../components/auth/AdminLoginForm';

type AdminType = 'master' | 'college_admin' | 'college_issuer';

const getAdminTypeInfo = (type: AdminType | '') => {
  switch (type) {
    case '':
      return {
        title: 'Admin Portal',
        description: 'Please select your admin role to continue',
        icon: <SupervisorAccountIcon sx={{ fontSize: 48, color: 'white', mb: 2 }} />
      };
    case 'master':
      return {
        title: 'Master Admin',
        description: 'System-wide administration and management',
        icon: <SupervisorAccountIcon sx={{ fontSize: 48, color: 'white', mb: 2 }} />
      };
    case 'college_admin':
      return {
        title: 'College Admin',
        description: 'University-specific administration',
        icon: <SchoolIcon sx={{ fontSize: 48, color: 'white', mb: 2 }} />
      };
    case 'college_issuer':
      return {
        title: 'College Issuer',
        description: 'Credential issuance and management',
        icon: <AssignmentIcon sx={{ fontSize: 48, color: 'white', mb: 2 }} />
      };
  }
};

const AdminLoginPage: React.FC = () => {
  const navigate = useNavigate();
  const [adminType, setAdminType] = useState<AdminType | ''>(''); // Use empty string as default

  const handleAdminTypeChange = (event: SelectChangeEvent) => {
    const value = event.target.value;
    setAdminType(value as AdminType | '');
  };

  const currentAdminInfo = useMemo(() => getAdminTypeInfo(adminType), [adminType]);

  return (
    <Box 
      sx={{ 
        minHeight: '100vh',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        display: 'flex',
        flexDirection: 'column',
        p: 3,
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
      {/* Back Button - Top Left */}
      <Box sx={{ position: 'absolute', top: 20, left: 20, zIndex: 2 }}>
        <Button
          startIcon={<ArrowBackIcon />}
          onClick={() => navigate('/')}
          sx={{
            color: 'white',
            border: '2px solid rgba(255, 255, 255, 0.3)',
            borderRadius: 2,
            px: 3,
            py: 1,
            backgroundColor: 'rgba(255, 255, 255, 0.1)',
            backdropFilter: 'blur(10px)',
            '&:hover': {
              backgroundColor: 'rgba(255, 255, 255, 0.2)',
              borderColor: 'rgba(255, 255, 255, 0.5)',
              transform: 'translateY(-2px)',
            },
            transition: 'all 0.3s ease',
          }}
        >
          Back to Home
        </Button>
      </Box>

      {/* Main Content - Centered */}
      <Box sx={{ 
        display: 'flex', 
        alignItems: 'center', 
        justifyContent: 'center', 
        flex: 1,
        pt: 8 // Add padding top to account for back button
      }}>
        <Container maxWidth="sm" sx={{ position: 'relative', zIndex: 1 }}>
          <Box 
            sx={{ 
              animation: 'fadeInUp 0.8s ease-out',
              '@keyframes fadeInUp': {
                '0%': { opacity: 0, transform: 'translateY(30px)' },
                '100%': { opacity: 1, transform: 'translateY(0)' }
              }
            }}
          >
            <Box 
              sx={{ 
                background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
                backdropFilter: 'blur(20px)',
                border: '1px solid rgba(255,255,255,0.2)',
                borderRadius: 4,
                overflow: 'hidden',
                boxShadow: '0 25px 50px rgba(0,0,0,0.3)',
                p: 4,
              }}
            >
              {/* Title and Icon inside the box */}
              <Box sx={{ textAlign: 'center', mb: 4 }}>
                {currentAdminInfo.icon}
                <Typography 
                  variant="h4" 
                  component="h1" 
                  gutterBottom 
                  sx={{ 
                    color: 'white',
                    fontWeight: 700,
                    textShadow: '0 4px 8px rgba(0,0,0,0.3)',
                    mb: 2
                  }}
                >
                  {currentAdminInfo.title}
                </Typography>
                
                <Typography 
                  variant="body1" 
                  sx={{ 
                    color: 'rgba(255,255,255,0.9)',
                    fontWeight: 300,
                    textShadow: '0 2px 4px rgba(0,0,0,0.2)',
                    mb: 4
                  }}
                >
                  {currentAdminInfo.description}
                </Typography>
              </Box>
            {/* Admin Type Selector */}
            <FormControl 
              fullWidth 
              sx={{ 
                mb: 4, // Increased margin bottom for better spacing
                '& .MuiInputLabel-root': {
                  color: 'rgba(255, 255, 255, 0.7)',
                  '&.Mui-focused': {
                    color: 'white',
                  },
                  '&.MuiInputLabel-shrink': {
                    transform: 'translate(14px, -9px) scale(0.75)',
                    backgroundColor: 'rgba(102, 126, 234, 0.8)',
                    padding: '0 8px',
                    borderRadius: '4px',
                  }
                },
                '& .MuiOutlinedInput-root': {
                  color: 'black',
                  backgroundColor: 'rgba(255, 255, 255, 0.9)',
                  borderRadius: 2,
                  '& fieldset': {
                    borderColor: 'rgba(255, 255, 255, 0.3)',
                  },
                  '&:hover fieldset': {
                    borderColor: 'rgba(255, 255, 255, 0.5)',
                  },
                  '&.Mui-focused fieldset': {
                    borderColor: 'white',
                  },
                  '& .MuiSvgIcon-root': {
                    color: 'black',
                  }
                },
                '& .MuiSelect-select': {
                  color: 'black',
                },
                '& .MuiMenuItem-root': {
                  color: 'black',
                }
              }}
            >
              <InputLabel>Admin Type</InputLabel>
              <Select
                value={adminType}
                label="Admin Type"
                onChange={handleAdminTypeChange}
                displayEmpty
                renderValue={(selected) => {
                  if (!selected) {
                    return (
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'rgba(102, 126, 234, 0.6)' }}>
                        <SupervisorAccountIcon />
                        Select Role
                      </Box>
                    );
                  }
                  
                  switch (selected) {
                    case 'master':
                      return (
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'black' }}>
                          <SupervisorAccountIcon />
                          Master Admin
                        </Box>
                      );
                    case 'college_admin':
                      return (
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'black' }}>
                          <SchoolIcon />
                          College Admin
                        </Box>
                      );
                    case 'college_issuer':
                      return (
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'black' }}>
                          <AssignmentIcon />
                          College Issuer
                        </Box>
                      );
                    default:
                      return (
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'rgba(102, 126, 234, 0.6)' }}>
                          <SupervisorAccountIcon />
                          Select Role
                        </Box>
                      );
                  }
                }}
                MenuProps={{
                  PaperProps: {
                    sx: {
                      bgcolor: 'white',
                      '& .MuiMenuItem-root': {
                        color: 'rgba(102, 126, 234, 0.8)',
                        fontWeight: 600,
                        '&:hover': {
                          backgroundColor: 'rgba(102, 126, 234, 0.1)',
                        },
                        '&.Mui-selected': {
                          backgroundColor: 'rgba(102, 126, 234, 0.2)',
                          '&:hover': {
                            backgroundColor: 'rgba(102, 126, 234, 0.3)',
                          }
                        }
                      }
                    }
                  }
                }}
              >
                <MenuItem value="" disabled>
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'rgba(102, 126, 234, 0.5)', fontWeight: 400 }}>
                    <SupervisorAccountIcon />
                    Select Admin Role
                  </Box>
                </MenuItem>
                <MenuItem value="master">
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'rgba(102, 126, 234, 0.8)', fontWeight: 600 }}>
                    <SupervisorAccountIcon />
                    Master Admin
                  </Box>
                </MenuItem>
                <MenuItem value="college_admin">
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'rgba(102, 126, 234, 0.8)', fontWeight: 600 }}>
                    <SchoolIcon />
                    College Admin
                  </Box>
                </MenuItem>
                <MenuItem value="college_issuer">
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'rgba(102, 126, 234, 0.8)', fontWeight: 600 }}>
                    <AssignmentIcon />
                    College Issuer
                  </Box>
                </MenuItem>
              </Select>
            </FormControl>

            {/* Login Form - Always show */}
            <Box sx={{ mt: 3 }}>
              <AdminLoginForm adminType={adminType || undefined} />
            </Box>
            </Box>
          </Box>
        </Container>
      </Box>
    </Box>
  );
};

export default AdminLoginPage;