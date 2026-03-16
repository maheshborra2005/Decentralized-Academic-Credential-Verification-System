import api from './api';
import { VerificationResponse } from '../types';

class VerificationApiService {
  /**
   * Verify a credential by transaction hash and college code (new method)
   */
  async verifyByTransaction(transactionHash: string, collegeCode: string): Promise<VerificationResponse> {
    const response = await api.get<VerificationResponse>(`/api/verify/transaction/${transactionHash}/university/${collegeCode}`);
    return response.data;
  }

  /**
   * Verify a credential by its blockchain hash
   */
  async verifyCredential(hash: string): Promise<VerificationResponse> {
    const response = await api.get<VerificationResponse>(`/api/verify/credential/${hash}`);
    return response.data;
  }

  /**
   * Verify a credential using a share link token
   */
  async verifyByShareLink(token: string): Promise<VerificationResponse> {
    const response = await api.get<VerificationResponse>(`/api/verify/link/${token}`);
    return response.data;
  }

  /**
   * Verify a credential using QR code data (could be hash or share link)
   */
  async verifyByQRCode(qrData: string): Promise<VerificationResponse> {
    // Determine if QR data is a share link URL or a hash
    if (qrData.includes('/verify/')) {
      // Extract token from share link URL
      const token = qrData.split('/verify/').pop()?.split('?')[0];
      if (token) {
        return this.verifyByShareLink(token);
      }
    }
    
    // Assume it's a hash if not a share link
    return this.verifyCredential(qrData);
  }
}

export const verificationApi = new VerificationApiService();
export default verificationApi;