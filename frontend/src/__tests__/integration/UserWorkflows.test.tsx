import React from 'react';
import { screen, fireEvent, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { render } from '../../test-utils';
import App from '../../App';
import { authApi } from '../../services/authApi';
import { studentApi } from '../../services/studentApi';
import { issuerApi } from '../../services/issuerApi';
import { verificationApi } from '../../services/verificationApi';
import { runIntegrationTests } from '../../services/integrationTest';
import { UserRole } from '../../types';

// Mock all APIs
jest.mock('../../services/authApi');
jest.mock('../../services/studentApi');
jest.mock('../../services/issuerApi');
jest.mock('../../services/verificationApi');
jest.mock('../../services/walletService');
jest.mock('../../services/integrationTest');

const mockAuthApi = authApi as jest.Mocked<typeof authApi>;
const mockStudentApi = studentApi as jest.Mocked<typeof studentApi>;
const mockIssuerApi = issuerApi as jest.Mocked<typeof issuerApi>;
const mockVerificationApi = verificationApi as jest.Mocked<typeof verificationApi>;
const mockRunIntegrationTests = runIntegrationTests as jest.MockedFunction<typeof runIntegrationTests>;

// Mock react-router-dom
const mockNavigate = jest.fn();
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
  BrowserRouter: ({ children }: any) => <div>{children}</div>,
}));

