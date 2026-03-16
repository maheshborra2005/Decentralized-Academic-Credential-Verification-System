import api from './api';
import { Student, Credential, CredentialSummaryResponse, ShareLinkResponse } from '../types';

export interface StudentWalletRequest {
  walletAddress: string;
}

export interface StudentResponse {
  studentId: number;
  walletAddress: string;
  displayName: string;
  primaryEmail: string;
  phoneNo?: string;
  createdAt: string;
  walletConnected: boolean;
}

class StudentApiService {
  /**
   * Connect wallet address to student profile
   */
  async connectWallet(walletAddress: string): Promise<StudentResponse> {
    const response = await api.post<StudentResponse>('/api/student/wallet/connect', {
      walletAddress,
    });
    return response.data;
  }

  /**
   * Get current student profile
   */
  async getProfile(): Promise<StudentResponse> {
    const response = await api.get<StudentResponse>('/api/student/profile');
    return response.data;
  }

  /**
   * Get all credentials for the authenticated student
   */
  async getCredentials(): Promise<CredentialSummaryResponse[]> {
    const response = await api.get<CredentialSummaryResponse[]>('/api/student/credentials');
    return response.data;
  }

  /**
   * Get detailed credential information by ID
   */
  async getCredentialDetail(credentialId: number): Promise<CredentialSummaryResponse> {
    const response = await api.get<CredentialSummaryResponse>(`/api/student/credentials/${credentialId}`);
    return response.data;
  }

  /**
   * Generate a shareable link for a credential
   */
  async generateShareLink(credentialId: number): Promise<ShareLinkResponse> {
    const response = await api.post<ShareLinkResponse>(`/api/student/credentials/${credentialId}/share`);
    return response.data;
  }
}

export const studentApi = new StudentApiService();
export default studentApi;