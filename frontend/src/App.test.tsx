import React from 'react';
import { render, screen } from '@testing-library/react';
import '@testing-library/jest-dom';
import { BrowserRouter } from 'react-router-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import App from './App';

const theme = createTheme();

const renderWithProviders = (component: React.ReactElement) => {
  return render(
    <BrowserRouter>
      <ThemeProvider theme={theme}>
        {component}
      </ThemeProvider>
    </BrowserRouter>
  );
};

test('renders welcome message', () => {
  renderWithProviders(<App />);
  const welcomeElement = screen.getByText(/Welcome to Academic Credential Verification System/i);
  expect(welcomeElement).toBeInTheDocument();
});

test('renders app bar with title', () => {
  renderWithProviders(<App />);
  const titleElements = screen.getAllByText(/Academic Credential Verification System/i);
  expect(titleElements.length).toBeGreaterThan(0);
});