describe('User Workflows Integration Tests', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    localStorage.clear();
  });

  describe('System Integration Test Component', () => {
    test('system integration test runs and displays results', async () => {
      const mockResults = {
        systemHealth: {
          database: true,
          blockchain: true,
          smartContract: true,
          api: true,
        },
        walletIntegration: true,
      };

      mockRunIntegrationTests.mockResolvedValueOnce(mockResults);

      render(<App />);

      // Navigate to integration test page
      const systemTestButton = screen.getByText(/System Test/i);
      await userEvent.click(systemTestButton);

      // Should show integration test page
      expect(screen.getByText(/System Integration Test/i)).toBeInTheDocument();

      // Run integration tests
      const runTestsButton = screen.getByText(/Run Integration Tests/i);
      await userEvent.click(runTestsButton);

      // Wait for results
      await waitFor(() => {
        expect(screen.getByText(/Overall System Status/i)).toBeInTheDocument();
      });

      // Verify all systems show as operational
      expect(screen.getByText(/EXCELLENT/i)).toBeInTheDocument();
      expect(screen.getByText(/All systems operational/i)).toBeInTheDocument();
    });

    test('system integration test handles failures gracefully', async () => {
      const mockResults = {
        systemHealth: {
          database: false,
          blockchain: false,
          smartContract: false,
          api: true,
        },
        walletIntegration: false,
      };

      mockRunIntegrationTests.mockResolvedValueOnce(mockResults);

      render(<App />);

      // Navigate to integration test page
      const systemTestButton = screen.getByText(/System Test/i);
      await userEvent.click(systemTestButton);

      // Run integration tests
      const runTestsButton = screen.getByText(/Run Integration Tests/i);
      await userEvent.click(runTestsButton);

      // Wait for results
      await waitFor(() => {
        expect(screen.getByText(/POOR/i)).toBeInTheDocument();
      });

      // Should show recommendations
      expect(screen.getByText(/Database Connection Failed/i)).toBeInTheDocument();
      expect(screen.getByText(/Blockchain Network Unavailable/i)).toBeInTheDocument();
    });
  });

  describe('Complete Student Registration and Login Workflow', () => {
    test('student can complete full registration and login flow', async () => {
      const mockRegisterResponse = {
        token: 'student-token-123',
        user: {
          id: 1,
          email: 'student@test.com',
          role: UserRole.STUDENT,
          isActive: true,
        },
        expiresIn: 3600,
      };

      const mockLoginResponse = {
        token: 'student-login-token-456',
        user: {
          id: 1,
          email: 'student@test.com',
          role: UserRole.STUDENT,
          isActive: true,
        },
        expiresIn: 3600,
      };

      const mockProfile = {
        studentId: 1,
        walletAddress: '',
        displayName: 'John Doe',
        primaryEmail: 'john@test.com',
        createdAt: '2024-01-01T00:00:00Z',
        walletConnected: false,
      };

      mockAuthApi.registerStudent.mockResolvedValueOnce(mockRegisterResponse);
      mockAuthApi.loginStudent.mockResolvedValueOnce(mockLoginResponse);
      mockStudentApi.getProfile.mockResolvedValueOnce(mockProfile);
      mockStudentApi.getCredentials.mockResolvedValueOnce([]);

      render(<App />);

      // Navigate to login page
      const loginButton = screen.getByText(/Student & Staff Login/i);
      await userEvent.click(loginButton);

      // Should show auth page
      await waitFor(() => {
        expect(screen.getByText(/Login/i)).toBeInTheDocument();
      });

      // Switch to registration
      const registerTab = screen.getByText(/Register/i);
      await userEvent.click(registerTab);

      // Fill registration form
      const displayNameInput = screen.getByLabelText(/Display Name/i);
      const primaryEmailInput = screen.getByLabelText(/Primary Email/i);
      const loginEmailInput = screen.getByLabelText(/Login Email/i);
      const passwordInput = screen.getByLabelText(/Password/i);

      await userEvent.type(displayNameInput, 'John Doe');
      await userEvent.type(primaryEmailInput, 'john@test.com');
      await userEvent.type(loginEmailInput, 'student@test.com');
      await userEvent.type(passwordInput, 'password123');

      // Submit registration
      const registerButton = screen.getByRole('button', { name: /Register/i });
      await userEvent.click(registerButton);

      // Verify registration API call
      await waitFor(() => {
        expect(mockAuthApi.registerStudent).toHaveBeenCalledWith({
          displayName: 'John Doe',
          primaryEmail: 'john@test.com',
          loginEmail: 'student@test.com',
          password: 'password123',
        });
      });

      // After successful registration, should redirect to login
      // Now test login flow
      const loginEmailField = screen.getByLabelText(/Email/i);
      const loginPasswordField = screen.getByLabelText(/Password/i);

      await userEvent.clear(loginEmailField);
      await userEvent.clear(loginPasswordField);
      await userEvent.type(loginEmailField, 'student@test.com');
      await userEvent.type(loginPasswordField, 'password123');

      const loginSubmitButton = screen.getByRole('button', { name: /Login/i });
      await userEvent.click(loginSubmitButton);

      // Verify login API call
      await waitFor(() => {
        expect(mockAuthApi.loginStudent).toHaveBeenCalledWith({
          email: 'student@test.com',
          password: 'password123',
        });
      });

      // Should navigate to student dashboard
      await waitFor(() => {
        expect(mockStudentApi.getProfile).toHaveBeenCalled();
        expect(mockStudentApi.getCredentials).toHaveBeenCalled();
      });
    });
  });

  describe('Complete Credential Issuance Workflow', () => {
    test('issuer can complete full credential issuance flow', async () => {
      const mockLoginResponse = {
        token: 'issuer-token-789',
        user: {
          id: 2,
          email: 'issuer@test.com',
          role: UserRole.ISSUER,
          isActive: true,
        },
        expiresIn: 3600,
      };

      const mockIssueResponse = {
        credentialId: 1,
        blockchainHash: 'abc123def456',
        blockchainTxHash: 'tx789xyz',
        message: 'Credential issued successfully',
      };

      mockAuthApi.loginOperationalUser.mockResolvedValueOnce(mockLoginResponse);
      mockIssuerApi.issueCredential.mockResolvedValueOnce(mockIssueResponse);

      render(<App />);

      // Navigate to login and login as issuer
      const loginButton = screen.getByText(/Student & Staff Login/i);
      await userEvent.click(loginButton);

      // Switch to operational user login
      const operationalTab = screen.getByText(/Staff Login/i);
      await userEvent.click(operationalTab);

      // Login as issuer
      const emailInput = screen.getByLabelText(/Email/i);
      const passwordInput = screen.getByLabelText(/Password/i);

      await userEvent.type(emailInput, 'issuer@test.com');
      await userEvent.type(passwordInput, 'password123');

      const loginSubmitButton = screen.getByRole('button', { name: /Login/i });
      await userEvent.click(loginSubmitButton);

      // Should navigate to issuer dashboard
      await waitFor(() => {
        expect(mockAuthApi.loginOperationalUser).toHaveBeenCalled();
      });

      // Navigate to credential issuance form
      const issueCredentialButton = screen.getByText(/Issue New Credential/i);
      await userEvent.click(issueCredentialButton);

      // Fill credential form
      const studentIdInput = screen.getByLabelText(/Student ID/i);
      const regIdInput = screen.getByLabelText(/Registration ID/i);
      const studentNameInput = screen.getByLabelText(/Student Name/i);
      const degreeProgramInput = screen.getByLabelText(/Degree Program/i);

      await userEvent.type(studentIdInput, '1');
      await userEvent.type(regIdInput, 'REG-001');
      await userEvent.type(studentNameInput, 'John Doe');
      await userEvent.type(degreeProgramInput, 'Computer Science');

      // Submit credential issuance
      const issueButton = screen.getByRole('button', { name: /Issue Credential/i });
      await userEvent.click(issueButton);

      // Verify API call
      await waitFor(() => {
        expect(mockIssuerApi.issueCredential).toHaveBeenCalledWith(
          expect.objectContaining({
            studentId: 1,
            officialRegId: 'REG-001',
            credentialData: expect.objectContaining({
              studentName: 'John Doe',
              degreeProgram: 'Computer Science',
            }),
          })
        );
      });

      // Should show success message
      expect(screen.getByText(/Credential issued successfully/i)).toBeInTheDocument();
    });

    test('issuer can upload batch credentials', async () => {
      const mockBatchResponse = {
        batchId: 'batch-123',
        totalCredentials: 3,
        successfulCredentials: 3,
        failedCredentials: 0,
        errors: [],
        message: 'All credentials processed successfully',
      };

      mockIssuerApi.issueBatchCredentials.mockResolvedValueOnce(mockBatchResponse);

      render(<App />);

      // Assume already logged in as issuer
      // Navigate to batch upload
      const batchUploadButton = screen.getByText(/Batch Upload/i);
      await userEvent.click(batchUploadButton);

      // Create mock file
      const csvContent = `studentName,studentID,degreeProgram,dateOfGraduation,uniqueCredentialID
John Doe,STU001,Computer Science,2024-05-15,CRED-001
Jane Smith,STU002,Engineering,2024-05-15,CRED-002
Bob Johnson,STU003,Mathematics,2024-05-15,CRED-003`;

      const file = new File([csvContent], 'credentials.csv', { type: 'text/csv' });

      // Upload file
      const fileInput = screen.getByLabelText(/Upload File/i);
      await userEvent.upload(fileInput, file);

      const uploadButton = screen.getByRole('button', { name: /Upload and Process/i });
      await userEvent.click(uploadButton);

      // Verify API call
      await waitFor(() => {
        expect(mockIssuerApi.issueBatchCredentials).toHaveBeenCalledWith(file);
      });

      // Should show success message
      expect(screen.getByText(/All credentials processed successfully/i)).toBeInTheDocument();
    });
  });

  describe('Complete Credential Verification Workflow', () => {
    test('public user can verify credential by hash', async () => {
      const mockVerificationResponse = {
        isValid: true,
        status: 'VERIFIED' as const,
        credentialData: {
          studentName: 'John Doe',
          studentID: 'STU001',
          degreeProgram: 'Computer Science',
          dateOfGraduation: '2024-05-15',
          issuingUniversity: {
            name: 'Test University',
            shortCode: 'TU',
            country: 'USA',
          },
          cgpa: 3.8,
          gradingSystem: 'CGPA' as const,
          uniqueCredentialID: 'CRED-001',
        },
        message: 'Credential verified successfully',
      };

      mockVerificationApi.verifyCredential.mockResolvedValueOnce(mockVerificationResponse);

      render(<App />);

      // Navigate to verification page
      const verifyButton = screen.getByText(/Verify Credential/i);
      await userEvent.click(verifyButton);

      // Should show verification form
      expect(screen.getByText(/Credential Verification/i)).toBeInTheDocument();

      // Enter credential hash
      const hashInput = screen.getByLabelText(/Credential Hash/i);
      await userEvent.type(hashInput, 'abc123def456789');

      // Submit verification
      const verifySubmitButton = screen.getByRole('button', { name: /Verify/i });
      await userEvent.click(verifySubmitButton);

      // Verify API call
      await waitFor(() => {
        expect(mockVerificationApi.verifyCredential).toHaveBeenCalledWith('abc123def456789');
      });

      // Should show verification result
      expect(screen.getByText(/Credential verified successfully/i)).toBeInTheDocument();
      expect(screen.getByText(/John Doe/i)).toBeInTheDocument();
      expect(screen.getByText(/Computer Science/i)).toBeInTheDocument();
    });

    test('verification handles revoked credentials appropriately', async () => {
      const mockRevokedResponse = {
        isValid: false,
        status: 'REVOKED' as const,
        message: 'This credential has been revoked',
      };

      mockVerificationApi.verifyCredential.mockResolvedValueOnce(mockRevokedResponse);

      render(<App />);

      // Navigate to verification page
      const verifyButton = screen.getByText(/Verify Credential/i);
      await userEvent.click(verifyButton);

      // Enter credential hash
      const hashInput = screen.getByLabelText(/Credential Hash/i);
      await userEvent.type(hashInput, 'revoked123');

      // Submit verification
      const verifySubmitButton = screen.getByRole('button', { name: /Verify/i });
      await userEvent.click(verifySubmitButton);

      // Should show revoked status
      await waitFor(() => {
        expect(screen.getByText(/This credential has been revoked/i)).toBeInTheDocument();
      });
    });
  });

  describe('Student Dashboard Complete Workflow', () => {
    test('student can view credentials and generate share links', async () => {
      const mockCredentials = [
        {
          credentialId: 1,
          blockchainHash: 'hash123',
          officialRegId: 'REG001',
          credentialData: {
            studentName: 'John Doe',
            studentID: 'STU001',
            degreeProgram: 'Computer Science',
            dateOfGraduation: '2024-05-15',
            issuingUniversity: {
              name: 'Test University',
              shortCode: 'TU',
              country: 'USA',
            },
            cgpa: 3.8,
            gradingSystem: 'CGPA' as const,
            uniqueCredentialID: 'CRED-001',
          },
          issueDate: '2024-05-20',
          status: 'ISSUED' as any,
          blockchainTxHash: 'tx123',
          createdAt: '2024-05-20T00:00:00Z',
        },
      ];

      const mockShareLink = {
        shareUrl: 'https://example.com/verify/token123',
        token: 'token123',
        expiresAt: '2024-06-20T00:00:00Z',
        active: true,
      };

      mockStudentApi.getCredentials.mockResolvedValueOnce(mockCredentials);
      mockStudentApi.generateShareLink.mockResolvedValueOnce(mockShareLink);

      render(<App />);

      // Assume already logged in as student
      // Should show student dashboard with credentials
      await waitFor(() => {
        expect(screen.getByText(/My Credentials/i)).toBeInTheDocument();
      });

      // Should display credential
      expect(screen.getByText(/Computer Science/i)).toBeInTheDocument();
      expect(screen.getByText(/CRED-001/i)).toBeInTheDocument();

      // Generate share link
      const shareButton = screen.getByText(/Generate Share Link/i);
      await userEvent.click(shareButton);

      // Verify API call
      await waitFor(() => {
        expect(mockStudentApi.generateShareLink).toHaveBeenCalledWith('hash123');
      });

      // Should show share link
      expect(screen.getByText(/https:\/\/example\.com\/verify\/token123/i)).toBeInTheDocument();
    });

    test('student can connect wallet', async () => {
      const mockWalletResponse = {
        studentId: 1,
        walletAddress: '0x1234567890123456789012345678901234567890',
        displayName: 'John Doe',
        primaryEmail: 'john@test.com',
        createdAt: '2024-01-01T00:00:00Z',
        walletConnected: true,
      };

      mockStudentApi.connectWallet.mockResolvedValueOnce(mockWalletResponse);

      // Mock MetaMask
      Object.defineProperty(window, 'ethereum', {
        value: {
          request: jest.fn().mockResolvedValue(['0x1234567890123456789012345678901234567890']),
          isMetaMask: true,
        },
        writable: true,
      });

      render(<App />);

      // Assume already logged in as student
      // Find and click wallet connection button
      const connectWalletButton = screen.getByText(/Connect Wallet/i);
      await userEvent.click(connectWalletButton);

      // Verify API call
      await waitFor(() => {
        expect(mockStudentApi.connectWallet).toHaveBeenCalledWith({
          walletAddress: '0x1234567890123456789012345678901234567890',
        });
      });

      // Should show connected wallet
      expect(screen.getByText(/0x1234567890123456789012345678901234567890/i)).toBeInTheDocument();
    });
  });

  describe('Error Handling Workflows', () => {
    test('handles authentication errors gracefully', async () => {
      const authError = {
        response: {
          status: 401,
          data: { message: 'Invalid credentials' },
        },
      };

      mockAuthApi.loginStudent.mockRejectedValueOnce(authError);

      render(<App />);

      // Navigate to login
      const loginButton = screen.getByText(/Student & Staff Login/i);
      await userEvent.click(loginButton);

      // Enter invalid credentials
      const emailInput = screen.getByLabelText(/Email/i);
      const passwordInput = screen.getByLabelText(/Password/i);

      await userEvent.type(emailInput, 'invalid@test.com');
      await userEvent.type(passwordInput, 'wrongpassword');

      const loginSubmitButton = screen.getByRole('button', { name: /Login/i });
      await userEvent.click(loginSubmitButton);

      // Should show error message
      await waitFor(() => {
        expect(screen.getByText(/Invalid credentials/i)).toBeInTheDocument();
      });
    });

    test('handles network errors during credential operations', async () => {
      const networkError = new Error('Network error');
      mockStudentApi.getCredentials.mockRejectedValueOnce(networkError);

      render(<App />);

      // Assume logged in as student
      // Should show error when credentials fail to load
      await waitFor(() => {
        expect(screen.getByText(/Failed to load credentials/i)).toBeInTheDocument();
      });
    });

    test('handles blockchain verification failures', async () => {
      const verificationError = {
        response: {
          status: 404,
          data: { message: 'Credential not found on blockchain' },
        },
      };

      mockVerificationApi.verifyCredential.mockRejectedValueOnce(verificationError);

      render(<App />);

      // Navigate to verification
      const verifyButton = screen.getByText(/Verify Credential/i);
      await userEvent.click(verifyButton);

      // Enter hash and submit
      const hashInput = screen.getByLabelText(/Credential Hash/i);
      await userEvent.type(hashInput, 'nonexistent123');

      const verifySubmitButton = screen.getByRole('button', { name: /Verify/i });
      await userEvent.click(verifySubmitButton);

      // Should show error
      await waitFor(() => {
        expect(screen.getByText(/Credential not found on blockchain/i)).toBeInTheDocument();
      });
    });
  });

  describe('Cross-Component Integration', () => {
    test('navigation between components works correctly', async () => {
      render(<App />);

      // Test navigation from home to various pages
      expect(screen.getByText(/Welcome to Academic Credential Verification System/i)).toBeInTheDocument();

      // Navigate to verification
      const verifyButton = screen.getByText(/Verify Credential/i);
      await userEvent.click(verifyButton);
      expect(screen.getByText(/Credential Verification/i)).toBeInTheDocument();

      // Navigate to login
      const loginButton = screen.getByText(/Student & Staff Login/i);
      await userEvent.click(loginButton);
      expect(screen.getByText(/Login/i)).toBeInTheDocument();

      // Navigate to system test
      const systemTestButton = screen.getByText(/System Test/i);
      await userEvent.click(systemTestButton);
      expect(screen.getByText(/System Integration Test/i)).toBeInTheDocument();
    });

    test('authentication context provides proper state management', async () => {
      const mockLoginResponse = {
        token: 'test-token',
        user: {
          id: 1,
          email: 'test@test.com',
          role: UserRole.STUDENT,
          isActive: true,
        },
        expiresIn: 3600,
      };

      mockAuthApi.loginStudent.mockResolvedValueOnce(mockLoginResponse);

      render(<App />);

      // Login should update auth context
      const loginButton = screen.getByText(/Student & Staff Login/i);
      await userEvent.click(loginButton);

      // Fill login form
      const emailInput = screen.getByLabelText(/Email/i);
      const passwordInput = screen.getByLabelText(/Password/i);

      await userEvent.type(emailInput, 'test@test.com');
      await userEvent.type(passwordInput, 'password123');

      const loginSubmitButton = screen.getByRole('button', { name: /Login/i });
      await userEvent.click(loginSubmitButton);

      // Should update authentication state
      await waitFor(() => {
        expect(localStorage.getItem('authToken')).toBe('test-token');
      });
    });
  });
});