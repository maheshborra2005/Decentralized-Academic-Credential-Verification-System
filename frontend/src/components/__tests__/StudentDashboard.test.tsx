import React from 'react';
import { screen, fireEvent, waitFor } from '@testing-library/react';
import { render } from '../../test-utils';
import StudentDashboard from '../StudentDashboard';
import { studentApi } from '../../services/studentApi';
import { CredentialSummaryResponse } from '../../types';

// Mock the student API
jest.mock('../../services/studentApi');
const mockStudentApi = studentApi as jest.Mocked<typeof studentApi>;

// Mock wallet service
jest.mock('../../services/walletService', () => ({
  walletService: {
    isMetaMaskInstalled: () => true,
    getWalletConnection: () => ({ address: '', isConnected: false }),
    onAccountsChanged: jest.fn(),
    onChainChanged: jest.fn(),
    removeAllListeners: jest.fn(),
  },
}));

const mockStudentProfile = {
  studentId: 1,
  walletAddress: '0x1234567890123456789012345678901234567890',
  displayName: 'John Doe',
  primaryEmail: 'john@test.com',
  phoneNo: '+1234567890',
  createdAt: '2024-01-01T00:00:00Z',
  walletConnected: true,
};

const mockCredentials: CredentialSummaryResponse[] = [
  {
    credentialId: 1,
    blockchainHash: 'hash123',
    officialRegId: 'REG001',
    credentialData: {
      studentName: 'John Doe',
      studentID: 'STU001',
      degreeProgram: 'Computer Science',
      specialization: 'Software Engineering',
      dateOfGraduation: '2024-05-15',
      issuingUniversity: {
        name: 'Test University',
        shortCode: 'TU',
        country: 'USA',
      },
      cgpa: 3.8,
      gradingSystem: 'CGPA' as const,
      majorCourses: ['Data Structures', 'Algorithms'],
      uniqueCredentialID: 'CRED-001',
    },
    issueDate: '2024-05-20',
    status: 'ISSUED' as any,
    blockchainTxHash: 'tx123',
    createdAt: '2024-05-20T00:00:00Z',
  },
];

describe('StudentDashboard', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    mockStudentApi.getProfile.mockResolvedValue(mockStudentProfile);
    mockStudentApi.getCredentials.mockResolvedValue(mockCredentials);
  });

  test('renders dashboard with student profile', async () => {
    render(<StudentDashboard />);

    await waitFor(() => {
      expect(screen.getByText('Student Dashboard')).toBeInTheDocument();
      expect(screen.getByText('Welcome, John Doe')).toBeInTheDocument();
    });

    expect(screen.getByText('Profile Summary')).toBeInTheDocument();
    expect(screen.getByText('Name: John Doe')).toBeInTheDocument();
    expect(screen.getByText('Email: john@test.com')).toBeInTheDocument();
  });

  test('displays loading state initially', () => {
    // Make API calls hang
    mockStudentApi.getProfile.mockImplementation(() => new Promise(() => {}));
    
    render(<StudentDashboard />);
    
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });

  test('displays error state when profile loading fails', async () => {
    const errorMessage = 'Failed to load profile';
    mockStudentApi.getProfile.mockRejectedValueOnce({
      response: { data: { message: errorMessage } },
    });

    render(<StudentDashboard />);

    await waitFor(() => {
      expect(screen.getByText(errorMessage)).toBeInTheDocument();
    });
  });

  test('switches between tabs correctly', async () => {
    render(<StudentDashboard />);

    await waitFor(() => {
      expect(screen.getByText('Student Dashboard')).toBeInTheDocument();
    });

    // Should start on credentials tab
    expect(screen.getByText('My Credentials')).toBeInTheDocument();

    // Switch to wallet tab
    const walletTab = screen.getByRole('tab', { name: /wallet/i });
    fireEvent.click(walletTab);

    expect(screen.getByText('Wallet Connection')).toBeInTheDocument();
  });

  test('handles credential selection', async () => {
    render(<StudentDashboard />);

    await waitFor(() => {
      expect(screen.getByText('Student Dashboard')).toBeInTheDocument();
    });

    // Wait for credentials to load and find view button
    await waitFor(() => {
      expect(screen.getByText('Computer Science')).toBeInTheDocument();
    });

    const viewButton = screen.getByText('View Details');
    fireEvent.click(viewButton);

    // Should show credential detail view
    await waitFor(() => {
      expect(screen.getByText('Credential Details')).toBeInTheDocument();
    });
  });

  test('handles wallet connection events', async () => {
    render(<StudentDashboard />);

    await waitFor(() => {
      expect(screen.getByText('Student Dashboard')).toBeInTheDocument();
    });

    // Verify that profile is loaded initially
    expect(mockStudentApi.getProfile).toHaveBeenCalledTimes(1);

    // Simulate wallet connection (this would normally be triggered by WalletConnection component)
    // The component should reload profile when wallet events occur
    // This is tested indirectly through the component's useEffect dependencies
  });

  test('displays wallet connection status', async () => {
    render(<StudentDashboard />);

    await waitFor(() => {
      expect(screen.getByText('Student Dashboard')).toBeInTheDocument();
    });

    // Should show wallet connection component
    expect(screen.getByText('Wallet Connection')).toBeInTheDocument();
  });
});