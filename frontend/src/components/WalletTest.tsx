import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Button,
  Typography,
  Alert,
  CircularProgress,
} from '@mui/material';
import { walletService } from '../services/walletService';

const WalletTest: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<string>('');
  const [error, setError] = useState<string>('');

  const testMetaMaskStatus = async () => {
    setLoading(true);
    setError('');
    try {
      if (!walletService.isMetaMaskInstalled()) {
        setResult('MetaMask: Not installed');
        return;
      }

      // Check if we can access accounts (indicates if unlocked)
      const accounts = await window.ethereum.request({ method: 'eth_accounts' });
      
      if (accounts.length > 0) {
        setResult(`MetaMask: Unlocked and connected to ${accounts[0].substring(0, 10)}...`);
      } else {
        setResult('MetaMask: Installed but locked or not connected');
      }
    } catch (err: any) {
      setError(`MetaMask status check failed: ${err.message}`);
    } finally {
      setLoading(false);
    }
  };

  const testWalletConnection = async () => {
    setLoading(true);
    setError('');
    try {
      const isConnected = await walletService.isWalletConnected();
      setResult(`Wallet connected: ${isConnected}`);
    } catch (err: any) {
      setError(`Error checking connection: ${err.message}`);
    } finally {
      setLoading(false);
    }
  };

  const testConnectWallet = async () => {
    setLoading(true);
    setError('');
    try {
      const connection = await walletService.connectWallet();
      setResult(`Connected to: ${connection.address}`);
    } catch (err: any) {
      setError(`Connection failed: ${err.message}`);
    } finally {
      setLoading(false);
    }
  };

  const testGetCurrentAccount = async () => {
    setLoading(true);
    setError('');
    try {
      const account = await walletService.getCurrentAccount();
      setResult(`Current account: ${account || 'None'}`);
    } catch (err: any) {
      setError(`Error getting account: ${err.message}`);
    } finally {
      setLoading(false);
    }
  };

  const testGetNonce = async () => {
    setLoading(true);
    setError('');
    try {
      const account = await walletService.getCurrentAccount();
      if (!account) {
        setError('No wallet connected');
        return;
      }
      
      const nonce = await walletService.getNonce(account);
      setResult(`Nonce received: ${nonce.nonce.substring(0, 20)}...`);
    } catch (err: any) {
      setError(`Nonce failed: ${err.message}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card sx={{ maxWidth: 600, mx: 'auto', mt: 4 }}>
      <CardContent>
        <Typography variant="h5" gutterBottom>
          Wallet Connection Test
        </Typography>
        
        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, mb: 3 }}>
          <Button variant="outlined" onClick={testMetaMaskStatus}>
            Check MetaMask Status
          </Button>
          
          <Button 
            variant="outlined" 
            onClick={testWalletConnection}
            disabled={loading}
          >
            Check Wallet Connection
          </Button>
          
          <Button 
            variant="contained" 
            onClick={testConnectWallet}
            disabled={loading}
          >
            Connect Wallet
          </Button>
          
          <Button 
            variant="outlined" 
            onClick={testGetCurrentAccount}
            disabled={loading}
          >
            Get Current Account
          </Button>
          
          <Button 
            variant="outlined" 
            onClick={testGetNonce}
            disabled={loading}
          >
            Test Get Nonce
          </Button>

          <Button 
            variant="outlined" 
            color="warning"
            onClick={() => {
              walletService.clearPendingRequests();
              walletService.disconnectWallet();
              setResult('Cleared pending requests and disconnected');
              setError('');
            }}
          >
            Clear Pending Requests
          </Button>

          <Button 
            variant="outlined" 
            color="error"
            onClick={async () => {
              try {
                // Clear everything
                walletService.clearPendingRequests();
                walletService.disconnectWallet();
                localStorage.clear();
                
                // Try to reset MetaMask connection state
                if (window.ethereum) {
                  try {
                    // This might help clear stuck requests
                    await window.ethereum.request({
                      method: 'wallet_requestPermissions',
                      params: [{ eth_accounts: {} }]
                    });
                  } catch (e) {
                    // Ignore errors, this is just to clear state
                  }
                }
                
                setResult('Complete reset performed. Refresh the page and try again.');
                setError('');
              } catch (e) {
                setResult('Reset completed. Please refresh the page.');
              }
            }}
          >
            Nuclear Reset (Refresh After)
          </Button>
        </Box>

        {loading && (
          <Box display="flex" alignItems="center" gap={1} mb={2}>
            <CircularProgress size={20} />
            <Typography>Processing...</Typography>
          </Box>
        )}

        {result && (
          <Alert severity="success" sx={{ mb: 2 }}>
            {result}
          </Alert>
        )}

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}
      </CardContent>
    </Card>
  );
};

export default WalletTest;