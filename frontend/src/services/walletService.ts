import { BrowserProvider, JsonRpcSigner } from 'ethers';

declare global {
  interface Window {
    ethereum?: any;
  }
}

export interface WalletConnection {
  address: string;
  isConnected: boolean;
}

export interface WalletAuthMessage {
  walletAddress: string;
  nonce: string;
  message: string;
}

class WalletService {
  private provider: BrowserProvider | null = null;
  private signer: JsonRpcSigner | null = null;
  private connectionPromise: Promise<WalletConnection> | null = null;
  private isConnecting = false;

  /**
   * Check if MetaMask is installed
   */
  isMetaMaskInstalled(): boolean {
    return typeof window !== 'undefined' && typeof window.ethereum !== 'undefined';
  }

  /**
   * Reset connection state - useful for clearing stuck states
   */
  resetConnectionState(): void {
    this.connectionPromise = null;
    this.isConnecting = false;
    this.provider = null;
    this.signer = null;
  }

  /**
   * Connect to MetaMask wallet with improved error handling
   */
  async connectWallet(): Promise<WalletConnection> {
    if (!this.isMetaMaskInstalled()) {
      throw new Error('MetaMask is not installed. Please install MetaMask to continue.');
    }

    // If already connecting, wait for that to complete
    if (this.isConnecting && this.connectionPromise) {
      try {
        return await this.connectionPromise;
      } catch (error) {
        // If the previous connection failed, reset and try again
        this.resetConnectionState();
      }
    }

    // If there's already a connection attempt in progress, return that promise
    if (this.connectionPromise) {
      return this.connectionPromise;
    }

    // Create a new connection promise with timeout
    this.connectionPromise = this.performWalletConnectionWithTimeout();
    this.isConnecting = true;
    
    try {
      const result = await this.connectionPromise;
      return result;
    } catch (error) {
      // Reset state on error
      this.resetConnectionState();
      throw error;
    } finally {
      this.isConnecting = false;
      // Clear the promise after completion (success or failure)
      this.connectionPromise = null;
    }
  }

  /**
   * Perform wallet connection with timeout
   */
  private async performWalletConnectionWithTimeout(): Promise<WalletConnection> {
    const timeoutMs = 30000; // 30 seconds timeout
    
    return Promise.race([
      this.performWalletConnection(),
      new Promise<never>((_, reject) => {
        setTimeout(() => {
          reject(new Error('Connection timeout. Please try again and make sure MetaMask is unlocked.'));
        }, timeoutMs);
      })
    ]);
  }

  /**
   * Internal method to perform the actual wallet connection
   */
  private async performWalletConnection(): Promise<WalletConnection> {
    try {
      // First, check if already connected
      let accounts: string[] = [];
      
      try {
        accounts = await window.ethereum.request({
          method: 'eth_accounts',
        });
      } catch (error: any) {
        console.warn('Error checking existing accounts:', error);
        // Continue to request accounts
      }

      if (accounts.length > 0) {
        // Already connected, just initialize provider and signer
        try {
          this.provider = new BrowserProvider(window.ethereum);
          this.signer = await this.provider.getSigner();
          
          const address = accounts[0];
          
          // Store connection in localStorage for persistence
          localStorage.setItem('walletAddress', address);
          localStorage.setItem('walletConnected', 'true');

          return {
            address,
            isConnected: true,
          };
        } catch (error: any) {
          console.warn('Error initializing provider for existing connection:', error);
          // Fall through to request new connection
        }
      }

      // Request account access
      console.log('Requesting wallet connection...');
      const requestedAccounts = await window.ethereum.request({
        method: 'eth_requestAccounts',
      });

      if (!requestedAccounts || requestedAccounts.length === 0) {
        throw new Error('No accounts found. Please make sure MetaMask is unlocked and has at least one account.');
      }

      // Initialize provider and signer
      this.provider = new BrowserProvider(window.ethereum);
      this.signer = await this.provider.getSigner();

      const address = requestedAccounts[0];
      
      // Store connection in localStorage for persistence
      localStorage.setItem('walletAddress', address);
      localStorage.setItem('walletConnected', 'true');

      console.log('Wallet connected successfully:', address);

      return {
        address,
        isConnected: true,
      };
    } catch (error: any) {
      console.error('Error connecting to wallet:', error);
      
      // Handle specific error cases
      if (error.code === 4001) {
        throw new Error('Connection rejected. Please approve the connection request in MetaMask.');
      }
      
      if (error.code === -32002) {
        throw new Error('Connection request already pending. Please check MetaMask and approve the pending request.');
      }
      
      if (error.message && error.message.includes('already pending')) {
        throw new Error('Connection request already pending. Please check MetaMask and approve the pending request.');
      }
      
      if (error.message && error.message.includes('User rejected')) {
        throw new Error('Connection rejected. Please try again and approve the connection in MetaMask.');
      }

      if (error.message && error.message.includes('unauthorized')) {
        throw new Error('MetaMask is locked. Please unlock MetaMask and try again.');
      }
      
      // Handle other errors
      throw new Error(error.message || 'Failed to connect to wallet. Please make sure MetaMask is installed and unlocked.');
    }
  }

