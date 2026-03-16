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
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { authApi, OperationalUserLoginRequest } from '../../services/authApi';
import { UserRole } from '../../types';
import MfaVerificationForm from './MfaVerificationForm';

const OperationalUserLoginForm: React.FC = () => {
  const [formData, setFormData] = useState<OperationalUserLoginRequest>({
    email: '',
    password: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [showMfa, setShowMfa] = useState(false);
  const [pendingUser, setPendingUser] = useState<any>(null);

  const { login } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value,
    }));
    // Clear error when user starts typing
    if (error) setError(null);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    try {
      const response = await authApi.loginOperationalUser(formData);
      
      // Check if MFA is required based on backend response
      if (response.requiresMfa) {
        setPendingUser(response.user);
        setShowMfa(true);
      } else if (response.user && response.token) {
        login(response.token, response.user);
        navigateBasedOnRole(response.user.role);
      } else {
        setError(response.message || 'Login failed. Please check your credentials.');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Login failed. Please check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  const handleMfaSuccess = (user: any, token: string) => {
    login(token, user);
    navigateBasedOnRole(user.role);
  };

  const navigateBasedOnRole = (role: UserRole) => {
    switch (role) {
      case UserRole.ADMIN:
        navigate('/admin/dashboard');
        break;
      case UserRole.ISSUER:
        navigate('/issuer');
        break;
      case UserRole.VERIFIER:
        navigate('/verifier/dashboard');
        break;
      default:
        navigate('/');
    }
  };

  if (showMfa && pendingUser) {
    return (
      <MfaVerificationForm
        user={pendingUser}
        onSuccess={handleMfaSuccess}
        onCancel={() => {
          setShowMfa(false);
          setPendingUser(null);
        }}
      />
    );
  }

  return (
    <Card sx={{ maxWidth: 400, mx: 'auto', mt: 4 }}>
      <CardContent>
        <Typography variant="h5" component="h1" gutterBottom align="center">
          Staff Login
        </Typography>
        
        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        <Box component="form" onSubmit={handleSubmit} sx={{ mt: 2 }}>
          <TextField
            fullWidth
            label="Email"
            name="email"
            type="email"
            value={formData.email}
            onChange={handleChange}
            required
            margin="normal"
            disabled={loading}
          />
          
          <TextField
            fullWidth
            label="Password"
            name="password"
            type="password"
            value={formData.password}
            onChange={handleChange}
            required
            margin="normal"
            disabled={loading}
          />

          <Button
            type="submit"
            fullWidth
            variant="contained"
            sx={{ mt: 3, mb: 2 }}
            disabled={loading}
          >
            {loading ? <CircularProgress size={24} /> : 'Login'}
          </Button>
        </Box>
      </CardContent>
    </Card>
  );
};

export default OperationalUserLoginForm;