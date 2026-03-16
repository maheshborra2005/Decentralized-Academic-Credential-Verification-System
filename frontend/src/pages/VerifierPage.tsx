import React from 'react';
import {
  Container,
  Box,
  AppBar,
  Toolbar,
  Typography,
  Button,
} from '@mui/material';
import { Verified, Home } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import VerifierDashboard from '../components/verifier/VerifierDashboard';

const VerifierPage: React.FC = () => {
  const navigate = useNavigate();

  const handleGoHome = () => {
    navigate('/');
  };

  return (
    <Box sx={{ flexGrow: 1 }}>
      <AppBar position="static">
        <Toolbar>
          <Verified sx={{ mr: 2 }} />
          <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
            Verifier Dashboard
          </Typography>
          
          <Button
            color="inherit"
            startIcon={<Home />}
            onClick={handleGoHome}
          >
            Home
          </Button>
        </Toolbar>
      </AppBar>

      <Container maxWidth="xl" sx={{ mt: 4, mb: 4 }}>
        <VerifierDashboard />
      </Container>
    </Box>
  );
};

export default VerifierPage;