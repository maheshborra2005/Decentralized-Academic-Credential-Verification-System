import React, { useState } from 'react';
import {
  Container,
  Box,
  Typography,
  Button,
} from '@mui/material';
import { ArrowBack as ArrowBackIcon } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import StudentLoginForm from '../components/auth/StudentLoginForm';
import StudentRegisterForm from '../components/auth/StudentRegisterForm';

const StudentLoginPage: React.FC = () => {
  const navigate = useNavigate();
  const [formMode, setFormMode] = useState<'login' | 'register'>('login');

  const switchToRegister = () => {
    setFormMode('register');
  };

  const switchToLogin = () => {
    setFormMode('login');
  };

  return (
    <Box 
      sx={{ 
        minHeight: '100vh',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        display: 'flex',
        flexDirection: 'column',
        p: 3,
        position: 'relative',
        '&::before': {
          content: '""',
          position: 'absolute',
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          background: 'radial-gradient(circle at 20% 80%, rgba(120, 119, 198, 0.3) 0%, transparent 50%), radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.1) 0%, transparent 50%)',
          pointerEvents: 'none',
        }
      }}
    >
      {/* Back Button - Top Left */}
      <Box sx={{ position: 'absolute', top: 20, left: 20, zIndex: 2 }}>
        <Button
          startIcon={<ArrowBackIcon />}
          onClick={() => navigate('/')}
          sx={{
            color: 'white',
            border: '2px solid rgba(255, 255, 255, 0.3)',
            borderRadius: 2,
            px: 3,
            py: 1,
            backgroundColor: 'rgba(255, 255, 255, 0.1)',
            backdropFilter: 'blur(10px)',
            '&:hover': {
              backgroundColor: 'rgba(255, 255, 255, 0.2)',
              borderColor: 'rgba(255, 255, 255, 0.5)',
              transform: 'translateY(-2px)',
            },
            transition: 'all 0.3s ease',
          }}
        >
          Back to Home
        </Button>
      </Box>

      {/* Main Content - Centered */}
      <Box sx={{ 
        display: 'flex', 
        alignItems: 'center', 
        justifyContent: 'center', 
        flex: 1,
        pt: 8 // Add padding top to account for back button
      }}>
        <Container maxWidth="sm" sx={{ position: 'relative', zIndex: 1 }}>
          <Box 
            sx={{ 
              animation: 'fadeInUp 0.8s ease-out',
              '@keyframes fadeInUp': {
                '0%': { opacity: 0, transform: 'translateY(30px)' },
                '100%': { opacity: 1, transform: 'translateY(0)' }
              }
            }}
          >
            <Box 
              sx={{ 
                background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
                backdropFilter: 'blur(20px)',
                border: '1px solid rgba(255,255,255,0.2)',
                borderRadius: 4,
                overflow: 'hidden',
                boxShadow: '0 25px 50px rgba(0,0,0,0.3)',
                p: 4,
              }}
            >
              {/* Title inside the box */}
              <Box sx={{ textAlign: 'center', mb: 4 }}>
                <Typography 
                  variant="h4" 
                  component="h1" 
                  gutterBottom 
                  sx={{ 
                    color: 'white',
                    fontWeight: 700,
                    textShadow: '0 4px 8px rgba(0,0,0,0.3)',
                    mb: 2
                  }}
                >
                  Student Portal
                </Typography>
                
                <Typography 
                  variant="body1" 
                  sx={{ 
                    color: 'rgba(255,255,255,0.9)',
                    fontWeight: 300,
                    textShadow: '0 2px 4px rgba(0,0,0,0.2)',
                    mb: 4
                  }}
                >
                  Access your academic credentials securely
                </Typography>
              </Box>
            {formMode === 'login' ? (
              <StudentLoginForm onSwitchToRegister={switchToRegister} />
            ) : (
              <StudentRegisterForm onSwitchToLogin={switchToLogin} />
            )}
            </Box>
          </Box>
        </Container>
      </Box>
    </Box>
  );
};

export default StudentLoginPage;