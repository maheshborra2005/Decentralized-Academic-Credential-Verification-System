import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Grid,
  Chip,
  Button,
  Divider,
  IconButton,
  Tooltip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Alert,
  CircularProgress,
} from '@mui/material';
import {
  ArrowBack,
  Share,
  ContentCopy,
  CheckCircle,
  Cancel,
  School,
  Person,
  CalendarToday,
  Grade,
  Business,
  Link as LinkIcon,
} from '@mui/icons-material';
import { CredentialSummaryResponse, ShareLinkResponse } from '../types';
import studentApi from '../services/studentApi';

interface CredentialDetailProps {
  credential: CredentialSummaryResponse;
  onBack?: () => void;
}

const CredentialDetail: React.FC<CredentialDetailProps> = ({ credential, onBack }) => {
  const [shareDialogOpen, setShareDialogOpen] = useState(false);
  const [shareLink, setShareLink] = useState<ShareLinkResponse | null>(null);
  const [generatingLink, setGeneratingLink] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleShare = async () => {
    setShareDialogOpen(true);
    setGeneratingLink(true);
    setShareLink(null);
    setError(null);

    try {
      const link = await studentApi.generateShareLink(credential.credentialId);
      setShareLink(link);
    } catch (error: any) {
      console.error('Error generating share link:', error);
      setError(error.response?.data?.message || 'Failed to generate share link');
    } finally {
      setGeneratingLink(false);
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

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'ISSUED':
        return 'success';
      case 'REVOKED':
        return 'error';
      default:
        return 'default';
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'ISSUED':
        return <CheckCircle fontSize="small" />;
      case 'REVOKED':
        return <Cancel fontSize="small" />;
      default:
        return <CheckCircle fontSize="small" />; // Default icon instead of null
    }
  };

  return (
    <Box>
      {/* Header */}
      <Box display="flex" alignItems="center" gap={2} mb={3}>
        {onBack && (
          <IconButton onClick={onBack}>
            <ArrowBack />
          </IconButton>
        )}
        <Typography variant="h5" component="h1" sx={{ flex: 1 }}>
          Credential Details
        </Typography>
        {credential.status === 'ISSUED' && (
          <Button
            variant="outlined"
            startIcon={<Share />}
            onClick={handleShare}
          >
            Share
          </Button>
        )}
      </Box>

      <Grid container spacing={3}>
        {/* Main Credential Information */}
        <Grid item xs={12} md={8}>
          <Card>
            <CardContent>
              <Box display="flex" alignItems="center" gap={2} mb={3}>
                <School color="primary" sx={{ fontSize: 40 }} />
                <Box>
                  <Typography variant="h6">
                    {credential.credentialData.degreeProgram}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {credential.credentialData.issuingUniversity.name}
                  </Typography>
                </Box>
                <Box sx={{ ml: 'auto' }}>
                  <Chip
                    icon={getStatusIcon(credential.status)}
                    label={credential.status}
                    color={getStatusColor(credential.status) as any}
                  />
                </Box>
              </Box>

              <Divider sx={{ mb: 3 }} />

              {/* Student Information */}
              <Box mb={3}>
                <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                  <Person /> Student Information
                </Typography>
                <Grid container spacing={2}>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">
                      Name
                    </Typography>
                    <Typography variant="body1">
                      {credential.credentialData.studentName}
                    </Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">
                      Student ID
                    </Typography>
                    <Typography variant="body1">
                      {credential.credentialData.studentID}
                    </Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">
                      Registration ID
                    </Typography>
                    <Typography variant="body1">
                      {credential.credentialData.officialRegId}
                    </Typography>
                  </Grid>
                </Grid>
              </Box>

              <Divider sx={{ mb: 3 }} />

              {/* Academic Information */}
              <Box mb={3}>
                <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                  <Grade /> Academic Information
                </Typography>
                <Grid container spacing={2}>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">
                      Degree Program
                    </Typography>
                    <Typography variant="body1">
                      {credential.credentialData.degreeProgram}
                    </Typography>
                  </Grid>
                  {credential.credentialData.specialization && (
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">
                        Specialization
                      </Typography>
                      <Typography variant="body1">
                        {credential.credentialData.specialization}
                      </Typography>
                    </Grid>
                  )}
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">
                      Date of Graduation
                    </Typography>
                    <Typography variant="body1">
                      {formatDate(credential.credentialData.dateOfGraduation)}
                    </Typography>
                  </Grid>
                  {(credential.credentialData.cgpa || credential.credentialData.percentage) && (
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">
                        {credential.credentialData.gradingSystem === 'CGPA' ? 'CGPA (out of 10)' : 'Percentage (out of 100)'}
                      </Typography>
                      <Typography variant="body1">
                        {credential.credentialData.gradingSystem === 'CGPA' 
                          ? credential.credentialData.cgpa 
                          : credential.credentialData.percentage + '%'}
                      </Typography>
                    </Grid>
                  )}
                </Grid>
              </Box>

              {/* Major Courses */}
              {credential.credentialData.majorCourses && credential.credentialData.majorCourses.length > 0 && (
                <Box mb={3}>
                  <Divider sx={{ mb: 3 }} />
                  <Typography variant="h6" gutterBottom>
                    Major Courses
                  </Typography>
                  <Box display="flex" flexWrap="wrap" gap={1}>
                    {credential.credentialData.majorCourses.map((course, index) => (
                      <Chip key={index} label={course} variant="outlined" size="small" />
                    ))}
                  </Box>
                </Box>
              )}

              <Divider sx={{ mb: 3 }} />

              {/* Institution Information */}
              <Box>
                <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                  <Business /> Issuing Institution
                </Typography>
                <Grid container spacing={2}>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">
                      Institution Name
                    </Typography>
                    <Typography variant="body1">
                      {credential.credentialData.issuingUniversity.name}
                    </Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">
                      Country
                    </Typography>
                    <Typography variant="body1">
                      {credential.credentialData.issuingUniversity.country}
                    </Typography>
                  </Grid>
                </Grid>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        {/* Technical Information */}
        <Grid item xs={12} md={4}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                <LinkIcon /> Technical Details
              </Typography>

              <Box mb={2}>
                <Typography variant="body2" color="text.secondary" gutterBottom>
                  Credential ID
                </Typography>
                <Box display="flex" alignItems="center" gap={1}>
                  <Typography variant="body2" fontFamily="monospace">
                    {credential.credentialData.uniqueCredentialID}
                  </Typography>
                  <Tooltip title="Copy credential ID">
                    <IconButton size="small" onClick={() => copyToClipboard(credential.credentialData.uniqueCredentialID)}>
                      <ContentCopy fontSize="small" />
                    </IconButton>
                  </Tooltip>
                </Box>
              </Box>

              <Box mb={2}>
                <Typography variant="body2" color="text.secondary" gutterBottom>
                  Blockchain Hash
                </Typography>
                <Box display="flex" alignItems="center" gap={1}>
                  <Typography variant="body2" fontFamily="monospace" sx={{ wordBreak: 'break-all' }}>
                    {credential.blockchainHash ? credential.blockchainHash.slice(0, 16) + '...' : 'Not available'}
                  </Typography>
                  {credential.blockchainHash && (
                    <Tooltip title="Copy full hash">
                      <IconButton size="small" onClick={() => copyToClipboard(credential.blockchainHash!)}>
                        <ContentCopy fontSize="small" />
                      </IconButton>
                    </Tooltip>
                  )}
                </Box>
              </Box>

              <Box mb={2}>
                <Typography variant="body2" color="text.secondary" gutterBottom>
                  Issue Date
                </Typography>
                <Typography variant="body2">
                  {formatDate(credential.issueDate)}
                </Typography>
              </Box>

              <Box mb={2}>
                <Typography variant="body2" color="text.secondary" gutterBottom>
                  Transaction Hash
                </Typography>
                <Box display="flex" alignItems="center" gap={1}>
                  <Typography variant="body2" fontFamily="monospace" sx={{ wordBreak: 'break-all' }}>
                    {credential.blockchainTxHash ? credential.blockchainTxHash.slice(0, 16) + '...' : 'Not available'}
                  </Typography>
                  {credential.blockchainTxHash && (
                    <Tooltip title="Copy transaction hash">
                      <IconButton size="small" onClick={() => copyToClipboard(credential.blockchainTxHash!)}>
                        <ContentCopy fontSize="small" />
                      </IconButton>
                    </Tooltip>
                  )}
                </Box>
              </Box>

              {credential.revokedTxHash && (
                <Box>
                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    Revocation Transaction
                  </Typography>
                  <Box display="flex" alignItems="center" gap={1}>
                    <Typography variant="body2" fontFamily="monospace" sx={{ wordBreak: 'break-all' }}>
                      {credential.revokedTxHash.slice(0, 16)}...
                    </Typography>
                    <Tooltip title="Copy revocation hash">
                      <IconButton size="small" onClick={() => copyToClipboard(credential.revokedTxHash!)}>
                        <ContentCopy fontSize="small" />
                      </IconButton>
                    </Tooltip>
                  </Box>
                </Box>
              )}
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Share Link Dialog */}
      <Dialog open={shareDialogOpen} onClose={() => setShareDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>
          Share Credential
        </DialogTitle>
        <DialogContent>
          <Box mb={2}>
            <Typography variant="subtitle1" gutterBottom>
              {credential.credentialData.degreeProgram}
            </Typography>
            <Typography variant="body2" color="text.secondary">
              {credential.credentialData.issuingUniversity.name}
            </Typography>
          </Box>

          {error && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error}
            </Alert>
          )}

          {generatingLink ? (
            <Box display="flex" alignItems="center" gap={2}>
              <CircularProgress size={20} />
              <Typography>Generating shareable link...</Typography>
            </Box>
          ) : shareLink ? (
            <Box>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                Shareable Link (expires {formatDate(shareLink.expiresAt)}):
              </Typography>
              <Box display="flex" alignItems="center" gap={1} p={2} bgcolor="grey.100" borderRadius={1}>
                <Typography variant="body2" sx={{ wordBreak: 'break-all', flex: 1 }}>
                  {shareLink.shareUrl}
                </Typography>
                <Tooltip title="Copy link">
                  <IconButton size="small" onClick={() => copyToClipboard(shareLink.shareUrl)}>
                    <ContentCopy />
                  </IconButton>
                </Tooltip>
              </Box>
              <Typography variant="caption" color="text.secondary" mt={1} display="block">
                Anyone with this link can verify your credential without needing to log in.
              </Typography>
            </Box>
          ) : null}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setShareDialogOpen(false)}>
            Close
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default CredentialDetail;