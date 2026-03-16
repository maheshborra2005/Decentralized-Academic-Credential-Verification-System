import React, { useMemo } from 'react';
import { AppBar, Toolbar, Typography, Button, Box } from '@mui/material';
import { useAuth } from '../contexts/AuthContext';
import AdminDashboard from '../components/admin/AdminDashboard';
import MasterAdminPanel from '../components/admin/MasterAdminPanel';
import CollegeAdminDashboard from '../components/admin/CollegeAdminDashboard';
import CollegeIssuerDashboard from '../components/admin/CollegeIssuerDashboard';

const AdminPage: React.FC = () => {
  const { user, logout } = useAuth();

  const handleLogout = () => {
    logout();
  };

  const dashboardComponent = useMemo(() => {
    switch (user?.role) {
      case 'MASTER_ADMIN':
        return <MasterAdminPanel />;
      case 'COLLEGE_ADMIN':
        return <CollegeAdminDashboard />;
      case 'COLLEGE_ISSUER':
        return <CollegeIssuerDashboard />;
      default:
        return <AdminDashboard />;
    }
  }, [user?.role]);

  const title = useMemo(() => {
    switch (user?.role) {
      case 'MASTER_ADMIN':
        return 'Master Admin Dashboard';
      case 'COLLEGE_ADMIN':
        return `College Admin Dashboard - ${user.universityShortCode}`;
      case 'COLLEGE_ISSUER':
        return `College Issuer Dashboard - ${user.universityShortCode}`;
      default:
        return 'Admin Dashboard';
    }
  }, [user?.role, user?.universityShortCode]);

  return (
    <Box sx={{
      minHeight: '100vh',
      background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
      position: 'relative',
      '&::before': {
        content: '""',
        position: 'absolute',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        background: `
          radial-gradient(circle at 20% 80%, rgba(120, 119, 198, 0.3) 0%, transparent 50%),
          radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.15) 0%, transparent 50%),
          radial-gradient(circle at 40% 40%, rgba(120, 119, 198, 0.2) 0%, transparent 50%)
        `,
        pointerEvents: 'none',
      }
    }}>
      <AppBar 
        position="static" 
        sx={{ 
          background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
          backdropFilter: 'blur(20px)',
          border: '1px solid rgba(255,255,255,0.2)',
          boxShadow: '0 8px 32px rgba(0,0,0,0.1)',
        }}
      >
        <Toolbar>
          <Typography 
            variant="h6" 
            component="div" 
            sx={{ 
              flexGrow: 1,
              color: 'white',
              fontWeight: 600,
              textShadow: '0 2px 4px rgba(0,0,0,0.3)',
            }}
          >
            Academic Credential Verification - {title}
          </Typography>
          <Button 
            color="inherit" 
            onClick={handleLogout}
            sx={{
              color: 'white',
              border: '2px solid rgba(255,255,255,0.3)',
              borderRadius: 2,
              px: 3,
              py: 1,
              fontWeight: 600,
              background: 'linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%)',
              backdropFilter: 'blur(10px)',
              transition: 'all 0.3s ease',
              '&:hover': {
                background: 'linear-gradient(135deg, rgba(255,255,255,0.2) 0%, rgba(255,255,255,0.1) 100%)',
                borderColor: 'rgba(255,255,255,0.5)',
                transform: 'translateY(-2px)',
                boxShadow: '0 8px 25px rgba(0,0,0,0.2)',
              },
              '&:active': {
                transform: 'translateY(0px)',
              }
            }}
          >
            Logout
          </Button>
        </Toolbar>
      </AppBar>

      <Box sx={{ position: 'relative', zIndex: 1 }}>
        {dashboardComponent}
      </Box>
    </Box>
  );
};

export default AdminPage;