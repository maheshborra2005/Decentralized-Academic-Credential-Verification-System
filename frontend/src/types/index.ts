// Common types for the application

export interface User {
  id: number;
  email?: string;
  username?: string;
  fullName?: string;
  walletAddress?: string;
  universityShortCode?: string;
  role: UserRole;
  isActive?: boolean;
}

export enum UserRole {
  ADMIN = 'ADMIN',
  ISSUER = 'ISSUER',
  VERIFIER = 'VERIFIER',
  STUDENT = 'STUDENT',
  MASTER_ADMIN = 'MASTER_ADMIN',
  COLLEGE_ADMIN = 'COLLEGE_ADMIN',
  COLLEGE_ISSUER = 'COLLEGE_ISSUER'
}

export interface Student {
  studentId: number;
  walletAddress: string;
  displayName: string;
  primaryEmail: string;
  phoneNo?: string;
  createdAt: string;
}

export interface University {
  universityId: number;
  shortCode: string;
  name: string;
  country?: string;
  address?: string;
  website?: string;
  createdAt: string;
}

export interface Credential {
  credentialId: number;
  studentId: number;
  blockchainHash?: string; // Made optional since it's no longer stored in MySQL
  officialRegId: string;
  credentialData: CredentialData;
  issueDate: string;
  status: CredentialStatus;
  blockchainTxHash?: string; // Made optional in case it's null
  revokedTxHash?: string;
  createdAt: string;
}

export interface CredentialData {
  studentName: string;
  studentID: string;
  officialRegId: string; // Official Registration ID - moved from separate field
  degreeProgram: string;
  specialization?: string;
  dateOfGraduation: string;
  issuingUniversity: UniversityInfo;
  cgpa?: number;
  percentage?: number;
  gradingSystem: 'CGPA' | 'PERCENTAGE';
  majorCourses?: string[];
  uniqueCredentialID: string;
}

export interface UniversityInfo {
  name: string;
  shortCode: string;
  country: string;
}

export enum CredentialStatus {
  ISSUED = 'ISSUED',
  REVOKED = 'REVOKED'
}

export interface AuthResponse {
  token?: string;
  userType?: string; // "STUDENT" or "OPERATIONAL"
  role?: string; // For operational users: "ADMIN", "ISSUER", "VERIFIER"
  email?: string;
  userId?: number;
  message?: string;
  requiresMfa?: boolean;
  user?: User; // For compatibility with existing code
  expiresIn?: number; // For compatibility with existing code
}

export interface VerificationResponse {
  credentialHash?: string;
  status: 'VERIFIED' | 'NOT_VERIFIED' | 'REVOKED' | 'INVALID' | 'ERROR';
  message: string;
  credentialData?: CredentialData;
  issueDate?: string;
  issuerName?: string;
  studentName?: string;
  verificationTimestamp?: string;
  blockchainTxHash?: string;
  isValid: boolean;
}

export interface CredentialSummaryResponse {
  credentialId: number;
  blockchainHash?: string; // Made optional since it's no longer stored in MySQL
  officialRegId: string;
  credentialData: CredentialData;
  issueDate: string;
  status: CredentialStatus;
  blockchainTxHash?: string; // Made optional in case it's null
  revokedTxHash?: string;
  createdAt: string;
}

export interface ShareLinkResponse {
  shareUrl: string;
  token: string;
  expiresAt: string;
  active: boolean;
}