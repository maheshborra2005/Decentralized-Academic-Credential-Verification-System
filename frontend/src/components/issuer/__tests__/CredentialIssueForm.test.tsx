import React from 'react';
import { screen, fireEvent, waitFor } from '@testing-library/react';
import { render } from '../../../test-utils';
import CredentialIssueForm from '../CredentialIssueForm';
import { issuerApi, CredentialResponse } from '../../../services/issuerApi';

// Mock the issuer API
jest.mock('../../../services/issuerApi');
const mockIssuerApi = issuerApi as jest.Mocked<typeof issuerApi>;

describe('CredentialIssueForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders form with all required fields', () => {
    render(<CredentialIssueForm />);
    
    expect(screen.getByText('Issue New Credential')).toBeInTheDocument();
    expect(screen.getByLabelText(/student id/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/official registration id/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/student name/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/degree program/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/university name/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /issue credential/i })).toBeInTheDocument();
  });

  test('generates unique credential ID', () => {
    render(<CredentialIssueForm />);
    
    const generateButton = screen.getByText('Generate ID');
    fireEvent.click(generateButton);

    const uniqueIdField = screen.getByLabelText(/unique credential id/i) as HTMLInputElement;
    expect(uniqueIdField.value).toMatch(/^CRED-\d+-[A-Z0-9]+$/);
  });

  test('adds and removes major courses', () => {
    render(<CredentialIssueForm />);
    
    const courseInput = screen.getByLabelText(/add major course/i);
    const addButton = screen.getByText('Add Course');

    // Add a course
    fireEvent.change(courseInput, { target: { value: 'Data Structures' } });
    fireEvent.click(addButton);

    expect(screen.getByText('Data Structures')).toBeInTheDocument();

    // Add another course
    fireEvent.change(courseInput, { target: { value: 'Algorithms' } });
    fireEvent.click(addButton);

    expect(screen.getByText('Algorithms')).toBeInTheDocument();

    // Remove a course (click the X on the chip)
    const deleteButtons = screen.getAllByTestId('CancelIcon');
    fireEvent.click(deleteButtons[0]);

    expect(screen.queryByText('Data Structures')).not.toBeInTheDocument();
    expect(screen.getByText('Algorithms')).toBeInTheDocument();
  });

  test('validates required fields before submission', async () => {
    render(<CredentialIssueForm />);
    
    const submitButton = screen.getByRole('button', { name: /issue credential/i });
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText(/please enter a valid student id/i)).toBeInTheDocument();
    });

    expect(mockIssuerApi.issueCredential).not.toHaveBeenCalled();
  });

  test('successful credential issuance', async () => {
    const mockResponse = {
      credentialId: 1,
      blockchainHash: 'hash123',
      blockchainTxHash: 'tx123',
      message: 'Credential issued successfully',
    };

    mockIssuerApi.issueCredential.mockResolvedValueOnce(mockResponse);

    const mockOnCredentialIssued = jest.fn();
    render(<CredentialIssueForm onCredentialIssued={mockOnCredentialIssued} />);
    
    // Fill in required fields
    fireEvent.change(screen.getByLabelText(/student id/i), { target: { value: '1' } });
    fireEvent.change(screen.getByLabelText(/official registration id/i), { target: { value: 'REG001' } });
    fireEvent.change(screen.getByLabelText(/student name/i), { target: { value: 'John Doe' } });
    fireEvent.change(screen.getByLabelText(/student id \(academic\)/i), { target: { value: 'STU001' } });
    fireEvent.change(screen.getByLabelText(/degree program/i), { target: { value: 'Computer Science' } });
    fireEvent.change(screen.getByLabelText(/date of graduation/i), { target: { value: '2024-05-15' } });
    fireEvent.change(screen.getByLabelText(/university name/i), { target: { value: 'Test University' } });
    fireEvent.change(screen.getByLabelText(/university short code/i), { target: { value: 'TU' } });
    fireEvent.change(screen.getByLabelText(/country/i), { target: { value: 'USA' } });
    
    // Generate unique ID
    fireEvent.click(screen.getByText('Generate ID'));

    const submitButton = screen.getByRole('button', { name: /issue credential/i });
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(mockIssuerApi.issueCredential).toHaveBeenCalledWith(
        expect.objectContaining({
          studentId: 1,
          officialRegId: 'REG001',
          credentialData: expect.objectContaining({
            studentName: 'John Doe',
            degreeProgram: 'Computer Science',
          }),
        })
      );
    });

    await waitFor(() => {
      expect(screen.getByText(/credential issued successfully/i)).toBeInTheDocument();
    });

    expect(mockOnCredentialIssued).toHaveBeenCalledWith(1);
  });

  test('displays error message on issuance failure', async () => {
    const errorMessage = 'Failed to issue credential';
    mockIssuerApi.issueCredential.mockRejectedValueOnce({
      response: { data: { message: errorMessage } },
    });

    render(<CredentialIssueForm />);
    
    // Fill in required fields
    fireEvent.change(screen.getByLabelText(/student id/i), { target: { value: '1' } });
    fireEvent.change(screen.getByLabelText(/official registration id/i), { target: { value: 'REG001' } });
    fireEvent.change(screen.getByLabelText(/student name/i), { target: { value: 'John Doe' } });
    fireEvent.change(screen.getByLabelText(/student id \(academic\)/i), { target: { value: 'STU001' } });
    fireEvent.change(screen.getByLabelText(/degree program/i), { target: { value: 'Computer Science' } });
    fireEvent.change(screen.getByLabelText(/university name/i), { target: { value: 'Test University' } });
    fireEvent.change(screen.getByLabelText(/university short code/i), { target: { value: 'TU' } });
    fireEvent.change(screen.getByLabelText(/country/i), { target: { value: 'USA' } });
    
    // Generate unique ID
    fireEvent.click(screen.getByText('Generate ID'));

    const submitButton = screen.getByRole('button', { name: /issue credential/i });
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText(errorMessage)).toBeInTheDocument();
    });
  });

  test('shows loading state during submission', async () => {
    // Create a promise that we can control
    let resolveIssue: (value: CredentialResponse) => void;
    const issuePromise = new Promise<CredentialResponse>((resolve) => {
      resolveIssue = resolve;
    });
    
    mockIssuerApi.issueCredential.mockReturnValueOnce(issuePromise);

    render(<CredentialIssueForm />);
    
    // Fill in required fields and submit
    fireEvent.change(screen.getByLabelText(/student id/i), { target: { value: '1' } });
    fireEvent.change(screen.getByLabelText(/official registration id/i), { target: { value: 'REG001' } });
    fireEvent.change(screen.getByLabelText(/student name/i), { target: { value: 'John Doe' } });
    fireEvent.change(screen.getByLabelText(/student id \(academic\)/i), { target: { value: 'STU001' } });
    fireEvent.change(screen.getByLabelText(/degree program/i), { target: { value: 'Computer Science' } });
    fireEvent.change(screen.getByLabelText(/university name/i), { target: { value: 'Test University' } });
    fireEvent.change(screen.getByLabelText(/university short code/i), { target: { value: 'TU' } });
    fireEvent.change(screen.getByLabelText(/country/i), { target: { value: 'USA' } });
    
    fireEvent.click(screen.getByText('Generate ID'));
    fireEvent.click(screen.getByRole('button', { name: /issue credential/i }));

    // Should show loading state
    expect(screen.getByText(/issuing credential/i)).toBeInTheDocument();
    expect(screen.getByRole('progressbar')).toBeInTheDocument();

    // Resolve the promise
    resolveIssue!({
      credentialId: 1,
      blockchainHash: 'hash123',
      blockchainTxHash: 'tx123',
      message: 'Success',
    });

    await waitFor(() => {
      expect(screen.queryByRole('progressbar')).not.toBeInTheDocument();
    });
  });
});