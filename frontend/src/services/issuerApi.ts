import api from './api';
import { CredentialSummaryResponse, CredentialData } from '../types';

export interface CredentialRequest {
  studentId?: number; // Legacy field for backward compatibility
  studentWalletAddress?: string; // New primary identifier - wallet address
  officialRegId: string;
  credentialData: CredentialData;
}

export interface CredentialResponse {
  credentialId: number;
  blockchainHash: string;
  blockchainTxHash: string;
  message: string;
}

export interface BatchResponse {
  batchId: string;
  totalCredentials: number;
  successfulCredentials: number;
  failedCredentials: number;
  errors: string[];
  message: string;
}

export interface BatchProgressResponse {
  batchId: string;
  totalCredentials: number;
  processedCredentials: number;
  successfulCredentials: number;
  failedCredentials: number;
  status: 'PROCESSING' | 'COMPLETED' | 'FAILED';
  errors: string[];
}

class IssuerApiService {
  /**
   * Issue a single credential (supports both wallet-based and legacy)
   */
  async issueCredential(request: CredentialRequest): Promise<CredentialResponse> {
    // Extract university short code from the request
    const universityShortCode = request.credentialData.issuingUniversity.shortCode;
    
    const response = await api.post<CredentialResponse>(
      `/api/credentials/issue?universityShortCode=${encodeURIComponent(universityShortCode)}`, 
      request
    );
    return response.data;
  }

  /**
   * Get credentials for a student by wallet address
   */
  async getStudentCredentialsByWallet(walletAddress: string, universityShortCode?: string): Promise<CredentialResponse[]> {
    const params = universityShortCode ? `?universityShortCode=${encodeURIComponent(universityShortCode)}` : '';
    const response = await api.get<CredentialResponse[]>(`/api/credentials/wallet/${walletAddress}${params}`);
    return response.data;
  }

  /**
   * Get credentials for a student by ID (legacy)
   */
  async getStudentCredentials(studentId: number, universityShortCode: string): Promise<CredentialResponse[]> {
    const response = await api.get<CredentialResponse[]>(
      `/api/credentials/student/${studentId}?universityShortCode=${encodeURIComponent(universityShortCode)}`
    );
    return response.data;
  }

  /**
   * Issue credentials in batch from uploaded file
   */
  async issueBatchCredentials(file: File, universityShortCode: string = 'TU'): Promise<BatchResponse> {
    const formData = new FormData();
    formData.append('file', file);

    const response = await api.post<BatchResponse>(
      `/api/credentials/issue-batch?universityShortCode=${encodeURIComponent(universityShortCode)}`, 
      formData, 
      {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      }
    );
    return response.data;
  }

  /**
   * Get batch processing progress
   */
  async getBatchProgress(batchId: string): Promise<BatchProgressResponse> {
    const response = await api.get<BatchProgressResponse>(`/api/credentials/batch/${batchId}/progress`);
    return response.data;
  }

  /**
   * Get all credentials issued by the current issuer with optional date filtering
   * @param fromDate - Optional start date (YYYY-MM-DD format)
   * @param toDate - Optional end date (YYYY-MM-DD format)
   * @param limit - Optional limit (default 50 for recent credentials)
   */
  async getIssuedCredentials(fromDate?: string, toDate?: string, limit: number = 50): Promise<CredentialSummaryResponse[]> {
    const params = new URLSearchParams();
    
    if (fromDate) {
      params.append('fromDate', fromDate);
    }
    if (toDate) {
      params.append('toDate', toDate);
    }
    params.append('limit', limit.toString());
    
    const queryString = params.toString();
    const url = `/api/credentials/issued${queryString ? `?${queryString}` : ''}`;
    
    const response = await api.get<CredentialSummaryResponse[]>(url);
    return response.data;
  }

  /**
   * Search credentials with text query and optional date filtering
   * @param searchQuery - Text to search for
   * @param fromDate - Optional start date
   * @param toDate - Optional end date
   * @param limit - Optional limit
   */
  async searchCredentials(searchQuery: string, fromDate?: string, toDate?: string, limit: number = 100): Promise<CredentialSummaryResponse[]> {
    const params = new URLSearchParams();
    params.append('search', searchQuery);
    
    if (fromDate) {
      params.append('fromDate', fromDate);
    }
    if (toDate) {
      params.append('toDate', toDate);
    }
    params.append('limit', limit.toString());
    
    const response = await api.get<CredentialSummaryResponse[]>(`/api/credentials/search?${params.toString()}`);
    return response.data;
  }

  /**
   * Revoke a credential
   */
  async revokeCredential(credentialId: number): Promise<void> {
    await api.post(`/api/credentials/${credentialId}/revoke`);
  }

  /**
   * Get credential details by ID
   */
  async getCredentialDetail(credentialId: number): Promise<CredentialSummaryResponse> {
    const response = await api.get<CredentialSummaryResponse>(`/api/credentials/${credentialId}`);
    return response.data;
  }
}

export const issuerApi = new IssuerApiService();
export default issuerApi;