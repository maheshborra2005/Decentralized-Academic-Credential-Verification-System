import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Button,
  Typography,
  Alert,
  TextField,
  Divider,
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { UserRole } from '../types';

const SimpleWalletDemo: React.FC = () => {
  const [selectedWallet, setSelectedWallet] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [step, setStep] = useState<'select' | 'register' | 'login'>('select');
  const [formData, setFormData] = useState({
    displayName: '',
    primaryEmail: '',
    phoneNo: '',
  });

  const { login } = useAuth();
  const navigate = useNavigate();

  // Demo wallet addresses (these are from our Ganache setup)
  const demoWallets = [
    '0x70997970C51812dc3A010C7d01b50e0d17dc79C8', // John Doe
    '0x3C44CdDdB6a900fa2b585dd299e03d12FA4293BC', // Jane Smith  
    '0x90F79bf6EB2c4f870365E785982E1f101E93b906', // Alice Johnson
    '0x15d34AAf54267DB7D7c367839AAf71A00a2C6A65', // Bob Wilson
    '0xa3351dc65e606af133f22ea430fa692b0de0bd26', // Your MetaMask address
    '0xADa6A9efBdf73a9aa3827143fE62bBd731bA9F59', // Ganache Account 5
    '0x978725a093Cae56E02c3e73b3A0930D50C1435a2', // Ganache Account 6
    '0xA3Ca895040d5499D9526E6bFEEc4e6c36Ae5FEa7', // Ganache Account 7
  ];

  const handleWalletSelect = (wallet: string) => {
    setSelectedWallet(wallet);
    setError('');
  };

  const handleRegister = async () => {
    if (!selectedWallet) {
      setError('Please select a wallet address first');
      return;
    }

    if (!formData.displayName || !formData.primaryEmail) {
      setError('Please fill in display name and email');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const response = await fetch('http://localhost:8081/auth/wallet/register', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          walletAddress: selectedWallet,
          displayName: formData.displayName,
          primaryEmail: formData.primaryEmail,
          phoneNo: formData.phoneNo,
        }),
      });

      const data = await response.json();

      if (response.ok) {
        if (data.token) {
          // Registration successful with immediate login - create user object
          const user = {
            id: data.userId || 0,
            email: data.email || selectedWallet,
            role: UserRole.STUDENT,
            isActive: true
          };
          login(data.token, user);
          navigate('/student/dashboard');
        } else {
          // Registration successful, now need to authenticate
          setStep('login');
        }
      } else {
        setError(data.message || 'Registration failed');
      }
    } catch (err: any) {
      setError('Registration failed: ' + err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleLogin = async () => {
    if (!selectedWallet) {
      setError('Please select a wallet address first');
      return;
    }

    setLoading(true);
    setError('');

    try {
      // Get nonce
      const nonceResponse = await fetch(`http://localhost:8081/auth/wallet/nonce?walletAddress=${selectedWallet}`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
      });

      const nonceData = await nonceResponse.json();

      if (!nonceResponse.ok) {
        throw new Error(nonceData.errorMessage || nonceData.message || 'Failed to get nonce');
      }

      // Check if the response indicates success
      if (!nonceData.success && nonceData.errorMessage) {
        throw new Error(nonceData.errorMessage);
      }

      // For demo purposes, we'll simulate a signature
      // In real app, this would be signed by MetaMask
      const demoSignature = '0x' + '1'.repeat(130); // Fake signature for demo

      // Authenticate
      const authResponse = await fetch('http://localhost:8081/auth/wallet/authenticate', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          walletAddress: selectedWallet,
          signature: demoSignature,
          message: nonceData.message,
        }),
      });

      const authData = await authResponse.json();

      if (authResponse.ok && authData.token) {
        // Create user object from auth result
        const user = {
          id: authData.userId || 0,
          email: authData.email || selectedWallet,
          role: UserRole.STUDENT,
          isActive: true
        };
        login(authData.token, user);
        navigate('/student/dashboard');
      } else {
        // Check if the error is about wallet not being registered
        if (authData.message && authData.message.includes('not registered')) {
          setError('Wallet not registered. Please register first using the "Register New Student" button.');
        } else {
          setError(authData.message || 'Authentication failed');
        }
      }
    } catch (err: any) {
      // Handle specific error cases
      if (err.message.includes('not registered') || err.message.includes('not found')) {
        setError('Wallet not registered. Please register first using the "Register New Student" button.');
      } else {
        setError('Login failed: ' + err.message);
      }
    } finally {
      setLoading(false);
    }
  };

  const renderWalletSelect = () => (
    <Box>
      <Typography variant="h6" gutterBottom>
        Demo Mode - Select a Wallet Address
      </Typography>
      
      <Alert severity="info" sx={{ mb: 3 }}>
        Since MetaMask is having issues, use these demo wallet addresses to test the system.
        In production, these would come from your actual MetaMask wallet.
      </Alert>

      <Typography variant="body2" sx={{ mb: 2 }}>
        Choose a wallet address:
      </Typography>

      {demoWallets.map((wallet, index) => {
        const walletNames = [
          'John Doe', 
          'Jane Smith', 
          'Alice Johnson', 
          'Bob Wilson', 
          'Your MetaMask', 
          'Ganache Account 5',
          'Ganache Account 6', 
          'Ganache Account 7'
        ];
        return (
          <Button
            key={wallet}
            variant={selectedWallet === wallet ? 'contained' : 'outlined'}
            fullWidth
            sx={{ mb: 1, justifyContent: 'flex-start', fontFamily: 'monospace' }}
            onClick={() => handleWalletSelect(wallet)}
          >
            {walletNames[index]}: {wallet}
          </Button>
        );
      })}

      {selectedWallet && (
        <Box sx={{ mt: 3 }}>
          <Alert severity="success" sx={{ mb: 2 }}>
            Selected: {selectedWallet}
          </Alert>
          
          <Box sx={{ display: 'flex', gap: 2 }}>
            <Button
              variant="contained"
              onClick={() => setStep('register')}
              fullWidth
            >
              Register New Student
            </Button>
            <Button
              variant="outlined"
              onClick={() => setStep('login')}
              fullWidth
            >
              Login Existing Student
            </Button>
          </Box>
        </Box>
      )}
    </Box>
  );

  const renderRegister = () => (
    <Box>
      <Typography variant="h6" gutterBottom>
        Register Student with Wallet
      </Typography>
      
      <Alert severity="info" sx={{ mb: 2 }}>
        Wallet: {selectedWallet}
      </Alert>

      <TextField
        fullWidth
        label="Display Name"
        value={formData.displayName}
        onChange={(e) => setFormData(prev => ({ ...prev, displayName: e.target.value }))}
        margin="normal"
        required
      />

      <TextField
        fullWidth
        label="Primary Email"
        type="email"
        value={formData.primaryEmail}
        onChange={(e) => setFormData(prev => ({ ...prev, primaryEmail: e.target.value }))}
        margin="normal"
        required
      />

      <TextField
        fullWidth
        label="Phone Number (Optional)"
        value={formData.phoneNo}
        onChange={(e) => setFormData(prev => ({ ...prev, phoneNo: e.target.value }))}
        margin="normal"
      />

      <Box sx={{ mt: 3, display: 'flex', gap: 2 }}>
        <Button
          variant="outlined"
          onClick={() => setStep('select')}
          fullWidth
        >
          Back
        </Button>
        <Button
          variant="contained"
          onClick={handleRegister}
          disabled={loading}
          fullWidth
        >
          {loading ? 'Registering...' : 'Register'}
        </Button>
      </Box>
    </Box>
  );

  const renderLogin = () => (
    <Box>
      <Typography variant="h6" gutterBottom>
        Login with Wallet
      </Typography>
      
      <Alert severity="info" sx={{ mb: 2 }}>
        Wallet: {selectedWallet}
      </Alert>

      <Typography variant="body2" sx={{ mb: 3 }}>
        Click login to authenticate with this wallet address.
        (In demo mode, signature verification is simulated)
      </Typography>

      <Box sx={{ display: 'flex', gap: 2 }}>
        <Button
          variant="outlined"
          onClick={() => setStep('select')}
          fullWidth
        >
          Back
        </Button>
        <Button
          variant="contained"
          onClick={handleLogin}
          disabled={loading}
          fullWidth
        >
          {loading ? 'Logging in...' : 'Login'}
        </Button>
      </Box>
    </Box>
  );

  return (
    <Card sx={{ maxWidth: 600, mx: 'auto', mt: 4 }}>
      <CardContent>
        <Typography variant="h5" gutterBottom align="center">
          Wallet Demo Mode
        </Typography>
        
        <Divider sx={{ mb: 3 }} />

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        {step === 'select' && renderWalletSelect()}
        {step === 'register' && renderRegister()}
        {step === 'login' && renderLogin()}
      </CardContent>
    </Card>
  );
};

export default SimpleWalletDemo;