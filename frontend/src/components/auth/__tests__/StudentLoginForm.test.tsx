import React from 'react';
import { screen, fireEvent, waitFor } from '@testing-library/react';
import { render } from '../../../test-utils';
import StudentLoginForm from '../StudentLoginForm';
import { authApi } from '../../../services/authApi';
import { UserRole, AuthResponse } from '../../../types';

// Mock the auth API
jest.mock('../../../services/authApi');
const mockAuthApi = authApi as jest.Mocked<typeof authApi>;

// Mock useNavigate
const mockNavigate = jest.fn();
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
}));

describe('StudentLoginForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders login form with required fields', () => {
    render(<StudentLoginForm />);
    
    expect(screen.getByText('Student Login')).toBeInTheDocument();
    expect(screen.getByLabelText(/email/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /login/i })).toBeInTheDocument();
  });

  test('shows validation error for empty fields', async () => {
    render(<StudentLoginForm />);
    
    const loginButton = screen.getByRole('button', { name: /login/i });
    fireEvent.click(loginButton);

    // HTML5 validation should prevent submission
    const emailInput = screen.getByLabelText(/email/i);
    expect(emailInput).toBeRequired();
  });

  test('successful login redirects to student dashboard', async () => {
    const mockResponse = {
      token: 'mock-token',
      user: {
        id: 1,
        email: 'student@test.com',
        role: UserRole.STUDENT,
        isActive: true,
      },
      expiresIn: 3600,
    };

    mockAuthApi.loginStudent.mockResolvedValueOnce(mockResponse);

    render(<StudentLoginForm />);
    
    const emailInput = screen.getByLabelText(/email/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const loginButton = screen.getByRole('button', { name: /login/i });

    fireEvent.change(emailInput, { target: { value: 'student@test.com' } });
    fireEvent.change(passwordInput, { target: { value: 'password123' } });
    fireEvent.click(loginButton);

    await waitFor(() => {
      expect(mockAuthApi.loginStudent).toHaveBeenCalledWith({
        email: 'student@test.com',
        password: 'password123',
      });
    });

    await waitFor(() => {
      expect(mockNavigate).toHaveBeenCalledWith('/student/dashboard');
    });
  });

  test('displays error message on login failure', async () => {
    const errorMessage = 'Invalid credentials';
    mockAuthApi.loginStudent.mockRejectedValueOnce({
      response: { data: { message: errorMessage } },
    });

    render(<StudentLoginForm />);
    
    const emailInput = screen.getByLabelText(/email/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const loginButton = screen.getByRole('button', { name: /login/i });

    fireEvent.change(emailInput, { target: { value: 'student@test.com' } });
    fireEvent.change(passwordInput, { target: { value: 'wrongpassword' } });
    fireEvent.click(loginButton);

    await waitFor(() => {
      expect(screen.getByText(errorMessage)).toBeInTheDocument();
    });
  });

  test('shows loading state during login', async () => {
    // Create a promise that we can control
    let resolveLogin: (value: AuthResponse) => void;
    const loginPromise = new Promise<AuthResponse>((resolve) => {
      resolveLogin = resolve;
    });
    
    mockAuthApi.loginStudent.mockReturnValueOnce(loginPromise);

    render(<StudentLoginForm />);
    
    const emailInput = screen.getByLabelText(/email/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const loginButton = screen.getByRole('button', { name: /login/i });

    fireEvent.change(emailInput, { target: { value: 'student@test.com' } });
    fireEvent.change(passwordInput, { target: { value: 'password123' } });
    fireEvent.click(loginButton);

    // Should show loading state
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
    expect(loginButton).toBeDisabled();

    // Resolve the promise
    resolveLogin!({
      token: 'mock-token',
      user: { id: 1, email: 'student@test.com', role: UserRole.STUDENT, isActive: true },
      expiresIn: 3600,
    });

    await waitFor(() => {
      expect(screen.queryByRole('progressbar')).not.toBeInTheDocument();
    });
  });

  test('calls onSwitchToRegister when register link is clicked', () => {
    const mockSwitchToRegister = jest.fn();
    render(<StudentLoginForm onSwitchToRegister={mockSwitchToRegister} />);
    
    const registerLink = screen.getByText(/register here/i);
    fireEvent.click(registerLink);

    expect(mockSwitchToRegister).toHaveBeenCalled();
  });
});