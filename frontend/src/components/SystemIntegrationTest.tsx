import React, { useState, useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Button,
  Grid,
  Chip,
  CircularProgress,
  Alert,
  List,
  ListItem,
  ListItemIcon,
  ListItemText
} from '@mui/material';
import {
  CheckCircle,
  Error,
  Warning,
  Storage,
  Link as LinkIcon,
  Security,
  Api
} from '@mui/icons-material';
import { runIntegrationTests, SystemHealthCheck } from '../services/integrationTest';

interface IntegrationTestResults {
  systemHealth: SystemHealthCheck;
  walletIntegration: boolean;
}

const SystemIntegrationTest: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const [results, setResults] = useState<IntegrationTestResults | null>(null);
  const [error, setError] = useState<string | null>(null);

  const runTests = async () => {
    setLoading(true);
    setError(null);
    
    try {
      const testResults = await runIntegrationTests();
      setResults(testResults);
    } catch (err: unknown) {
      setError((err as Error)?.message || 'Integration tests failed');
    } finally {
      setLoading(false);
    }
  };

  const getStatusIcon = (status: boolean) => {
    return status ? (
      <CheckCircle color="success" />
    ) : (
      <Error color="error" />
    );
  };

  const getStatusChip = (status: boolean, label: string) => {
    return (
      <Chip
        icon={getStatusIcon(status)}
        label={label}
        color={status ? 'success' : 'error'}
        variant="outlined"
      />
    );
  };

  const getOverallStatus = () => {
    if (!results) return null;
    
    const { systemHealth, walletIntegration } = results;
    const criticalServices = systemHealth.api && systemHealth.database;
    
    if (criticalServices && systemHealth.blockchain && systemHealth.smartContract && walletIntegration) {
      return { status: 'excellent', message: 'All systems operational', color: 'success' };
    } else if (criticalServices) {
      return { status: 'good', message: 'Core systems operational', color: 'warning' };
    } else {
      return { status: 'poor', message: 'Critical systems down', color: 'error' };
    }
  };

  return (
    <Box p={3}>
      <Typography variant="h4" gutterBottom>
        System Integration Test
      </Typography>
      
      <Typography variant="body1" color="text.secondary" paragraph>
        This tool tests the integration between frontend, backend, blockchain, and wallet services.
      </Typography>

      <Box mb={3}>
        <Button
          variant="contained"
          onClick={runTests}
          disabled={loading}
          startIcon={loading ? <CircularProgress size={20} /> : <Api />}
        >
          {loading ? 'Running Tests...' : 'Run Integration Tests'}
        </Button>
      </Box>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {results && (
        <Grid container spacing={3}>
          {/* Overall Status */}
          <Grid item xs={12}>
            <Card>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Overall System Status
                </Typography>
                {(() => {
                  const status = getOverallStatus();
                  return status ? (
                    <Alert severity={status.color as any}>
                      <Typography variant="h6">{status.status.toUpperCase()}</Typography>
                      <Typography>{status.message}</Typography>
                    </Alert>
                  ) : null;
                })()}
              </CardContent>
            </Card>
          </Grid>

          {/* Backend Services */}
          <Grid item xs={12} md={6}>
            <Card>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Backend Services
                </Typography>
                <List>
                  <ListItem>
                    <ListItemIcon>
                      <Api />
                    </ListItemIcon>
                    <ListItemText primary="API Server" />
                    {getStatusChip(results.systemHealth.api, results.systemHealth.api ? 'Connected' : 'Disconnected')}
                  </ListItem>
                  
                  <ListItem>
                    <ListItemIcon>
                      <Storage />
                    </ListItemIcon>
                    <ListItemText primary="Database" />
                    {getStatusChip(results.systemHealth.database, results.systemHealth.database ? 'Connected' : 'Disconnected')}
                  </ListItem>
                </List>
              </CardContent>
            </Card>
          </Grid>

          {/* Blockchain Services */}
          <Grid item xs={12} md={6}>
            <Card>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Blockchain Services
                </Typography>
                <List>
                  <ListItem>
                    <ListItemIcon>
                      <LinkIcon />
                    </ListItemIcon>
                    <ListItemText primary="Blockchain Network" />
                    {getStatusChip(results.systemHealth.blockchain, results.systemHealth.blockchain ? 'Connected' : 'Disconnected')}
                  </ListItem>
                  
                  <ListItem>
                    <ListItemIcon>
                      <Security />
                    </ListItemIcon>
                    <ListItemText primary="Smart Contract" />
                    {getStatusChip(results.systemHealth.smartContract, results.systemHealth.smartContract ? 'Deployed' : 'Not Found')}
                  </ListItem>
                </List>
              </CardContent>
            </Card>
          </Grid>

          {/* Wallet Integration */}
          <Grid item xs={12}>
            <Card>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Wallet Integration
                </Typography>
                <Box display="flex" alignItems="center" gap={2}>
                  {getStatusIcon(results.walletIntegration)}
                  <Typography>
                    MetaMask Integration: {results.walletIntegration ? 'Available' : 'Not Available'}
                  </Typography>
                </Box>
                {!results.walletIntegration && (
                  <Alert severity="info" sx={{ mt: 2 }}>
                    MetaMask extension is required for wallet functionality. 
                    Please install MetaMask to enable blockchain features.
                  </Alert>
                )}
              </CardContent>
            </Card>
          </Grid>

          {/* Recommendations */}
          <Grid item xs={12}>
            <Card>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Recommendations
                </Typography>
                <List>
                  {!results.systemHealth.api && (
                    <ListItem>
                      <ListItemIcon><Error color="error" /></ListItemIcon>
                      <ListItemText 
                        primary="API Server Down" 
                        secondary="Check if the backend server is running on port 8080"
                      />
                    </ListItem>
                  )}
                  
                  {!results.systemHealth.database && (
                    <ListItem>
                      <ListItemIcon><Error color="error" /></ListItemIcon>
                      <ListItemText 
                        primary="Database Connection Failed" 
                        secondary="Verify PostgreSQL is running and connection settings are correct"
                      />
                    </ListItem>
                  )}
                  
                  {!results.systemHealth.blockchain && (
                    <ListItem>
                      <ListItemIcon><Warning color="warning" /></ListItemIcon>
                      <ListItemText 
                        primary="Blockchain Network Unavailable" 
                        secondary="System will operate in database-only mode. Deploy local blockchain for full functionality"
                      />
                    </ListItem>
                  )}
                  
                  {!results.systemHealth.smartContract && (
                    <ListItem>
                      <ListItemIcon><Warning color="warning" /></ListItemIcon>
                      <ListItemText 
                        primary="Smart Contract Not Deployed" 
                        secondary="Deploy the CredentialContract to enable blockchain verification"
                      />
                    </ListItem>
                  )}
                  
                  {!results.walletIntegration && (
                    <ListItem>
                      <ListItemIcon><Warning color="warning" /></ListItemIcon>
                      <ListItemText 
                        primary="Wallet Extension Missing" 
                        secondary="Install MetaMask browser extension for wallet connectivity"
                      />
                    </ListItem>
                  )}
                </List>
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      )}
    </Box>
  );
};

export default SystemIntegrationTest;