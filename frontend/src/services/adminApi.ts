import api from './api';

export interface AdminLoginRequest {
  walletAddress: string;
  password: string;
}

export interface AdminLoginResponse {
  token: string;
  user: {
    id: number;
    username: string;
    fullName: string;
    email: string;
    walletAddress: string;
    universityShortCode?: string;
    role: 'MASTER_ADMIN' | 'COLLEGE_ADMIN' | 'COLLEGE_ISSUER';
  };
}

export interface CreateCollegeAdminRequest {
  username: string;
  password: string;
  fullName: string;
  email: string;
  walletAddress: string;
  privateKey: string;
  universityShortCode: string;
}

export interface CreateCollegeIssuerRequest {
  username: string;
  password: string;
  fullName: string;
  email: string;
  walletAddress: string;
  privateKey: string;
}

export interface CollegeAdmin {
  id: number;
  username: string;
  fullName: string;
  email: string;
  walletAddress: string;
  universityShortCode: string;
  createdAt: string;
  isActive: boolean;
}

export interface CollegeIssuer {
  id: number;
  username: string;
  fullName: string;
  email: string;
  walletAddress: string;
  universityShortCode: string;
  createdAt: string;
  isActive: boolean;
}

export interface University {
  id: number;
  name: string;
  shortCode: string;
  country?: string;
  address?: string;
  website?: string;
  createdAt?: string;
  displayName?: string;
}

export interface CreateUniversityRequest {
  name: string;
  shortCode: string;
  country?: string;
  address?: string;
  website?: string;
}

export interface UpdateUniversityRequest {
  name: string;
  shortCode: string;
  country?: string;
  address?: string;
  website?: string;
}

export const adminApi = {
  // Authentication endpoints
  masterAdminLogin: async (credentials: AdminLoginRequest): Promise<AdminLoginResponse> => {
    const response = await api.post('/api/admin/master/login', credentials);
    return response.data;
  },

  collegeAdminLogin: async (credentials: AdminLoginRequest): Promise<AdminLoginResponse> => {
    const response = await api.post('/api/admin/college/login', credentials);
    return response.data;
  },

  collegeIssuerLogin: async (credentials: AdminLoginRequest): Promise<AdminLoginResponse> => {
    const response = await api.post('/api/admin/issuer/login', credentials);
    return response.data;
  },

  // Master admin endpoints
  createCollegeAdmin: async (adminData: CreateCollegeAdminRequest): Promise<{ message: string; admin: CollegeAdmin }> => {
    const response = await api.post('/api/admin/master/create-college-admin', adminData);
    return response.data;
  },

  getAllCollegeAdmins: async (): Promise<{ admins: CollegeAdmin[] }> => {
    const response = await api.get('/api/admin/master/college-admins');
    return response.data;
  },

  deactivateCollegeAdmin: async (adminId: number): Promise<{ message: string }> => {
    const response = await api.put(`/api/admin/master/deactivate-admin/${adminId}`);
    return response.data;
  },

  // College admin endpoints
  createCollegeIssuer: async (issuerData: CreateCollegeIssuerRequest): Promise<{ message: string; issuer: CollegeIssuer }> => {
    const response = await api.post('/api/admin/college/create-issuer', issuerData);
    return response.data;
  },

  getCollegeIssuers: async (): Promise<{ issuers: CollegeIssuer[] }> => {
    const response = await api.get('/api/admin/college/issuers');
    return response.data;
  },

  deactivateCollegeIssuer: async (issuerId: number): Promise<{ message: string }> => {
    const response = await api.put(`/api/admin/college/deactivate-issuer/${issuerId}`);
    return response.data;
  },

  // Validation endpoints
  validateIssuerAccess: async (universityShortCode: string): Promise<{ canAccess: boolean; universityShortCode: string }> => {
    const response = await api.get(`/api/admin/validate-issuer-access/${universityShortCode}`);
    return response.data;
  },

  // Get universities (for dropdown in admin creation forms)
  getUniversities: async (): Promise<University[]> => {
    const response = await api.get('/api/admin/universities/all');
    return response.data.universities;
  },

  // Search universities by name or short code
  searchUniversities: async (searchTerm: string = ''): Promise<University[]> => {
    const response = await api.get(`/api/admin/universities/search?q=${encodeURIComponent(searchTerm)}`);
    return response.data.universities;
  },

  // University CRUD operations (Master Admin only)
  getAllUniversitiesForManagement: async (): Promise<{ universities: University[] }> => {
    const response = await api.get('/api/admin/master/universities');
    return response.data;
  },

  createUniversity: async (universityData: CreateUniversityRequest): Promise<{ message: string; university: University }> => {
    const response = await api.post('/api/admin/master/universities', universityData);
    return response.data;
  },

  updateUniversity: async (universityId: number, universityData: UpdateUniversityRequest): Promise<{ message: string; university: University }> => {
    const response = await api.put(`/api/admin/master/universities/${universityId}`, universityData);
    return response.data;
  },

  deleteUniversity: async (universityId: number): Promise<{ message: string }> => {
    const response = await api.delete(`/api/admin/master/universities/${universityId}`);
    return response.data;
  },
};