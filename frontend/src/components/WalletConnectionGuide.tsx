import React from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Alert,
  Stepper,
  Step,
  StepLabel,
  StepContent,
  List,
  ListItem,
  ListItemIcon,
  ListItemText,
  Chip,
} from '@mui/material';
import { 
  AccountBalanceWallet, 
  Lock, 
  CheckCircle, 
  Create,
  Security 
} from '@mui/icons-material';

const WalletConnectionGuide: React.FC = () => {
  const steps = [
    {
      label: 'Install MetaMask',
      icon: <AccountBalanceWallet />,
      content: (
        <Box>
          <Typography variant="body2" paragraph>
            If you don't have MetaMask installed:
          </Typography>
          <List dense>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="Visit metamask.io and install the browser extension" />
            </ListItem>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="Create a new wallet or import an existing one" />
            </ListItem>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="Make sure you have at least one account" />
            </ListItem>
          </List>
        </Box>
      )
    },
    {
      label: 'Unlock MetaMask',
      icon: <Lock />,
      content: (
        <Box>
          <Typography variant="body2" paragraph>
            Before connecting, ensure MetaMask is unlocked:
          </Typography>
          <List dense>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="Click the MetaMask extension icon in your browser" />
            </ListItem>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="Enter your password if prompted" />
            </ListItem>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="You should see your account balance and address" />
            </ListItem>
          </List>
          <Alert severity="info" sx={{ mt: 1 }}>
            <Typography variant="body2">
              <strong>Note:</strong> If MetaMask asks for password during connection, 
              this is normal - just unlock it and the connection will proceed.
            </Typography>
          </Alert>
        </Box>
      )
    },
    {
      label: 'Connect to Application',
      icon: <Security />,
      content: (
        <Box>
          <Typography variant="body2" paragraph>
            When you click "Connect MetaMask":
          </Typography>
          <List dense>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="MetaMask popup will appear" />
            </ListItem>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="Review the connection request" />
            </ListItem>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="Click 'Connect' to approve" />
            </ListItem>
          </List>
          <Alert severity="warning" sx={{ mt: 1 }}>
            <Typography variant="body2">
              <strong>Important:</strong> Only connect to trusted applications. 
              This connection allows the app to see your wallet address but cannot access your funds.
            </Typography>
          </Alert>
        </Box>
      )
    },
    {
      label: 'Sign Messages',
      icon: <Create />,
      content: (
        <Box>
          <Typography variant="body2" paragraph>
            For authentication, you'll need to sign messages:
          </Typography>
          <List dense>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="MetaMask will ask you to sign a message" />
            </ListItem>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="This proves you own the wallet" />
            </ListItem>
            <ListItem>
              <ListItemIcon><CheckCircle color="primary" /></ListItemIcon>
              <ListItemText primary="No gas fees required for signing!" />
            </ListItem>
          </List>
          <Alert severity="success" sx={{ mt: 1 }}>
            <Typography variant="body2">
              <strong>Security:</strong> Message signing is safe and free. 
              It only proves wallet ownership without spending any cryptocurrency.
            </Typography>
          </Alert>
        </Box>
      )
    }
  ];

  return (
    <Card sx={{ maxWidth: 600, mx: 'auto', mt: 4 }}>
      <CardContent>
        <Typography variant="h5" component="h1" gutterBottom align="center">
          MetaMask Connection Guide
        </Typography>
        
        <Typography variant="body2" color="text.secondary" align="center" sx={{ mb: 3 }}>
          Follow these steps for a smooth wallet connection experience
        </Typography>

        <Stepper orientation="vertical">
          {steps.map((step, index) => (
            <Step key={step.label} active={true} completed={false}>
              <StepLabel icon={step.icon}>
                <Typography variant="h6">{step.label}</Typography>
              </StepLabel>
              <StepContent>
                {step.content}
              </StepContent>
            </Step>
          ))}
        </Stepper>

        <Box sx={{ mt: 4 }}>
          <Typography variant="h6" gutterBottom>
            Common Error Messages & Solutions
          </Typography>
          
          <Box sx={{ mb: 2 }}>
            <Chip 
              label="Request already pending" 
              color="warning" 
              variant="outlined" 
              size="small" 
              sx={{ mr: 1, mb: 1 }} 
            />
            <Typography variant="body2" color="text.secondary">
              Check MetaMask for pending notifications and approve/reject them
            </Typography>
          </Box>

          <Box sx={{ mb: 2 }}>
            <Chip 
              label="User rejected request" 
              color="error" 
              variant="outlined" 
              size="small" 
              sx={{ mr: 1, mb: 1 }} 
            />
            <Typography variant="body2" color="text.secondary">
              You clicked "Reject" - try again and click "Connect" or "Sign"
            </Typography>
          </Box>

          <Box sx={{ mb: 2 }}>
            <Chip 
              label="MetaMask is locked" 
              color="info" 
              variant="outlined" 
              size="small" 
              sx={{ mr: 1, mb: 1 }} 
            />
            <Typography variant="body2" color="text.secondary">
              Enter your MetaMask password to unlock it
            </Typography>
          </Box>
        </Box>

        <Alert severity="info" sx={{ mt: 3 }}>
          <Typography variant="body2">
            <strong>Still having trouble?</strong> Use the "Troubleshoot" tab for detailed diagnostics 
            or try "Demo Mode" to test the system without MetaMask.
          </Typography>
        </Alert>
      </CardContent>
    </Card>
  );
};

export default WalletConnectionGuide;