  /**
   * Force clear any pending MetaMask requests
   */
  async clearPendingRequests(): Promise<void> {
    this.resetConnectionState();
    
    if (this.isMetaMaskInstalled()) {
      try {
        // Try to get current accounts to clear any pending state
        await window.ethereum.request({
          method: 'eth_accounts',
        });
      } catch (error) {
        console.warn('Error clearing pending requests:', error);
      }
    }
  }

  /**
   * Sign a message with the connected wallet
   */
  async signMessage(message: string): Promise<string> {
    if (!this.signer) {
      throw new Error('Wallet not connected. Please connect your wallet first.');
    }

    try {
      console.log('Signing message...');
      const signature = await this.signer.signMessage(message);
      console.log('Message signed successfully');
      return signature;
    } catch (error: any) {
      console.error('Error signing message:', error);
      
      if (error.code === 4001) {
        throw new Error('Signature rejected. Please approve the signature request in MetaMask.');
      }
      
      throw new Error(error.message || 'Failed to sign message');
    }
  }

  /**
   * Get nonce for wallet authentication
   */
  async getNonce(walletAddress: string): Promise<WalletAuthMessage> {
    try {
      const response = await fetch(`http://localhost:8081/auth/wallet/nonce?walletAddress=${walletAddress}`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
      });

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}));
        throw new Error(errorData.message || errorData.errorMessage || 'Failed to get nonce');
      }

      const data = await response.json();
      
      if (!data.success && data.errorMessage) {
        throw new Error(data.errorMessage);
      }

      return {
        walletAddress: data.walletAddress,
        nonce: data.nonce,
        message: data.message,
      };
    } catch (error: any) {
      console.error('Error getting nonce:', error);
      throw new Error(error.message || 'Failed to get authentication nonce');
    }
  }

  /**
   * Authenticate with wallet signature
   */
  async authenticateWithWallet(walletAddress: string, signature: string, message: string): Promise<any> {
    try {
      const response = await fetch('http://localhost:8081/auth/wallet/authenticate', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          walletAddress,
          signature,
          message,
        }),
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || 'Authentication failed');
      }

      return data;
    } catch (error: any) {
      console.error('Error authenticating with wallet:', error);
      throw new Error(error.message || 'Wallet authentication failed');
    }
  }

  /**
   * Register student with wallet
   */
  async registerWithWallet(walletAddress: string, displayName: string, primaryEmail: string, phoneNo?: string, universityId?: number): Promise<any> {
    try {
      const response = await fetch('http://localhost:8081/auth/wallet/register', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          walletAddress,
          displayName,
          primaryEmail,
          phoneNo,
          universityId,
        }),
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || 'Registration failed');
      }

      return data;
    } catch (error: any) {
      console.error('Error registering with wallet:', error);
      throw new Error(error.message || 'Wallet registration failed');
    }
  }

  /**
   * Complete wallet authentication flow with retry logic
   */
  async completeWalletAuth(maxRetries: number = 2): Promise<any> {
    let lastError: Error | null = null;
    
    for (let attempt = 1; attempt <= maxRetries; attempt++) {
      try {
        console.log(`Wallet auth attempt ${attempt}/${maxRetries}`);
        
        // Connect wallet
        const connection = await this.connectWallet();
        console.log('Wallet connected, getting nonce...');
        
        // Get nonce
        const authMessage = await this.getNonce(connection.address);
        console.log('Nonce received, requesting signature...');
        
        // Sign message
        const signature = await this.signMessage(authMessage.message);
        console.log('Message signed, authenticating...');
        
        // Authenticate
        const authResult = await this.authenticateWithWallet(
          connection.address,
          signature,
          authMessage.message
        );

        console.log('Authentication successful');
        return {
          ...authResult,
          walletAddress: connection.address,
        };
      } catch (error: any) {
        console.error(`Wallet auth attempt ${attempt} failed:`, error);
        lastError = error;
        
        // Don't retry on user rejection or certain errors
        if (error.message.includes('rejected') || 
            error.message.includes('not registered') ||
            error.code === 4001) {
          throw error;
        }
        
        // Reset state before retry
        if (attempt < maxRetries) {
          console.log('Resetting connection state before retry...');
          this.resetConnectionState();
          // Wait a bit before retry
          await new Promise(resolve => setTimeout(resolve, 1000));
        }
      }
    }
    
    throw lastError || new Error('Wallet authentication failed after multiple attempts');
  }

  /**
   * Disconnect wallet
   */
  disconnectWallet(): void {
    this.resetConnectionState();
    localStorage.removeItem('walletAddress');
    localStorage.removeItem('walletConnected');
    console.log('Wallet disconnected');
  }

  /**
   * Get current wallet connection status
   */
  getWalletConnection(): WalletConnection {
    const address = localStorage.getItem('walletAddress');
    const isConnected = localStorage.getItem('walletConnected') === 'true';

    return {
      address: address || '',
      isConnected: isConnected && !!address,
    };
  }

  /**
   * Check if wallet is currently connected
   */
  async isWalletConnected(): Promise<boolean> {
    if (!this.isMetaMaskInstalled()) {
      return false;
    }

    try {
      const accounts = await window.ethereum.request({
        method: 'eth_accounts',
      });
      
      return accounts.length > 0;
    } catch (error) {
      console.error('Error checking wallet connection:', error);
      return false;
    }
  }

  /**
   * Get current account address
   */
  async getCurrentAccount(): Promise<string | null> {
    if (!this.isMetaMaskInstalled()) {
      return null;
    }

    try {
      const accounts = await window.ethereum.request({
        method: 'eth_accounts',
      });
      return accounts.length > 0 ? accounts[0] : null;
    } catch (error) {
      console.error('Error getting current account:', error);
      return null;
    }
  }

  /**
   * Listen for account changes
   */
  onAccountsChanged(callback: (accounts: string[]) => void): void {
    if (this.isMetaMaskInstalled()) {
      window.ethereum.on('accountsChanged', callback);
    }
  }

  /**
   * Listen for chain changes
   */
  onChainChanged(callback: (chainId: string) => void): void {
    if (this.isMetaMaskInstalled()) {
      window.ethereum.on('chainChanged', callback);
    }
  }

  /**
   * Remove event listeners
   */
  removeAllListeners(): void {
    if (this.isMetaMaskInstalled()) {
      window.ethereum.removeAllListeners('accountsChanged');
      window.ethereum.removeAllListeners('chainChanged');
    }
  }

  /**
   * Get the current provider
   */
  getProvider(): BrowserProvider | null {
    return this.provider;
  }

  /**
   * Get the current signer
   */
  getSigner(): JsonRpcSigner | null {
    return this.signer;
  }

  /**
   * Check MetaMask connection health
   */
  async checkConnectionHealth(): Promise<{ isHealthy: boolean; message: string }> {
    if (!this.isMetaMaskInstalled()) {
      return { isHealthy: false, message: 'MetaMask not installed' };
    }

    try {
      const accounts = await window.ethereum.request({
        method: 'eth_accounts',
      });
      
      if (accounts.length === 0) {
        return { isHealthy: false, message: 'No accounts connected' };
      }

      // Try to get network
      const chainId = await window.ethereum.request({
        method: 'eth_chainId',
      });

      return { 
        isHealthy: true, 
        message: `Connected to chain ${chainId} with ${accounts.length} account(s)` 
      };
    } catch (error: any) {
      return { 
        isHealthy: false, 
        message: `Connection error: ${error.message}` 
      };
    }
  }
}

export const walletService = new WalletService();
export default walletService;