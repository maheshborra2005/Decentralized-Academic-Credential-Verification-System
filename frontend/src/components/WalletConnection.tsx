import React, { useState, useEffect } from 'react';
import {
  Box,
  Button,
  Card,
  CardContent,
  Typography,
  Alert,
  CircularProgress,
  Chip,
  IconButton,
  Tooltip,
} from '@mui/material';
import {
  AccountBalanceWallet,
  ContentCopy,
  CheckCircle,
  Error,
} from '@mui/icons-material';
import walletService, { WalletConnection as WalletConnectionType } from '../services/walletService';
import studentApi from '../services/studentApi';

interface WalletConnectionProps {
  onWalletConnected?: (address: string) => void;
  onWalletDisconnected?: () => void;
}

const WalletConnection: React.FC<WalletConnectionProps> = ({
  onWalletConnected,
  onWalletDisconnected,
}) => {
  const [walletConnection, setWalletConnection] = useState<WalletConnectionType>({
    address: '',
    isConnected: false,
  });
  const [isConnecting, setIsConnecting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [isMetaMaskInstalled, setIsMetaMaskInstalled] = useState(false);

  useEffect(() => {
    // Check if MetaMask is installed
    setIsMetaMaskInstalled(walletService.isMetaMaskInstalled());

    // Check existing connection
    const existingConnection = walletService.getWalletConnection();
    setWalletConnection(existingConnection);

    // Verify connection is still valid
    if (existingConnection.isConnected) {
      verifyConnection();
    }

    // Set up event listeners
    walletService.onAccountsChanged(handleAccountsChanged);
    walletService.onChainChanged(handleChainChanged);

    return () => {
      walletService.removeAllListeners();
    };
  }, []);

  const verifyConnection = async () => {
    try {
      const isConnected = await walletService.isWalletConnected();
      if (!isConnected) {
        handleDisconnect();
      }
    } catch (error) {
      console.error('Error verifying wallet connection:', error);
      handleDisconnect();
    }
  };

  const handleAccountsChanged = (accounts: string[]) => {
    if (accounts.length === 0) {
      handleDisconnect();
    } else {
      const newAddress = accounts[0];
      setWalletConnection({
        address: newAddress,
        isConnected: true,
      });
      localStorage.setItem('walletAddress', newAddress);
    }
  };

  const handleChainChanged = (chainId: string) => {
    // Reload the page when chain changes to avoid issues
    window.location.reload();
  };

  const handleConnect = async () => {
    if (!isMetaMaskInstalled) {
      setError('MetaMask is not installed. Please install MetaMask to continue.');
      return;
    }

    setIsConnecting(true);
    setError(null);
    setSuccess(null);

    try {
      // Connect to wallet
      const connection = await walletService.connectWallet();
      setWalletConnection(connection);

      // Send wallet address to backend
      await studentApi.connectWallet(connection.address);

      setSuccess('Wallet connected successfully!');
      onWalletConnected?.(connection.address);
    } catch (error: any) {
      console.error('Error connecting wallet:', error);
      setError(error.message || 'Failed to connect wallet');
      walletService.disconnectWallet();
      setWalletConnection({ address: '', isConnected: false });
    } finally {
      setIsConnecting(false);
    }
  };

  const handleDisconnect = () => {
    walletService.disconnectWallet();
    setWalletConnection({ address: '', isConnected: false });
    setError(null);
    setSuccess(null);
    onWalletDisconnected?.();
  };

  const copyToClipboard = async () => {
    try {
      await navigator.clipboard.writeText(walletConnection.address);
      setSuccess('Address copied to clipboard!');
      setTimeout(() => setSuccess(null), 3000);
    } catch (error) {
      setError('Failed to copy address');
    }
  };

  const formatAddress = (address: string) => {
    if (!address) return '';
    return `${address.slice(0, 6)}...${address.slice(-4)}`;
  };

  if (!isMetaMaskInstalled) {
    return (
      <Card>
        <CardContent>
          <Box display="flex" alignItems="center" gap={2} mb={2}>
            <Error color="error" />
            <Typography variant="h6">MetaMask Required</Typography>
          </Box>
          <Typography variant="body2" color="text.secondary" mb={2}>
            MetaMask is required to connect your wallet. Please install MetaMask browser extension to continue.
          </Typography>
          <Button
            variant="contained"
            href="https://metamask.io/download/"
            target="_blank"
            rel="noopener noreferrer"
          >
            Install MetaMask
          </Button>
        </CardContent>
      </Card>
    );
  }

  return (
    <Card>
      <CardContent>
        <Box display="flex" alignItems="center" gap={2} mb={2}>
          <AccountBalanceWallet color={walletConnection.isConnected ? 'success' : 'action'} />
          <Typography variant="h6">
            Wallet Connection
          </Typography>
          {walletConnection.isConnected && (
            <Chip
              icon={<CheckCircle />}
              label="Connected"
              color="success"
              size="small"
            />
          )}
        </Box>

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        {success && (
          <Alert severity="success" sx={{ mb: 2 }}>
            {success}
          </Alert>
        )}

        {walletConnection.isConnected ? (
          <Box>
            <Typography variant="body2" color="text.secondary" mb={1}>
              Connected Address:
            </Typography>
            <Box display="flex" alignItems="center" gap={1} mb={2}>
              <Typography variant="body1" fontFamily="monospace">
                {formatAddress(walletConnection.address)}
              </Typography>
              <Tooltip title="Copy full address">
                <IconButton size="small" onClick={copyToClipboard}>
                  <ContentCopy fontSize="small" />
                </IconButton>
              </Tooltip>
            </Box>
            <Button
              variant="outlined"
              color="error"
              onClick={handleDisconnect}
            >
              Disconnect Wallet
            </Button>
          </Box>
        ) : (
          <Box>
            <Typography variant="body2" color="text.secondary" mb={2}>
              Connect your MetaMask wallet to manage your academic credentials.
            </Typography>
            <Button
              variant="contained"
              onClick={handleConnect}
              disabled={isConnecting}
              startIcon={isConnecting ? <CircularProgress size={20} /> : <AccountBalanceWallet />}
            >
              {isConnecting ? 'Connecting...' : 'Connect Wallet'}
            </Button>
          </Box>
        )}
      </CardContent>
    </Card>
  );
};

export default WalletConnection;