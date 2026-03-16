import { verificationApi } from './verificationApi';
import { VerificationResponse } from '../types';

/**
 * Enhanced verification service with comprehensive error handling and validation
 */
class VerificationService {
  
  /**
   * Validate credential hash format
   */
  private validateHash(hash: string): boolean {
    if (!hash || hash.trim().length === 0) {
      throw new Error('Credential hash cannot be empty');
    }
    
    const cleanHash = hash.trim();
    
    // Check if it's a valid SHA-256 hash (64 hexadecimal characters)
    if (cleanHash.length !== 64) {
      throw new Error('Invalid hash length. Expected 64 characters for SHA-256 hash');
    }
    
    if (!/^[a-fA-F0-9]+$/.test(cleanHash)) {
      throw new Error('Invalid hash format. Hash must contain only hexadecimal characters');
    }
    
    return true;
  }
  
  /**
   * Validate share link format
   */
  private validateShareLink(link: string): string {
    if (!link || link.trim().length === 0) {
      throw new Error('Share link cannot be empty');
    }
    
    const cleanLink = link.trim();
    
    // Extract token from various possible formats
    let token = cleanLink;
    
    // Handle full URLs
    if (cleanLink.includes('/verify/')) {
      const parts = cleanLink.split('/verify/');
      if (parts.length > 1) {
        token = parts[1].split('?')[0].split('#')[0]; // Remove query params and fragments
      }
    }
    
    // Handle direct tokens
    if (token.includes('/')) {
      const parts = token.split('/');
      token = parts[parts.length - 1];
    }
    
    if (!token || token.length < 10) {
      throw new Error('Invalid share link format');
    }
    
    return token;
  }
  
  /**
   * Determine the type of input (hash, share link, or QR data)
   */
  private determineInputType(input: string): 'hash' | 'shareLink' | 'qrData' {
    const cleanInput = input.trim();
    
    // Check if it's a URL (share link)
    if (cleanInput.includes('http') || cleanInput.includes('/verify/')) {
      return 'shareLink';
    }
    
    // Check if it's a valid hash format
    if (cleanInput.length === 64 && /^[a-fA-F0-9]+$/.test(cleanInput)) {
      return 'hash';
    }
    
    // Assume it's QR data or share link token
    return 'qrData';
  }
  
  /**
   * Verify credential with automatic input type detection
   */
  async verifyCredential(input: string): Promise<VerificationResponse> {
    if (!input || input.trim().length === 0) {
      throw new Error('Please provide a credential hash, share link, or QR code data');
    }
    
    const inputType = this.determineInputType(input);
    
    try {
      switch (inputType) {
        case 'hash':
          this.validateHash(input);
          return await verificationApi.verifyCredential(input.trim());
          
        case 'shareLink':
          const token = this.validateShareLink(input);
          return await verificationApi.verifyByShareLink(token);
          
        case 'qrData':
          return await verificationApi.verifyByQRCode(input.trim());
          
        default:
          throw new Error('Unable to determine input type');
      }
    } catch (error: any) {
      // Enhanced error handling with user-friendly messages
      if (error.response?.status === 404) {
        throw new Error('Credential not found. Please check the hash or link and try again.');
      } else if (error.response?.status === 410) {
        throw new Error('This credential has been revoked by the issuing institution.');
      } else if (error.response?.status === 400) {
        throw new Error('Invalid credential format. Please check your input and try again.');
      } else if (error.response?.status >= 500) {
        throw new Error('Verification service is temporarily unavailable. Please try again later.');
      } else if (error.message) {
        throw error;
      } else {
        throw new Error('Verification failed. Please check your input and try again.');
      }
    }
  }
  
  /**
   * Verify credential by transaction hash and college code (new method)
   */
  async verifyByTransaction(transactionHash: string, collegeCode: string): Promise<VerificationResponse> {
    if (!transactionHash || transactionHash.trim().length === 0) {
      throw new Error('Transaction hash cannot be empty');
    }
    
    if (!collegeCode || collegeCode.trim().length === 0) {
      throw new Error('College code cannot be empty');
    }
    
    // Validate transaction hash format (should start with 0x and be 66 characters)
    const cleanTxHash = transactionHash.trim();
    if (!cleanTxHash.startsWith('0x') || cleanTxHash.length !== 66) {
      throw new Error('Invalid transaction hash format. Expected format: 0x followed by 64 hex characters');
    }
    
    if (!/^0x[a-fA-F0-9]{64}$/.test(cleanTxHash)) {
      throw new Error('Invalid transaction hash format. Must contain only hexadecimal characters');
    }
    
    return await verificationApi.verifyByTransaction(cleanTxHash, collegeCode.trim().toUpperCase());
  }

  /**
   * Verify credential by share link with validation
   */
  async verifyByShareLink(link: string): Promise<VerificationResponse> {
    const token = this.validateShareLink(link);
    return await verificationApi.verifyByShareLink(token);
  }
  
  /**
   * Verify credential by QR code data
   */
  async verifyByQRCode(qrData: string): Promise<VerificationResponse> {
    if (!qrData || qrData.trim().length === 0) {
      throw new Error('QR code data cannot be empty');
    }
    
    return await verificationApi.verifyByQRCode(qrData.trim());
  }
  
  /**
   * Format verification result for display
   */
  formatVerificationResult(result: VerificationResponse): {
    statusMessage: string;
    statusColor: 'success' | 'error' | 'warning' | 'info';
    isValid: boolean;
  } {
    switch (result.status) {
      case 'VERIFIED':
        return {
          statusMessage: 'Credential is valid and verified on the blockchain',
          statusColor: 'success',
          isValid: true
        };
      case 'REVOKED':
        return {
          statusMessage: 'Credential has been revoked by the issuing institution',
          statusColor: 'error',
          isValid: false
        };
      case 'NOT_VERIFIED':
        return {
          statusMessage: 'Credential not found or could not be verified',
          statusColor: 'warning',
          isValid: false
        };
      case 'INVALID':
        return {
          statusMessage: 'Invalid credential format or data',
          statusColor: 'warning',
          isValid: false
        };
      case 'ERROR':
      default:
        return {
          statusMessage: 'Verification failed due to a system error',
          statusColor: 'error',
          isValid: false
        };
    }
  }
  
  /**
   * Check if browser supports camera for QR scanning
   */
  async checkCameraSupport(): Promise<boolean> {
    try {
      if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        return false;
      }
      
      const devices = await navigator.mediaDevices.enumerateDevices();
      return devices.some(device => device.kind === 'videoinput');
    } catch (error) {
      console.warn('Camera support check failed:', error);
      return false;
    }
  }
  
  /**
   * Generate QR code data URL for a credential or share link
   */
  generateQRCodeData(hash?: string, shareToken?: string): string {
    const baseUrl = window.location.origin;
    
    if (shareToken) {
      return `${baseUrl}/api/verify/link/${shareToken}`;
    } else if (hash) {
      return `${baseUrl}/api/verify/credential/${hash}`;
    } else {
      throw new Error('Either hash or share token is required');
    }
  }
}

export const verificationService = new VerificationService();
export default verificationService;