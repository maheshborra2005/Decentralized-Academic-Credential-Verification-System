import api from './api';
import { AuthResponse, UserRole, User } from '../types';

export interface StudentLoginRequest {
  walletAddress: string;
  password: string;
}

export interface StudentRegisterRequest {
  walletAddress: string;
  privateKey: string;
  displayName: string;
  primaryEmail: string;
  password: string;
  phoneNo?: string;
}

export interface OperationalUserLoginRequest {
  email: string;
  password: string;
}

export interface OperationalUserRegisterRequest {
  email: string;
  password: string;
  role: UserRole;
  universityId?: number;
}

export interface MfaVerificationRequest {
  userId: number;
  otpCode: string;
}

export interface MfaGenerateRequest {
  userId: number;
}

class AuthApiService {
  /**
   * Student registration (simplified)
   */
  async registerStudentSimple(request: StudentRegisterRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/student/register-simple', request);
    
    // Transform backend response to frontend format
    const authResponse = response.data;
    if (authResponse.token && authResponse.email && authResponse.userId) {
      // Create a User object for compatibility
      const user: User = {
        id: authResponse.userId,
        email: authResponse.email,
        role: UserRole.STUDENT,
        isActive: true
      };
      
      return {
        ...authResponse,
        user,
        expiresIn: 86400000 // 24 hours
      };
    }
    
    return authResponse;
  }

  /**
   * Student login (simplified)
   */
  async loginStudentSimple(request: StudentLoginRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/student/login-simple', request);
    
    // Transform backend response to frontend format
    const authResponse = response.data;
    if (authResponse.token && authResponse.email && authResponse.userId) {
      // Create a User object for compatibility
      const user: User = {
        id: authResponse.userId,
        email: authResponse.email,
        role: UserRole.STUDENT,
        isActive: true
      };
      
      return {
        ...authResponse,
        user,
        expiresIn: 86400000 // 24 hours
      };
    }
    
    return authResponse;
  }

  /**
   * Student registration (legacy)
   */
  async registerStudent(request: StudentRegisterRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/student/register', request);
    
    // Transform backend response to frontend format
    const authResponse = response.data;
    if (authResponse.token && authResponse.email && authResponse.userId) {
      // Create a User object for compatibility
      const user: User = {
        id: authResponse.userId,
        email: authResponse.email,
        role: UserRole.STUDENT,
        isActive: true
      };
      
      return {
        ...authResponse,
        user,
        expiresIn: 86400000 // 24 hours
      };
    }
    
    return authResponse;
  }

  /**
   * Student login
   */
  async loginStudent(request: StudentLoginRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/student/login', request);
    
    // Transform backend response to frontend format
    const authResponse = response.data;
    if (authResponse.token && authResponse.email && authResponse.userId) {
      // Create a User object for compatibility
      const user: User = {
        id: authResponse.userId,
        email: authResponse.email,
        role: UserRole.STUDENT,
        isActive: true
      };
      
      return {
        ...authResponse,
        user,
        expiresIn: 86400000 // 24 hours
      };
    }
    
    return authResponse;
  }

  /**
   * Operational user registration (admin only)
   */
  async registerOperationalUser(request: OperationalUserRegisterRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/operational/register', request);
    return response.data;
  }

  /**
   * Operational user login
   */
  async loginOperationalUser(request: OperationalUserLoginRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/operational/login', request);
    
    // Transform backend response to frontend format
    const authResponse = response.data;
    if (authResponse.token && authResponse.email && authResponse.userId && authResponse.role) {
      // Create a User object for compatibility
      const userRole = authResponse.role as keyof typeof UserRole;
      const user: User = {
        id: authResponse.userId,
        email: authResponse.email,
        role: UserRole[userRole],
        isActive: true
      };
      
      return {
        ...authResponse,
        user,
        expiresIn: 86400000 // 24 hours
      };
    }
    
    return authResponse;
  }

  /**
   * Generate MFA token for admin users
   */
  async generateMfa(request: MfaGenerateRequest): Promise<{ qrCode: string; secret: string }> {
    const response = await api.post<{ qrCode: string; secret: string }>('/auth/mfa/generate', request);
    return response.data;
  }

  /**
   * Verify MFA token
   */
  async verifyMfa(request: MfaVerificationRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/mfa/verify', request);
    
    // Transform backend response to frontend format
    const authResponse = response.data;
    if (authResponse.token && authResponse.email && authResponse.userId && authResponse.role) {
      // Create a User object for compatibility
      const userRole = authResponse.role as keyof typeof UserRole;
      const user: User = {
        id: authResponse.userId,
        email: authResponse.email,
        role: UserRole[userRole],
        isActive: true
      };
      
      return {
        ...authResponse,
        user,
        expiresIn: 86400000 // 24 hours
      };
    }
    
    return authResponse;
  }

  /**
   * Logout user
   */
  async logout(): Promise<void> {
    await api.post('/auth/logout');
    localStorage.removeItem('authToken');
    localStorage.removeItem('user');
  }

  /**
   * Store authentication data
   */
  storeAuthData(authResponse: AuthResponse): void {
    if (authResponse.token) {
      localStorage.setItem('authToken', authResponse.token);
    }
    if (authResponse.user) {
      localStorage.setItem('user', JSON.stringify(authResponse.user));
    }
  }

  /**
   * Get stored user data
   */
  getStoredUser(): any {
    const userData = localStorage.getItem('user');
    if (!userData || userData === 'undefined' || userData === 'null') {
      return null;
    }
    try {
      return JSON.parse(userData);
    } catch (error) {
      console.warn('Failed to parse stored user data:', error);
      localStorage.removeItem('user'); // Clear corrupted data
      return null;
    }
  }

  /**
   * Check if user is authenticated
   */
  isAuthenticated(): boolean {
    const token = localStorage.getItem('authToken');
    const user = this.getStoredUser();
    return !!(token && user);
  }

  /**
   * Clear authentication data
   */
  clearAuthData(): void {
    localStorage.removeItem('authToken');
    localStorage.removeItem('user');
  }
}

export const authApi = new AuthApiService();
export default authApi;