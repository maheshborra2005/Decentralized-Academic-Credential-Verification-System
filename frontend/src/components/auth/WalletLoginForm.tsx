import React, { useState, useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  Button,
  Typography,
  Alert,
  CircularProgress,
  Link,
  Chip,
  Divider,
} from '@mui/material';
import { AccountBalanceWallet, Login, Refresh } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { walletService, WalletConnection } from '../../services/walletService';
import { UserRole } from '../../types';

interface WalletLoginFormProps {
  onSwitchToRegister?: () => void;
}

const WalletLoginForm: React.FC<WalletLoginFormProps> = ({ onSwitchToRegister }) => {
  const [walletConnection, setWalletConnection] = useState<WalletConnection>({ address: '', isConnected: false });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [step, setStep] = useState<'connect' | 'authenticate'>('connect');
  const [connectionHealth, setConnectionHealth] = useState<{ isHealthy: boolean; message: string } | null>(null);

  const { login } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    // Check if wallet is already connected
    const checkWalletConnection = async () => {
      if (walletService.isMetaMaskInstalled()) {
        try {
          const health = await walletService.checkConnectionHealth();
          setConnectionHealth(health);
          
          if (health.isHealthy) {
            const currentAccount = await walletService.getCurrentAccount();
            if (currentAccount) {
              setWalletConnection({ address: currentAccount, isConnected: true });
              setStep('authenticate');
            }
          }
        } catch (error) {
          console.error('Error checking wallet connection:', error);
          // Don't show error, just stay on connect step
        }
      }
    };

    checkWalletConnection();
  }, []);

  const handleConnectWallet = async () => {
    setLoading(true);
    setError(null);

    try {
      const connection = await walletService.connectWallet();
      setWalletConnection(connection);
      setStep('authenticate');
      
      // Update connection health
      const health = await walletService.checkConnectionHealth();
      setConnectionHealth(health);
    } catch (err: any) {
      console.error('Wallet connection error:', err);
      
      if (err.message.includes('not installed')) {
        setError('MetaMask is not installed. Please install MetaMask extension and refresh the page.');
      } else if (err.message.includes('rejected') || err.code === 4001) {
        setError('Connection was rejected. Please try again and approve the connection in MetaMask.');
      } else if (err.message.includes('pending') || err.code === -32002) {
        setError('There is a pending MetaMask request. Please check MetaMask, approve or reject the pending request, and try again.');
      } else if (err.message.includes('timeout')) {
        setError('Connection timed out. Please make sure MetaMask is unlocked and try again.');
      } else if (err.message.includes('unauthorized')) {
        setError('MetaMask is locked. Please unlock MetaMask with your password and try again.');
      } else {
        setError(`Connection failed: ${err.message}`);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleAuthenticate = async () => {
    setLoading(true);
    setError(null);

    try {
      const authResult = await walletService.completeWalletAuth();
      
      if (authResult.token) {
        // Create user object from auth result
        const user = {
          id: authResult.userId || 0,
          email: authResult.email || authResult.walletAddress || '',
          role: UserRole.STUDENT,
          isActive: true
        };
        
        login(authResult.token, user);
        navigate('/student/dashboard');
      } else {
        setError(authResult.message || 'Authentication failed');
      }
    } catch (err: any) {
      console.error('Authentication error:', err);
      
      if (err.message.includes('not registered')) {
        setError('Wallet not registered. Please register first using the registration form.');
      } else if (err.message.includes('rejected') || err.code === 4001) {
        setError('Signature was rejected. Please try again and approve the signature request in MetaMask.');
      } else {
        setError(err.message || 'Authentication failed. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleClearAndRetry = async () => {
    setLoading(true);
    setError(null);
    
    try {
      // Clear any pending requests and reset state
      await walletService.clearPendingRequests();
      setWalletConnection({ address: '', isConnected: false });
      setStep('connect');
      
      // Check connection health after clearing
      const health = await walletService.checkConnectionHealth();
      setConnectionHealth(health);
    } catch (error) {
      console.error('Error clearing requests:', error);
    } finally {
      setLoading(false);
    }
  };

  const renderConnectionHealth = () => {
    if (!connectionHealth) return null;

    return (
      <Alert 
        severity={connectionHealth.isHealthy ? 'success' : 'warning'} 
        sx={{ mb: 2, fontSize: '0.875rem' }}
      >
        <Typography variant="body2">
          <strong>MetaMask Status:</strong> {connectionHealth.message}
        </Typography>
      </Alert>
    );
  };

  const renderConnectWallet = () => (
    <Box textAlign="center">
      <AccountBalanceWallet sx={{ fontSize: 64, color: 'primary.main', mb: 2 }} />
      <Typography variant="h6" gutterBottom>
        Connect Your Wallet
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
        Connect your wallet to sign in to your student account.
      </Typography>
      
      {renderConnectionHealth()}
      
      <Alert severity="info" sx={{ mb: 3, textAlign: 'left' }}>
        <Typography variant="body2" sx={{ fontWeight: 'bold', mb: 1 }}>
          Connection Steps:
        </Typography>
        <Typography variant="body2" component="div">
          1. Click "Connect MetaMask" below<br/>
          2. <strong>If MetaMask asks for password</strong> - enter it to unlock<br/>
          3. <strong>Approve the connection</strong> when prompted<br/>
          4. Your wallet will be connected!
        </Typography>
      </Alert>
      
      {!walletService.isMetaMaskInstalled() && (
        <Alert severity="warning" sx={{ mb: 2 }}>
          MetaMask is not installed. Please install MetaMask extension from{' '}
          <Link href="https://metamask.io" target="_blank" rel="noopener">
            metamask.io
          </Link>{' '}
          and refresh this page.
        </Alert>
      )}

      <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
        <Button
          variant="contained"
          size="large"
          onClick={handleConnectWallet}
          disabled={loading || !walletService.isMetaMaskInstalled()}
          startIcon={loading ? <CircularProgress size={20} /> : <AccountBalanceWallet />}
        >
          {loading ? 'Connecting...' : 'Connect MetaMask'}
        </Button>
        
        {error && error.includes('pending') && (
          <Button
            variant="outlined"
            size="medium"
            onClick={handleClearAndRetry}
            disabled={loading}
            startIcon={<Refresh />}
            color="warning"
          >
            Clear Pending & Retry
          </Button>
        )}
      </Box>
      
      {walletService.isMetaMaskInstalled() && (
        <Typography variant="caption" display="block" sx={{ mt: 2, color: 'text.secondary' }}>
          Note: If MetaMask is locked, you'll need to enter your password first
        </Typography>
      )}
    </Box>
  );

  const renderAuthenticate = () => (
    <Box textAlign="center">
      <Login sx={{ fontSize: 64, color: 'primary.main', mb: 2 }} />
      <Typography variant="h6" gutterBottom>
        Sign Message to Login
      </Typography>
      
      <Chip 
        label={`${walletConnection.address.slice(0, 6)}...${walletConnection.address.slice(-4)}`}
        variant="outlined"
        size="small"
        sx={{ mb: 2 }}
      />
      
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        Please sign the message in your wallet to authenticate and access your account.
      </Typography>
      
      <Alert severity="info" sx={{ mb: 3, textAlign: 'left' }}>
        <Typography variant="body2">
          <strong>What happens next:</strong><br/>
          1. MetaMask will ask you to sign a message<br/>
          2. This proves you own the wallet<br/>
          3. No gas fees required for signing!
        </Typography>
      </Alert>
      
      <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
        <Button
          variant="contained"
          size="large"
          onClick={handleAuthenticate}
          disabled={loading}
          startIcon={loading ? <CircularProgress size={20} /> : <Login />}
        >
          {loading ? 'Authenticating...' : 'Sign & Login'}
        </Button>

        <Button
          variant="text"
          size="small"
          onClick={() => {
            setStep('connect');
            setWalletConnection({ address: '', isConnected: false });
            walletService.disconnectWallet();
          }}
        >
          Use Different Wallet
        </Button>
      </Box>
    </Box>
  );

  return (
    <Card sx={{ maxWidth: 500, mx: 'auto', mt: 4 }}>
      <CardContent>
        <Typography variant="h5" component="h1" gutterBottom align="center">
          Student Login
        </Typography>
        
        {error && (
          <Alert 
            severity="error" 
            sx={{ mb: 2 }}
            action={
              error.includes('pending') ? (
                <Button 
                  color="inherit" 
                  size="small" 
                  onClick={handleClearAndRetry}
                  startIcon={<Refresh />}
                >
                  Clear & Retry
                </Button>
              ) : undefined
            }
          >
            {error}
          </Alert>
        )}

        {step === 'connect' && renderConnectWallet()}
        {step === 'authenticate' && renderAuthenticate()}

        {onSwitchToRegister && (
          <>
            <Divider sx={{ my: 3 }} />
            <Box textAlign="center">
              <Typography variant="body2">
                Don't have an account?{' '}
                <Link
                  component="button"
                  type="button"
                  onClick={onSwitchToRegister}
                  sx={{ textDecoration: 'none' }}
                >
                  Register here
                </Link>
              </Typography>
            </Box>
          </>
        )}
      </CardContent>
    </Card>
  );
};

export default WalletLoginForm;