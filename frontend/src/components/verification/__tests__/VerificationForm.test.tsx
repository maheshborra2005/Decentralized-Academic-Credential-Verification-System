import React from 'react';
import { screen, fireEvent, waitFor } from '@testing-library/react';
import { render } from '../../../test-utils';
import VerificationForm from '../VerificationForm';
import { verificationApi } from '../../../services/verificationApi';
import { VerificationResponse } from '../../../types';

// Mock the verification API
jest.mock('../../../services/verificationApi');
const mockVerificationApi = verificationApi as jest.Mocked<typeof verificationApi>;

// Mock QR Scanner component
jest.mock('../QRCodeScanner', () => {
  return function MockQRCodeScanner({ onScan, onClose }: any) {
    return (
      <div>
        <div>QR Scanner Mock</div>
        <button onClick={() => onScan('mock-qr-data')}>Simulate Scan</button>
        <button onClick={onClose}>Close</button>
      </div>
    );
  };
});

const mockVerificationResponse: VerificationResponse = {
  isValid: true,
  status: 'VERIFIED',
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

describe('VerificationForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders verification form with all tabs', () => {
    render(<VerificationForm />);
    
    expect(screen.getByText('Verify Academic Credential')).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /hash verification/i })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /share link/i })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /qr code/i })).toBeInTheDocument();
  });

  test('switches between tabs correctly', () => {
    render(<VerificationForm />);
    
    // Should start on hash verification tab
    expect(screen.getByLabelText(/credential hash/i)).toBeInTheDocument();

    // Switch to share link tab
    fireEvent.click(screen.getByRole('tab', { name: /share link/i }));
    expect(screen.getByLabelText(/share link/i)).toBeInTheDocument();

    // Switch to QR code tab
    fireEvent.click(screen.getByRole('tab', { name: /qr code/i }));
    expect(screen.getByText(/use your device's camera/i)).toBeInTheDocument();
  });

  test('verifies credential by hash successfully', async () => {
    mockVerificationApi.verifyCredential.mockResolvedValueOnce(mockVerificationResponse);
    const mockOnResult = jest.fn();

    render(<VerificationForm onVerificationResult={mockOnResult} />);
    
    const hashInput = screen.getByLabelText(/credential hash/i);
    const verifyButton = screen.getByRole('button', { name: /verify credential/i });

    fireEvent.change(hashInput, { target: { value: 'test-hash-123' } });
    fireEvent.click(verifyButton);

    await waitFor(() => {
      expect(mockVerificationApi.verifyCredential).toHaveBeenCalledWith('test-hash-123');
    });

    expect(mockOnResult).toHaveBeenCalledWith(mockVerificationResponse);
  });

  test('verifies credential by share link successfully', async () => {
    mockVerificationApi.verifyByShareLink.mockResolvedValueOnce(mockVerificationResponse);
    const mockOnResult = jest.fn();

    render(<VerificationForm onVerificationResult={mockOnResult} />);
    
    // Switch to share link tab
    fireEvent.click(screen.getByRole('tab', { name: /share link/i }));

    const linkInput = screen.getByLabelText(/share link/i);
    const verifyButton = screen.getByRole('button', { name: /verify link/i });

    fireEvent.change(linkInput, { target: { value: 'https://example.com/verify/token123' } });
    fireEvent.click(verifyButton);

    await waitFor(() => {
      expect(mockVerificationApi.verifyByShareLink).toHaveBeenCalledWith('token123');
    });

    expect(mockOnResult).toHaveBeenCalledWith(mockVerificationResponse);
  });

  test('handles verification error', async () => {
    const errorMessage = 'Credential not found';
    mockVerificationApi.verifyCredential.mockRejectedValueOnce({
      response: { data: { message: errorMessage } },
    });

    render(<VerificationForm />);
    
    const hashInput = screen.getByLabelText(/credential hash/i);
    const verifyButton = screen.getByRole('button', { name: /verify credential/i });

    fireEvent.change(hashInput, { target: { value: 'invalid-hash' } });
    fireEvent.click(verifyButton);

    await waitFor(() => {
      expect(screen.getByText(errorMessage)).toBeInTheDocument();
    });
  });

  test('validates empty hash input', async () => {
    render(<VerificationForm />);
    
    const verifyButton = screen.getByRole('button', { name: /verify credential/i });
    fireEvent.click(verifyButton);

    await waitFor(() => {
      expect(screen.getByText(/please enter a credential hash/i)).toBeInTheDocument();
    });

    expect(mockVerificationApi.verifyCredential).not.toHaveBeenCalled();
  });

  test('validates empty share link input', async () => {
    render(<VerificationForm />);
    
    // Switch to share link tab
    fireEvent.click(screen.getByRole('tab', { name: /share link/i }));

    const verifyButton = screen.getByRole('button', { name: /verify link/i });
    fireEvent.click(verifyButton);

    await waitFor(() => {
      expect(screen.getByText(/please enter a share link/i)).toBeInTheDocument();
    });

    expect(mockVerificationApi.verifyByShareLink).not.toHaveBeenCalled();
  });

  test('opens QR scanner and handles scan result', async () => {
    mockVerificationApi.verifyByQRCode.mockResolvedValueOnce(mockVerificationResponse);
    const mockOnResult = jest.fn();

    render(<VerificationForm onVerificationResult={mockOnResult} />);
    
    // Switch to QR code tab
    fireEvent.click(screen.getByRole('tab', { name: /qr code/i }));

    // Open scanner
    const openScannerButton = screen.getByText('Open QR Scanner');
    fireEvent.click(openScannerButton);

    expect(screen.getByText('QR Scanner Mock')).toBeInTheDocument();

    // Simulate scan
    const simulateScanButton = screen.getByText('Simulate Scan');
    fireEvent.click(simulateScanButton);

    await waitFor(() => {
      expect(mockVerificationApi.verifyByQRCode).toHaveBeenCalledWith('mock-qr-data');
    });

    expect(mockOnResult).toHaveBeenCalledWith(mockVerificationResponse);
  });

  test('shows loading state during verification', async () => {
    // Create a promise that we can control
    let resolveVerify: (value: VerificationResponse) => void;
    const verifyPromise = new Promise<VerificationResponse>((resolve) => {
      resolveVerify = resolve;
    });
    
    mockVerificationApi.verifyCredential.mockReturnValueOnce(verifyPromise);

    render(<VerificationForm />);
    
    const hashInput = screen.getByLabelText(/credential hash/i);
    const verifyButton = screen.getByRole('button', { name: /verify credential/i });

    fireEvent.change(hashInput, { target: { value: 'test-hash' } });
    fireEvent.click(verifyButton);

    // Should show loading state
    expect(screen.getByText(/verifying/i)).toBeInTheDocument();
    expect(screen.getByRole('progressbar')).toBeInTheDocument();

    // Resolve the promise
    resolveVerify!(mockVerificationResponse);

    await waitFor(() => {
      expect(screen.queryByRole('progressbar')).not.toBeInTheDocument();
    });
  });

  test('paste from clipboard functionality', async () => {
    // Mock clipboard API
    Object.assign(navigator, {
      clipboard: {
        readText: jest.fn().mockResolvedValue('clipboard-hash-123'),
      },
    });

    render(<VerificationForm />);
    
    const pasteButton = screen.getByLabelText(/paste from clipboard/i);
    fireEvent.click(pasteButton);

    await waitFor(() => {
      const hashInput = screen.getByLabelText(/credential hash/i) as HTMLInputElement;
      expect(hashInput.value).toBe('clipboard-hash-123');
    });
  });
});