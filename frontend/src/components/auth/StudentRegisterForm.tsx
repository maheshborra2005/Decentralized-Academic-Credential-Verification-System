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
  Link,
  Divider,
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { authApi, StudentRegisterRequest } from '../../services/authApi';

interface StudentRegisterFormProps {
  onSwitchToLogin?: () => void;
}

const StudentRegisterForm: React.FC<StudentRegisterFormProps> = ({ onSwitchToLogin }) => {
  const [formData, setFormData] = useState<StudentRegisterRequest>({
    walletAddress: '',
    privateKey: '',
    displayName: '',
    primaryEmail: '',
    password: '',
    phoneNo: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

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

  const validateForm = (): boolean => {
    if (!formData.walletAddress.trim()) {
      setError('Wallet address is required');
      return false;
    }
    if (!/^0x[a-fA-F0-9]{40}$/.test(formData.walletAddress)) {
      setError('Please enter a valid Ethereum wallet address (0x followed by 40 hex characters)');
      return false;
    }
    if (!formData.privateKey.trim()) {
      setError('Private key is required');
      return false;
    }
    if (!/^0x[a-fA-F0-9]{64}$/.test(formData.privateKey)) {
      setError('Please enter a valid private key (0x followed by 64 hex characters)');
      return false;
    }
    if (!formData.displayName.trim()) {
      setError('Display name is required');
      return false;
    }
    if (!formData.primaryEmail.trim()) {
      setError('Primary email is required');
      return false;
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.primaryEmail)) {
      setError('Please enter a valid email address');
      return false;
    }
    if (!formData.password.trim()) {
      setError('Password is required');
      return false;
    }
    if (formData.password.length < 8) {
      setError('Password must be at least 8 characters long');
      return false;
    }
    return true;
  };

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const response = await authApi.registerStudentSimple(formData);
      
      if (response.token && response.user) {
        login(response.token, response.user);
        navigate('/student/dashboard');
      } else {
        setError(response.message || 'Registration failed. Please try again.');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || err.message || 'Registration failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card sx={{ maxWidth: 500, mx: 'auto', mt: 4 }}>
      <CardContent>
        <Typography variant="h5" component="h1" gutterBottom align="center">
          Student Registration
        </Typography>
        
        <Typography variant="body2" color="text.secondary" align="center" sx={{ mb: 3 }}>
          Register with your Ganache wallet details and create a password for login
        </Typography>
        
        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        <Box component="form" onSubmit={handleRegister}>
          <TextField
            fullWidth
            label="Wallet Address"
            name="walletAddress"
            value={formData.walletAddress}
            onChange={handleChange}
            required
            margin="normal"
            disabled={loading}
            placeholder="0x..."
            helperText="Your Ethereum wallet address from Ganache"
          />

          <TextField
            fullWidth
            label="Private Key"
            name="privateKey"
            type="password"
            value={formData.privateKey}
            onChange={handleChange}
            required
            margin="normal"
            disabled={loading}
            placeholder="0x..."
            helperText="Your private key from Ganache (kept secure and encrypted)"
          />

          <Divider sx={{ my: 2 }} />

          <TextField
            fullWidth
            label="Display Name"
            name="displayName"
            value={formData.displayName}
            onChange={handleChange}
            required
            margin="normal"
            disabled={loading}
            helperText="Your full name as it should appear"
          />

          <TextField
            fullWidth
            label="Primary Email"
            name="primaryEmail"
            type="email"
            value={formData.primaryEmail}
            onChange={handleChange}
            required
            margin="normal"
            disabled={loading}
            helperText="Your main contact email"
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
            helperText="Create a password for logging in (minimum 8 characters)"
          />

          <TextField
            fullWidth
            label="Phone Number (Optional)"
            name="phoneNo"
            value={formData.phoneNo}
            onChange={handleChange}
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
            {loading ? <CircularProgress size={24} /> : 'Register'}
          </Button>
        </Box>

        {onSwitchToLogin && (
          <Box textAlign="center" mt={2}>
            <Typography variant="body2">
              Already have an account?{' '}
              <Link
                component="button"
                type="button"
                onClick={onSwitchToLogin}
                sx={{ textDecoration: 'none' }}
              >
                Login here
              </Link>
            </Typography>
          </Box>
        )}
      </CardContent>
    </Card>
  );
};

export default StudentRegisterForm;