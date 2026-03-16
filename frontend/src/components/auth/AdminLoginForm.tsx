import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  TextField,
  Button,
  Alert,
  CircularProgress,
  IconButton,
  InputAdornment,
} from '@mui/material';
import { Visibility, VisibilityOff } from '@mui/icons-material';
import { adminApi, AdminLoginRequest } from '../../services/adminApi';
import { useAuth } from '../../contexts/AuthContext';

interface AdminLoginFormProps {
  adminType?: 'master' | 'college_admin' | 'college_issuer';
}

const AdminLoginForm: React.FC<AdminLoginFormProps> = ({ adminType }) => {
  const { login } = useAuth();
  const navigate = useNavigate();
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [showPassword, setShowPassword] = useState(false);
  const [credentials, setCredentials] = useState<AdminLoginRequest>({
    walletAddress: '',
    password: '',
  });

  const handleInputChange = (field: keyof AdminLoginRequest) => (
    event: React.ChangeEvent<HTMLInputElement>
  ) => {
    setCredentials(prev => ({
      ...prev,
      [field]: event.target.value,
    }));
    setError(null);
    setSuccess(null);
  };

  const handleSubmit = async (event: React.FormEvent) => {
    event.preventDefault();
    
    if (!credentials.walletAddress || !credentials.password) {
      setError('Please fill in all fields');
      return;
    }

    // Check if admin type is selected (from props)
    if (!adminType) {
      setError('Please select an admin role');
      return;
    }

    setLoading(true);
    setError(null);
    setSuccess(null);

    try {
      let response;
      let userRole;

      switch (adminType) {
        case 'master':
          response = await adminApi.masterAdminLogin(credentials);
          userRole = 'MASTER_ADMIN';
          break;
        case 'college_admin':
          response = await adminApi.collegeAdminLogin(credentials);
          userRole = 'COLLEGE_ADMIN';
          break;
        case 'college_issuer':
          response = await adminApi.collegeIssuerLogin(credentials);
          userRole = 'COLLEGE_ISSUER';
          break;
        default:
          throw new Error('Invalid admin type');
      }

      // Store token and user info
      localStorage.setItem('token', response.token);
      localStorage.setItem('user', JSON.stringify(response.user));
      
      // Update auth context
      login(response.token, {
        ...response.user,
        role: userRole as any,
      });

      // Show success message briefly before redirecting
      setSuccess(`Login successful! Redirecting to dashboard...`);
      
      // Navigate to admin dashboard after a brief delay
      setTimeout(() => {
        navigate('/admin/dashboard');
      }, 1500);

    } catch (err: any) {
      console.error('Admin login failed:', err);
      setError(
        err.response?.data?.error || 
        err.message || 
        'Login failed. Please check your credentials.'
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box sx={{ mt: 2 }}> {/* Add top margin to ensure spacing */}
      {error && (
        <Alert severity="error" sx={{ mt: 2, mb: 2 }}>
          {error}
        </Alert>
      )}

      {success && (
        <Alert severity="success" sx={{ mt: 2, mb: 2 }}>
          {success}
        </Alert>
      )}

      <form onSubmit={handleSubmit}>
        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
          <TextField
            fullWidth
            label="Wallet Address"
            value={credentials.walletAddress}
            onChange={handleInputChange('walletAddress')}
            InputProps={{
              style: {
                color: 'black',
                backgroundColor: 'rgba(255, 255, 255, 0.9)',
              }
            }}
            inputProps={{
              placeholder: 'Enter your wallet address',
              style: {
                color: 'black',
              }
            }}
            sx={{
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
                '& input::placeholder': {
                  color: 'rgba(102, 126, 234, 0.6) !important',
                  opacity: '1 !important',
                }
              },
              '& .MuiFormHelperText-root': {
                color: 'rgba(255, 255, 255, 0.6)',
              }
            }}
          />

          <TextField
            fullWidth
            type={showPassword ? 'text' : 'password'}
            label="Password"
            value={credentials.password}
            onChange={handleInputChange('password')}
            InputProps={{
              style: {
                color: 'black',
                backgroundColor: 'rgba(255, 255, 255, 0.9)',
              },
              endAdornment: (
                <InputAdornment position="end">
                  <IconButton
                    onClick={() => setShowPassword(!showPassword)}
                    edge="end"
                    sx={{ color: 'rgba(102, 126, 234, 0.7)' }}
                  >
                    {showPassword ? <Visibility /> : <VisibilityOff />}
                  </IconButton>
                </InputAdornment>
              ),
            }}
            inputProps={{
              placeholder: 'Enter your password',
              style: {
                color: 'black',
              }
            }}
            sx={{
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
                '& input::placeholder': {
                  color: 'rgba(102, 126, 234, 0.6) !important',
                  opacity: '1 !important',
                }
              },
              '& .MuiFormHelperText-root': {
                color: 'rgba(255, 255, 255, 0.6)',
              }
            }}
          />

          <Button
            type="submit"
            variant="contained"
            fullWidth
            disabled={loading}
            sx={{ 
              mt: 2,
              background: 'linear-gradient(45deg, #667eea, #764ba2)',
              '&:hover': {
                background: 'linear-gradient(45deg, #5a6fd8, #6a4190)',
              },
              '&:disabled': {
                background: 'rgba(255, 255, 255, 0.3)',
                color: 'rgba(255, 255, 255, 0.5)',
              }
            }}
          >
            {loading ? (
              <CircularProgress size={24} sx={{ color: 'white' }} />
            ) : (
              'Login'
            )}
          </Button>
        </Box>
      </form>
    </Box>
  );
};

export default AdminLoginForm;