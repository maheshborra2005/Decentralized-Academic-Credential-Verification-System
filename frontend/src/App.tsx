import { Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './contexts/AuthContext';
import ProtectedRoute from './components/auth/ProtectedRoute';
import HomePage from './pages/HomePage';
import StudentLoginPage from './pages/StudentLoginPage';
import AdminLoginPage from './pages/AdminLoginPage';
import StudentPage from './pages/StudentPage';
import AdminPage from './pages/AdminPage';
import IssuerPage from './pages/IssuerPage';
import VerificationPage from './pages/VerificationPage';
import VerifierPage from './pages/VerifierPage';
import SystemIntegrationTest from './components/SystemIntegrationTest';
import { UserRole } from './types';

function App() {
  return (
    <AuthProvider>
      <div className="App">
        <Routes>
          {/* Home Route */}
          <Route path="/" element={<HomePage />} />
          
          {/* Public Routes */}
          <Route path="/student-login" element={<StudentLoginPage />} />
          <Route path="/admin-login" element={<AdminLoginPage />} />
          <Route path="/verification" element={<VerificationPage />} />
          <Route path="/verify" element={<VerificationPage />} />
          <Route path="/verifier" element={<VerifierPage />} />
          <Route path="/integration-test" element={<SystemIntegrationTest />} />
          
          {/* Protected Routes */}
          <Route 
            path="/student/*" 
            element={
              <ProtectedRoute requiredRole={UserRole.STUDENT}>
                <StudentPage />
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/admin/*" 
            element={
              <ProtectedRoute allowedRoles={[UserRole.ADMIN, UserRole.MASTER_ADMIN, UserRole.COLLEGE_ADMIN, UserRole.COLLEGE_ISSUER]}>
                <AdminPage />
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/issuer/*" 
            element={
              <ProtectedRoute allowedRoles={[UserRole.ISSUER]}>
                <IssuerPage />
              </ProtectedRoute>
            } 
          />
          
          {/* Catch all route */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </div>
    </AuthProvider>
  );
}

export default App;