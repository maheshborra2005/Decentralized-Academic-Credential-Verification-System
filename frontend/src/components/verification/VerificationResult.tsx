import React from 'react';
import {
  Box,
  CardContent,
  Typography,
  Grid,
  Chip,
  Alert,
  Button,
  IconButton,
  Tooltip,
  Container,
  Paper,
} from '@mui/material';
import {
  CheckCircle,
  Cancel,
  Warning,
  ArrowBack,
  ContentCopy,
  School,
  Person,
  Grade,
  Business,
  Verified,
  Security,
} from '@mui/icons-material';
import { Fade, Zoom } from '@mui/material';
import { VerificationResponse } from '../../types';

interface VerificationResultProps {
  result: VerificationResponse;
  onBack?: () => void;
}

const VerificationResult: React.FC<VerificationResultProps> = ({ result, onBack }) => {
  const getStatusIcon = () => {
    switch (result.status) {
      case 'VERIFIED':
        return <CheckCircle color="success" sx={{ fontSize: 64 }} />;
      case 'REVOKED':
        return <Cancel color="error" sx={{ fontSize: 64 }} />;
      case 'NOT_VERIFIED':
        return <Warning color="warning" sx={{ fontSize: 64 }} />;
      default:
        return <Warning color="warning" sx={{ fontSize: 64 }} />;
    }
  };

  const getStatusMessage = () => {
    switch (result.status) {
      case 'VERIFIED':
        return 'This credential is valid and verified on the blockchain.';
      case 'REVOKED':
        return 'This credential has been revoked by the issuing institution.';
      case 'NOT_VERIFIED':
        return 'This credential could not be verified. It may be invalid or not found.';
      default:
        return 'Unknown verification status.';
    }
  };

  const copyToClipboard = async (text: string) => {
    try {
      await navigator.clipboard.writeText(text);
      // You could add a toast notification here
    } catch (error) {
      console.error('Failed to copy:', error);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
    });
  };

  return (
    <Box
      sx={{
        minHeight: '100vh',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        py: { xs: 2, md: 4 },
        px: { xs: 1, sm: 2, md: 3 },
      }}
    >
        <Fade in timeout={800}>
          <Container maxWidth="lg" sx={{ px: { xs: 1, sm: 2, md: 3 } }}>
            {/* Header */}
            <Paper
              elevation={0}
              sx={{
                background: 'rgba(255, 255, 255, 0.1)',
                backdropFilter: 'blur(20px)',
                borderRadius: { xs: 2, md: 3 },
                border: '1px solid rgba(255, 255, 255, 0.2)',
                mb: { xs: 2, md: 3 },
                p: { xs: 2, md: 3 },
              }}
            >
              <Box display="flex" alignItems="center" gap={2}>
                {onBack && (
                  <IconButton 
                    onClick={onBack}
                    sx={{
                      color: 'white',
                      '&:hover': {
                        background: 'rgba(255, 255, 255, 0.1)',
                      },
                    }}
                  >
                    <ArrowBack />
                  </IconButton>
                )}
                <Typography 
                  variant="h4"
                  component="h1" 
                  sx={{ 
                    flex: 1,
                    color: 'white',
                    fontWeight: 700,
                    textShadow: '0 2px 4px rgba(0,0,0,0.3)',
                    fontSize: { xs: '1.5rem', md: '2.125rem' },
                  }}
                >
                  Verification Result
                </Typography>
              </Box>
            </Paper>

            {/* Status Card */}
            <Zoom in timeout={1000}>
              <Paper
                elevation={0}
                sx={{
                  background: 'rgba(255, 255, 255, 0.95)',
                  backdropFilter: 'blur(20px)',
                  borderRadius: { xs: 3, md: 4 },
                  border: '1px solid rgba(255, 255, 255, 0.3)',
                  mb: { xs: 3, md: 4 },
                  overflow: 'hidden',
                }}
              >
                <Box
                  sx={{
                    background: result.status === 'VERIFIED' 
                      ? 'linear-gradient(135deg, #4CAF50 0%, #45a049 100%)'
                      : result.status === 'REVOKED'
                      ? 'linear-gradient(135deg, #f44336 0%, #d32f2f 100%)'
                      : 'linear-gradient(135deg, #ff9800 0%, #f57c00 100%)',
                    p: { xs: 3, md: 4 },
                    textAlign: 'center',
                    color: 'white',
                  }}
                >
                  <Zoom in timeout={1200}>
                    <Box>
                      {getStatusIcon()}
                      <Typography 
                        variant="h3"
                        sx={{ 
                          mt: 2, 
                          mb: 1, 
                          fontWeight: 700,
                          fontSize: { xs: '2rem', md: '3rem' },
                        }}
                      >
                        {result.status.replace('_', ' ')}
                      </Typography>
                      <Chip
                        icon={result.status === 'VERIFIED' ? <Verified /> : result.status === 'REVOKED' ? <Cancel /> : <Warning />}
                        label={result.status}
                        sx={{
                          background: 'rgba(255, 255, 255, 0.2)',
                          color: 'white',
                          fontWeight: 600,
                          fontSize: { xs: '0.875rem', md: '1rem' },
                          height: { xs: 36, md: 40 },
                          '& .MuiChip-icon': {
                            color: 'white',
                          },
                        }}
                      />
                      <Typography 
                        variant="h6"
                        sx={{ 
                          mt: 2, 
                          opacity: 0.9,
                          fontSize: { xs: '1rem', md: '1.25rem' },
                        }}
                      >
                        {getStatusMessage()}
                      </Typography>
                    </Box>
                  </Zoom>
                </Box>
              </Paper>
            </Zoom>

            {/* Message */}
            {result.message && (
              <Fade in timeout={1400}>
                <Alert 
                  severity={result.status === 'VERIFIED' ? 'success' : result.status === 'REVOKED' ? 'error' : 'warning'}
                  sx={{ 
                    mb: { xs: 3, md: 4 },
                    borderRadius: { xs: 2, md: 3 },
                    '& .MuiAlert-message': {
                      fontSize: { xs: '1rem', md: '1.1rem' },
                    },
                  }}
                >
                  {result.message}
                </Alert>
              </Fade>
            )}

            {/* Credential Details - Only show if verified and data is available */}
            {result.status === 'VERIFIED' && result.credentialData && (
              <Fade in timeout={1600}>
                <Box>
                  {/* Main Credential Information - Full Width */}
                  <Paper
                    elevation={0}
                    sx={{
                      background: 'rgba(255, 255, 255, 0.95)',
                      backdropFilter: 'blur(20px)',
                      borderRadius: { xs: 3, md: 4 },
                      border: '1px solid rgba(255, 255, 255, 0.3)',
                      overflow: 'hidden',
                      mb: { xs: 3, md: 4 },
                    }}
                  >
                      <Box
                        sx={{
                          background: 'linear-gradient(135deg, #2196F3 0%, #1976D2 100%)',
                          p: { xs: 2, md: 3 },
                          color: 'white',
                        }}
                      >
                        <Box display="flex" alignItems="center" gap={2} flexWrap="wrap">
                          <School sx={{ fontSize: { xs: 36, md: 48 } }} />
                          <Box sx={{ minWidth: 0, flex: 1 }}>
                            <Typography 
                              variant="h5"
                              sx={{ 
                                fontWeight: 700,
                                wordBreak: 'break-word',
                                hyphens: 'auto',
                                fontSize: { xs: '1.25rem', md: '1.5rem' },
                              }}
                            >
                              {result.credentialData.degreeProgram}
                            </Typography>
                            <Typography 
                              variant="h6"
                              sx={{ 
                                opacity: 0.9,
                                wordBreak: 'break-word',
                                hyphens: 'auto',
                                fontSize: { xs: '1rem', md: '1.25rem' },
                              }}
                            >
                              {result.credentialData.issuingUniversity.name}
                            </Typography>
                          </Box>
                        </Box>
                      </Box>

                      <CardContent sx={{ p: { xs: 2, md: 4 } }}>
                        {/* Complete Credential Details Form - Only Non-Empty Fields */}
                        <Typography 
                          variant="h5"
                          gutterBottom 
                          sx={{ 
                            color: 'primary.main',
                            fontWeight: 700,
                            mb: { xs: 3, md: 4 },
                            textAlign: 'center',
                            fontSize: { xs: '1.25rem', md: '1.5rem' },
                          }}
                        >
                          Verified Credential Details
                        </Typography>

                        <Grid container spacing={{ xs: 2, md: 4 }}>
                          {/* Left Column - Student & Academic Info */}
                          <Grid item xs={12} lg={6}>
                            {/* Student Information */}
                            <Box mb={{ xs: 3, md: 4 }}>
                              <Typography 
                                variant="h6"
                                gutterBottom 
                                sx={{ 
                                  display: 'flex', 
                                  alignItems: 'center', 
                                  gap: 1,
                                  color: 'primary.main',
                                  fontWeight: 600,
                                  borderBottom: '2px solid',
                                  borderColor: 'primary.main',
                                  pb: 1,
                                  mb: { xs: 2, md: 3 },
                                  fontSize: { xs: '1rem', md: '1.25rem' },
                                }}
                              >
                                <Person /> Student Information
                              </Typography>
                              <Grid container spacing={{ xs: 2, md: 3 }}>
                                {/* Student Name - Always required */}
                                {result.credentialData.studentName && (
                                  <Grid item xs={12}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Student Name
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500, 
                                      wordBreak: 'break-word',
                                      hyphens: 'auto',
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(33, 150, 243, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(33, 150, 243, 0.2)'
                                    }}>
                                      {result.credentialData.studentName}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* Student ID - Always required */}
                                {result.credentialData.studentID && (
                                  <Grid item xs={12} md={6}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Student ID
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500,
                                      wordBreak: 'break-word',
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(33, 150, 243, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(33, 150, 243, 0.2)'
                                    }}>
                                      {result.credentialData.studentID}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* Registration ID - Always required */}
                                {result.credentialData.officialRegId && (
                                  <Grid item xs={12} md={6}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Registration ID
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500,
                                      wordBreak: 'break-word',
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(33, 150, 243, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(33, 150, 243, 0.2)'
                                    }}>
                                      {result.credentialData.officialRegId}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* Unique Credential ID - Always required */}
                                {result.credentialData.uniqueCredentialID && (
                                  <Grid item xs={12}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Unique Credential ID
                                    </Typography>
                                    <Box display="flex" alignItems="center" gap={1}>
                                      <Typography variant="body1" sx={{ 
                                        fontWeight: 500,
                                        fontFamily: 'monospace',
                                        fontSize: { xs: '0.75rem', md: '0.875rem' },
                                        p: { xs: 1, md: 1.5 },
                                        background: 'rgba(33, 150, 243, 0.05)',
                                        borderRadius: 1,
                                        border: '1px solid rgba(33, 150, 243, 0.2)',
                                        flex: 1,
                                        wordBreak: 'break-all',
                                        overflowWrap: 'anywhere',
                                      }}>
                                        {result.credentialData.uniqueCredentialID}
                                      </Typography>
                                      <Tooltip title="Copy credential ID">
                                        <IconButton 
                                          size="small" 
                                          onClick={() => copyToClipboard(result.credentialData!.uniqueCredentialID)}
                                          sx={{
                                            flexShrink: 0,
                                            '&:hover': {
                                              background: 'rgba(33, 150, 243, 0.1)',
                                            },
                                          }}
                                        >
                                          <ContentCopy fontSize="small" />
                                        </IconButton>
                                      </Tooltip>
                                    </Box>
                                  </Grid>
                                )}
                              </Grid>
                            </Box>

                            {/* Academic Information */}
                            <Box mb={{ xs: 3, md: 4 }}>
                              <Typography 
                                variant="h6"
                                gutterBottom 
                                sx={{ 
                                  display: 'flex', 
                                  alignItems: 'center', 
                                  gap: 1,
                                  color: 'primary.main',
                                  fontWeight: 600,
                                  borderBottom: '2px solid',
                                  borderColor: 'primary.main',
                                  pb: 1,
                                  mb: { xs: 2, md: 3 },
                                  fontSize: { xs: '1rem', md: '1.25rem' },
                                }}
                              >
                                <Grade /> Academic Information
                              </Typography>
                              <Grid container spacing={{ xs: 2, md: 3 }}>
                                {/* Degree Program - Always required */}
                                {result.credentialData.degreeProgram && (
                                  <Grid item xs={12}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Degree Program
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500, 
                                      wordBreak: 'break-word',
                                      hyphens: 'auto',
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(76, 175, 80, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(76, 175, 80, 0.2)'
                                    }}>
                                      {result.credentialData.degreeProgram}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* Specialization - Only if not empty */}
                                {result.credentialData.specialization && result.credentialData.specialization.trim() && (
                                  <Grid item xs={12}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Specialization
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500, 
                                      wordBreak: 'break-word',
                                      hyphens: 'auto',
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(76, 175, 80, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(76, 175, 80, 0.2)'
                                    }}>
                                      {result.credentialData.specialization}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* Date of Graduation - Only if not empty */}
                                {result.credentialData.dateOfGraduation && (
                                  <Grid item xs={12} md={6}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Date of Graduation
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500,
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(76, 175, 80, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(76, 175, 80, 0.2)'
                                    }}>
                                      {formatDate(result.credentialData.dateOfGraduation)}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* Grading System - Only if not empty */}
                                {result.credentialData.gradingSystem && (
                                  <Grid item xs={12} md={6}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Grading System
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500,
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(76, 175, 80, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(76, 175, 80, 0.2)'
                                    }}>
                                      {result.credentialData.gradingSystem}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* CGPA - Only if exists and not null/undefined */}
                                {result.credentialData.cgpa !== null && result.credentialData.cgpa !== undefined && (
                                  <Grid item xs={12} md={6}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      CGPA (out of 10)
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500,
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(255, 152, 0, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(255, 152, 0, 0.2)'
                                    }}>
                                      {result.credentialData.cgpa}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* Percentage - Only if exists and not null/undefined */}
                                {result.credentialData.percentage !== null && result.credentialData.percentage !== undefined && (
                                  <Grid item xs={12} md={6}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Percentage (out of 100)
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500,
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(255, 152, 0, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(255, 152, 0, 0.2)'
                                    }}>
                                      {result.credentialData.percentage}%
                                    </Typography>
                                  </Grid>
                                )}
                              </Grid>
                            </Box>
                          </Grid>

                          {/* Right Column - Institution Info & Major Courses */}
                          <Grid item xs={12} lg={6}>
                            {/* Institution Information */}
                            <Box mb={{ xs: 3, md: 4 }}>
                              <Typography 
                                variant="h6"
                                gutterBottom 
                                sx={{ 
                                  display: 'flex', 
                                  alignItems: 'center', 
                                  gap: 1,
                                  color: 'primary.main',
                                  fontWeight: 600,
                                  borderBottom: '2px solid',
                                  borderColor: 'primary.main',
                                  pb: 1,
                                  mb: { xs: 2, md: 3 },
                                  fontSize: { xs: '1rem', md: '1.25rem' },
                                }}
                              >
                                <Business /> Issuing Institution
                              </Typography>
                              <Grid container spacing={{ xs: 2, md: 3 }}>
                                {/* Institution Name - Only if not empty */}
                                {result.credentialData.issuingUniversity.name && result.credentialData.issuingUniversity.name.trim() && (
                                  <Grid item xs={12}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Institution Name
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500, 
                                      wordBreak: 'break-word',
                                      hyphens: 'auto',
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(63, 81, 181, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(63, 81, 181, 0.2)'
                                    }}>
                                      {result.credentialData.issuingUniversity.name}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* Country - Only if not empty */}
                                {result.credentialData.issuingUniversity.country && result.credentialData.issuingUniversity.country.trim() && (
                                  <Grid item xs={12} md={6}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Country
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500,
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(63, 81, 181, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(63, 81, 181, 0.2)'
                                    }}>
                                      {result.credentialData.issuingUniversity.country}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* University Short Code - Only if not empty */}
                                {result.credentialData.issuingUniversity.shortCode && result.credentialData.issuingUniversity.shortCode.trim() && (
                                  <Grid item xs={12} md={6}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      University Short Code
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500,
                                      fontFamily: 'monospace',
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(63, 81, 181, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(63, 81, 181, 0.2)'
                                    }}>
                                      {result.credentialData.issuingUniversity.shortCode}
                                    </Typography>
                                  </Grid>
                                )}
                                
                                {/* Issue Date - Only if not empty */}
                                {result.issueDate && (
                                  <Grid item xs={12} md={6}>
                                    <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 600, mb: 0.5 }}>
                                      Issue Date
                                    </Typography>
                                    <Typography variant="body1" sx={{ 
                                      fontWeight: 500,
                                      p: { xs: 1, md: 1.5 },
                                      background: 'rgba(63, 81, 181, 0.05)',
                                      borderRadius: 1,
                                      border: '1px solid rgba(63, 81, 181, 0.2)'
                                    }}>
                                      {formatDate(result.issueDate)}
                                    </Typography>
                                  </Grid>
                                )}
                              </Grid>
                            </Box>

                            {/* Major Courses - Only if available and not empty */}
                            {result.credentialData.majorCourses && result.credentialData.majorCourses.length > 0 && (
                              <Box>
                                <Typography 
                                  variant="h6"
                                  gutterBottom 
                                  sx={{ 
                                    color: 'primary.main',
                                    fontWeight: 600,
                                    borderBottom: '2px solid',
                                    borderColor: 'primary.main',
                                    pb: 1,
                                    mb: { xs: 2, md: 3 },
                                    fontSize: { xs: '1rem', md: '1.25rem' },
                                  }}
                                >
                                  Major Courses
                                </Typography>
                                <Box 
                                  sx={{
                                    p: { xs: 1.5, md: 2 },
                                    background: 'rgba(156, 39, 176, 0.05)',
                                    borderRadius: 2,
                                    border: '1px solid rgba(156, 39, 176, 0.2)'
                                  }}
                                >
                                  <Box display="flex" flexWrap="wrap" gap={{ xs: 1, md: 1.5 }}>
                                    {result.credentialData.majorCourses.map((course, index) => (
                                      <Chip 
                                        key={index} 
                                        label={course} 
                                        variant="filled"
                                        size="medium"
                                        sx={{
                                          borderRadius: 2,
                                          fontWeight: 500,
                                          fontSize: { xs: '0.75rem', md: '0.875rem' },
                                          background: 'linear-gradient(135deg, #9C27B0 0%, #7B1FA2 100%)',
                                          color: 'white',
                                          '&:hover': {
                                            background: 'linear-gradient(135deg, #7B1FA2 0%, #6A1B9A 100%)',
                                          }
                                        }}
                                      />
                                    ))}
                                  </Box>
                                </Box>
                              </Box>
                            )}
                          </Grid>
                        </Grid>
                      </CardContent>
                    </Paper>

                    {/* Verification Details - Full Width Below */}
                    <Paper
                      elevation={0}
                      sx={{
                        background: 'rgba(255, 255, 255, 0.95)',
                        backdropFilter: 'blur(20px)',
                        borderRadius: { xs: 3, md: 4 },
                        border: '1px solid rgba(255, 255, 255, 0.3)',
                        overflow: 'hidden',
                      }}
                    >
                      <Box
                        sx={{
                          background: 'linear-gradient(135deg, #4CAF50 0%, #45a049 100%)',
                          p: { xs: 2, md: 3 },
                          color: 'white',
                          textAlign: 'center',
                        }}
                      >
                        <Security sx={{ fontSize: { xs: 36, md: 48 }, mb: 1 }} />
                        <Typography 
                          variant="h6"
                          sx={{ 
                            fontWeight: 700,
                            fontSize: { xs: '1rem', md: '1.25rem' },
                          }}
                        >
                          Verification Details
                        </Typography>
                      </Box>

                      <CardContent sx={{ p: { xs: 2, md: 3 } }}>
                        <Grid container spacing={{ xs: 2, md: 3 }}>
                          <Grid item xs={12} md={4}>
                            <Box mb={{ xs: 2, md: 0 }}>
                              <Typography variant="body2" color="text.secondary" gutterBottom sx={{ fontWeight: 600 }}>
                                Verification Status
                              </Typography>
                              <Chip
                                icon={<CheckCircle />}
                                label="Blockchain Verified"
                                color="success"
                                sx={{
                                  fontWeight: 600,
                                  borderRadius: 2,
                                  fontSize: { xs: '0.75rem', md: '0.875rem' },
                                }}
                              />
                            </Box>
                          </Grid>

                          <Grid item xs={12} md={4}>
                            <Box mb={{ xs: 2, md: 0 }}>
                              <Typography variant="body2" color="text.secondary" gutterBottom sx={{ fontWeight: 600 }}>
                                Verification Time
                              </Typography>
                              <Typography variant="body2" sx={{ fontWeight: 500 }}>
                                {new Date().toLocaleString()}
                              </Typography>
                            </Box>
                          </Grid>

                          <Grid item xs={12} md={4}>
                            <Box mb={{ xs: 2, md: 0 }}>
                              <Typography variant="body2" color="text.secondary" gutterBottom sx={{ fontWeight: 600 }}>
                                Credential ID
                              </Typography>
                              <Box display="flex" alignItems="center" gap={1}>
                                <Typography 
                                  variant="body2" 
                                  fontFamily="monospace"
                                  sx={{
                                    background: 'rgba(0,0,0,0.05)',
                                    p: { xs: 0.75, md: 1 },
                                    borderRadius: 1,
                                    flex: 1,
                                    wordBreak: 'break-all',
                                    overflowWrap: 'anywhere',
                                    fontSize: { xs: '0.65rem', md: '0.75rem' },
                                  }}
                                >
                                  {result.credentialData.uniqueCredentialID.substring(0, 20)}...
                                </Typography>
                                <Tooltip title="Copy credential ID">
                                  <IconButton 
                                    size="small" 
                                    onClick={() => copyToClipboard(result.credentialData!.uniqueCredentialID)}
                                    sx={{
                                      flexShrink: 0,
                                      '&:hover': {
                                        background: 'rgba(0,0,0,0.1)',
                                      },
                                    }}
                                  >
                                    <ContentCopy fontSize="small" />
                                  </IconButton>
                                </Tooltip>
                              </Box>
                            </Box>
                          </Grid>

                          {/* Transaction Hash - Full Width */}
                          {result.blockchainTxHash && (
                            <Grid item xs={12}>
                              <Typography variant="body2" color="text.secondary" gutterBottom sx={{ fontWeight: 600 }}>
                                Transaction Hash
                              </Typography>
                              <Box display="flex" alignItems="center" gap={1}>
                                <Typography 
                                  variant="body2" 
                                  fontFamily="monospace"
                                  sx={{
                                    background: 'rgba(0,0,0,0.05)',
                                    p: { xs: 0.75, md: 1 },
                                    borderRadius: 1,
                                    flex: 1,
                                    wordBreak: 'break-all',
                                    overflowWrap: 'anywhere',
                                    fontSize: { xs: '0.6rem', md: '0.75rem' },
                                  }}
                                >
                                  {result.blockchainTxHash}
                                </Typography>
                                <Tooltip title="Copy transaction hash">
                                  <IconButton 
                                    size="small" 
                                    onClick={() => copyToClipboard(result.blockchainTxHash!)}
                                    sx={{
                                      flexShrink: 0,
                                      '&:hover': {
                                        background: 'rgba(0,0,0,0.1)',
                                      },
                                    }}
                                  >
                                    <ContentCopy fontSize="small" />
                                  </IconButton>
                                </Tooltip>
                              </Box>
                            </Grid>
                          )}

                          {/* Alert - Full Width */}
                          <Grid item xs={12}>
                            <Alert 
                              severity="success" 
                              sx={{ 
                                borderRadius: 2,
                                '& .MuiAlert-message': {
                                  fontWeight: 500,
                                  fontSize: { xs: '0.875rem', md: '1rem' },
                                },
                              }}
                            >
                            </Alert>
                          </Grid>
                        </Grid>
                      </CardContent>
                    </Paper>
                </Box>
              </Fade>
            )}

            {/* Action Buttons */}
            <Fade in timeout={1800}>
              <Box 
                display="flex" 
                justifyContent="center" 
                gap={{ xs: 2, md: 3 }}
                mt={{ xs: 4, md: 6 }}
                flexDirection={{ xs: 'column', sm: 'row' }}
                alignItems="center"
              >
                <Button
                  variant="outlined"
                  size="large"
                  onClick={() => window.location.reload()}
                  sx={{
                    borderRadius: 3,
                    px: { xs: 3, md: 4 },
                    py: { xs: 1.25, md: 1.5 },
                    color: 'white',
                    borderColor: 'rgba(255, 255, 255, 0.5)',
                    background: 'rgba(255, 255, 255, 0.1)',
                    backdropFilter: 'blur(10px)',
                    fontWeight: 600,
                    minWidth: { xs: '200px', sm: 'auto' },
                    '&:hover': {
                      borderColor: 'white',
                      background: 'rgba(255, 255, 255, 0.2)',
                    },
                  }}
                >
                  Verify Another Credential
                </Button>
                {onBack && (
                  <Button 
                    variant="contained" 
                    size="large"
                    onClick={onBack}
                    sx={{
                      borderRadius: 3,
                      px: { xs: 3, md: 4 },
                      py: { xs: 1.25, md: 1.5 },
                      background: 'linear-gradient(135deg, #2196F3 0%, #1976D2 100%)',
                      fontWeight: 600,
                      minWidth: { xs: '200px', sm: 'auto' },
                      boxShadow: '0 8px 32px rgba(33, 150, 243, 0.3)',
                      '&:hover': {
                        background: 'linear-gradient(135deg, #1976D2 0%, #1565C0 100%)',
                        boxShadow: '0 12px 40px rgba(33, 150, 243, 0.4)',
                      },
                    }}
                  >
                    Back to Verification
                  </Button>
                )}
              </Box>
            </Fade>
          </Container>
        </Fade>
      </Box>
  );
};

export default VerificationResult;