import React, { useState, useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  Button,
  Typography,
  Alert,
  Accordion,
  AccordionSummary,
  AccordionDetails,
  List,
  ListItem,
  ListItemText,
  Chip,
  Divider,
} from '@mui/material';
import { 
  ExpandMore, 
  Refresh, 
  Warning, 
  CheckCircle, 
  Error,
  Help 
} from '@mui/icons-material';
import { walletService } from '../services/walletService';

const MetaMaskTroubleshoot: React.FC = () => {
  const [connectionHealth, setConnectionHealth] = useState<{ isHealthy: boolean; message: string } | null>(null);
  const [loading, setLoading] = useState(false);
  const [accounts, setAccounts] = useState<string[]>([]);
  const [chainId, setChainId] = useState<string>('');

  useEffect(() => {
    checkMetaMaskStatus();
  }, []);

  const checkMetaMaskStatus = async () => {
    setLoading(true);
    
    try {
      // Check if MetaMask is installed
      if (!walletService.isMetaMaskInstalled()) {
        setConnectionHealth({ isHealthy: false, message: 'MetaMask not installed' });
        return;
      }

      // Check connection health
      const health = await walletService.checkConnectionHealth();
      setConnectionHealth(health);

      // Get accounts
      try {
        const accountList = await window.ethereum.request({ method: 'eth_accounts' });
        setAccounts(accountList);
      } catch (error) {
        console.error('Error getting accounts:', error);
      }

      // Get chain ID
      try {
        const chain = await window.ethereum.request({ method: 'eth_chainId' });
        setChainId(chain);
      } catch (error) {
        console.error('Error getting chain ID:', error);
      }
    } catch (error) {
      console.error('Error checking MetaMask status:', error);
      setConnectionHealth({ isHealthy: false, message: 'Error checking status' });
    } finally {
      setLoading(false);
    }
  };

  const clearPendingRequests = async () => {
    setLoading(true);
    try {
      await walletService.clearPendingRequests();
      await checkMetaMaskStatus();
    } catch (error) {
      console.error('Error clearing requests:', error);
    } finally {
      setLoading(false);
    }
  };

  const renderStatus = () => {
    if (!connectionHealth) return null;

    const severity = connectionHealth.isHealthy ? 'success' : 'error';
    const icon = connectionHealth.isHealthy ? <CheckCircle /> : <Error />;

    return (
      <Alert severity={severity} icon={icon} sx={{ mb: 2 }}>
        <Typography variant="body2">
          <strong>Status:</strong> {connectionHealth.message}
        </Typography>
      </Alert>
    );
  };

  const renderAccountInfo = () => (
    <Box sx={{ mb: 2 }}>
      <Typography variant="h6" gutterBottom>
        Account Information
      </Typography>
      
      <Box sx={{ mb: 1 }}>
        <Typography variant="body2" color="text.secondary">
          Connected Accounts: {accounts.length}
        </Typography>
      </Box>
      
      {accounts.map((account, index) => (
        <Chip
          key={account}
          label={`${account.slice(0, 6)}...${account.slice(-4)}`}
          variant="outlined"
          size="small"
          sx={{ mr: 1, mb: 1 }}
        />
      ))}
      
      {chainId && (
        <Box sx={{ mt: 1 }}>
          <Typography variant="body2" color="text.secondary">
            Chain ID: {chainId}
          </Typography>
        </Box>
      )}
    </Box>
  );

  return (
    <Card sx={{ maxWidth: 600, mx: 'auto', mt: 4 }}>
      <CardContent>
        <Typography variant="h5" component="h1" gutterBottom align="center">
          MetaMask Troubleshooting
        </Typography>
        
        {renderStatus()}
        
        <Box sx={{ display: 'flex', gap: 2, mb: 3 }}>
          <Button
            variant="outlined"
            onClick={checkMetaMaskStatus}
            disabled={loading}
            startIcon={<Refresh />}
          >
            Check Status
          </Button>
          
          <Button
            variant="outlined"
            onClick={clearPendingRequests}
            disabled={loading}
            startIcon={<Warning />}
            color="warning"
          >
            Clear Pending
          </Button>
        </Box>

        {walletService.isMetaMaskInstalled() && renderAccountInfo()}

        <Divider sx={{ my: 3 }} />

        <Typography variant="h6" gutterBottom>
          Common Issues & Solutions
        </Typography>

        <Accordion>
          <AccordionSummary expandIcon={<ExpandMore />}>
            <Typography>MetaMask is asking for password directly</Typography>
          </AccordionSummary>
          <AccordionDetails>
            <Typography variant="body2" paragraph>
              This is normal behavior when MetaMask is locked. Here's what to do:
            </Typography>
            <List dense>
              <ListItem>
                <ListItemText primary="1. Enter your MetaMask password to unlock it" />
              </ListItem>
              <ListItem>
                <ListItemText primary="2. After unlocking, you'll see the connection request" />
              </ListItem>
              <ListItem>
                <ListItemText primary="3. Click 'Connect' to approve the connection" />
              </ListItem>
            </List>
          </AccordionDetails>
        </Accordion>

        <Accordion>
          <AccordionSummary expandIcon={<ExpandMore />}>
            <Typography>Pending connection request error</Typography>
          </AccordionSummary>
          <AccordionDetails>
            <Typography variant="body2" paragraph>
              If you see "Request already pending", try these steps:
            </Typography>
            <List dense>
              <ListItem>
                <ListItemText primary="1. Open MetaMask extension" />
              </ListItem>
              <ListItem>
                <ListItemText primary="2. Look for any pending notifications" />
              </ListItem>
              <ListItem>
                <ListItemText primary="3. Approve or reject the pending request" />
              </ListItem>
              <ListItem>
                <ListItemText primary="4. Click 'Clear Pending' button above" />
              </ListItem>
              <ListItem>
                <ListItemText primary="5. Try connecting again" />
              </ListItem>
            </List>
          </AccordionDetails>
        </Accordion>

        <Accordion>
          <AccordionSummary expandIcon={<ExpandMore />}>
            <Typography>MetaMask not responding</Typography>
          </AccordionSummary>
          <AccordionDetails>
            <Typography variant="body2" paragraph>
              If MetaMask seems stuck or unresponsive:
            </Typography>
            <List dense>
              <ListItem>
                <ListItemText primary="1. Close all browser tabs with this application" />
              </ListItem>
              <ListItem>
                <ListItemText primary="2. Open MetaMask extension and check for errors" />
              </ListItem>
              <ListItem>
                <ListItemText primary="3. Try refreshing the MetaMask extension" />
              </ListItem>
              <ListItem>
                <ListItemText primary="4. Restart your browser if needed" />
              </ListItem>
              <ListItem>
                <ListItemText primary="5. Return to this application and try again" />
              </ListItem>
            </List>
          </AccordionDetails>
        </Accordion>

        <Accordion>
          <AccordionSummary expandIcon={<ExpandMore />}>
            <Typography>Connection keeps failing</Typography>
          </AccordionSummary>
          <AccordionDetails>
            <Typography variant="body2" paragraph>
              If connections consistently fail:
            </Typography>
            <List dense>
              <ListItem>
                <ListItemText primary="1. Make sure MetaMask is updated to the latest version" />
              </ListItem>
              <ListItem>
                <ListItemText primary="2. Check that you have at least one account in MetaMask" />
              </ListItem>
              <ListItem>
                <ListItemText primary="3. Try disconnecting and reconnecting to this site in MetaMask settings" />
              </ListItem>
              <ListItem>
                <ListItemText primary="4. Clear your browser cache and cookies" />
              </ListItem>
              <ListItem>
                <ListItemText primary="5. Try using the Demo Mode as an alternative" />
              </ListItem>
            </List>
          </AccordionDetails>
        </Accordion>

        <Alert severity="info" sx={{ mt: 3 }}>
          <Typography variant="body2">
            <strong>Still having issues?</strong> Try using the "Demo Mode" tab on the login page, 
            which bypasses MetaMask entirely and lets you test the system with pre-configured wallet addresses.
          </Typography>
        </Alert>
      </CardContent>
    </Card>
  );
};

export default MetaMaskTroubleshoot;