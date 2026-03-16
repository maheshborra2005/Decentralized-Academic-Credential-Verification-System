/**
 * Integration test utilities for frontend-backend connectivity
 */

import api from './api';

export interface SystemHealthCheck {
  database: boolean;
  blockchain: boolean;
  smartContract: boolean;
  api: boolean;
}

/**
 * Perform comprehensive system health check
 */
export const performSystemHealthCheck = async (): Promise<SystemHealthCheck> => {
  const result: SystemHealthCheck = {
    database: false,
    blockchain: false,
    smartContract: false,
    api: false
  };

  try {
    // Test API connectivity
    const healthResponse = await api.get('/health');
    result.api = healthResponse.status === 200;

    if (result.api && healthResponse.data) {
      result.database = healthResponse.data.database === 'UP';
      result.blockchain = healthResponse.data.blockchain === 'UP';
      result.smartContract = healthResponse.data.smartContract === 'UP';
    }
  } catch (error) {
    console.error('System health check failed:', error);
  }

  return result;
};

/**
 * Test authentication flow
 */
export const testAuthenticationFlow = async (email: string, password: string): Promise<boolean> => {
  try {
    const response = await api.post('/auth/student/login', {
      loginEmail: email,
      password
    });
    
    return response.status === 200 && response.data.token;
  } catch (error) {
    console.error('Authentication test failed:', error);
    return false;
  }
};

/**
 * Test credential verification flow
 */
export const testVerificationFlow = async (hash: string): Promise<boolean> => {
  try {
    const response = await api.get(`/api/verify/credential/${hash}`);
    return response.status === 200;
  } catch (error) {
    console.error('Verification test failed:', error);
    return false;
  }
};

/**
 * Test wallet service integration
 */
export const testWalletIntegration = async (): Promise<boolean> => {
  try {
    // Check if MetaMask is available
    if (typeof window.ethereum === 'undefined') {
      console.warn('MetaMask not detected');
      return false;
    }

    // Test wallet connection (without actually connecting)
    const accounts = await window.ethereum.request({ 
      method: 'eth_accounts' 
    });
    
    return Array.isArray(accounts);
  } catch (error) {
    console.error('Wallet integration test failed:', error);
    return false;
  }
};

/**
 * Run all integration tests
 */
export const runIntegrationTests = async (): Promise<{
  systemHealth: SystemHealthCheck;
  walletIntegration: boolean;
}> => {
  console.log('Running integration tests...');
  
  const systemHealth = await performSystemHealthCheck();
  const walletIntegration = await testWalletIntegration();
  
  console.log('Integration test results:', {
    systemHealth,
    walletIntegration
  });
  
  return {
    systemHealth,
    walletIntegration
  };
};