import React, { useState, useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Grid,
  Chip,
  Button,
  Alert,
  CircularProgress,
  IconButton,
  Tooltip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
} from '@mui/material';
import {
  School,
  Share,
  Visibility,
  ContentCopy,
  CheckCircle,
  Cancel,
} from '@mui/icons-material';
import { CredentialSummaryResponse, ShareLinkResponse } from '../types';
import studentApi from '../services/studentApi';

interface CredentialListProps {
  onCredentialSelect?: (credential: CredentialSummaryResponse) => void;
}

const CredentialList: React.FC<CredentialListProps> = ({ onCredentialSelect }) => {
  const [credentials, setCredentials] = useState<CredentialSummaryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [shareDialogOpen, setShareDialogOpen] = useState(false);
  const [selectedCredential, setSelectedCredential] = useState<CredentialSummaryResponse | null>(null);
  const [shareLink, setShareLink] = useState<ShareLinkResponse | null>(null);
  const [generatingLink, setGeneratingLink] = useState(false);

  useEffect(() => {
    loadCredentials();
  }, []);

  const loadCredentials = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await studentApi.getCredentials();
      setCredentials(data);
    } catch (error: any) {
      console.error('Error loading credentials:', error);
      setError(error.response?.data?.message || 'Failed to load credentials');
    } finally {
      setLoading(false);
    }
  };

  const handleViewCredential = (credential: CredentialSummaryResponse) => {
    onCredentialSelect?.(credential);
  };

  const handleShareCredential = async (credential: CredentialSummaryResponse) => {
    setSelectedCredential(credential);
    setShareDialogOpen(true);
    setGeneratingLink(true);
    setShareLink(null);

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

  const copyShareLink = async () => {
    if (shareLink) {
      try {
        await navigator.clipboard.writeText(shareLink.shareUrl);
        // You could add a toast notification here
      } catch (error) {
        console.error('Failed to copy link:', error);
      }
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString();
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

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight={200}>
        <CircularProgress />
      </Box>
    );
  }

  if (error) {
    return (
      <Alert severity="error" action={
        <Button color="inherit" size="small" onClick={loadCredentials}>
          Retry
        </Button>
      }>
        {error}
      </Alert>
    );
  }

  if (credentials.length === 0) {
    return (
      <Card>
        <CardContent>
          <Box textAlign="center" py={4}>
            <School sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
            <Typography variant="h6" color="text.secondary" gutterBottom>
              No Credentials Found
            </Typography>
            <Typography variant="body2" color="text.secondary">
              You don't have any academic credentials yet. Credentials will appear here once they are issued by your institution.
            </Typography>
          </Box>
        </CardContent>
      </Card>
    );
  }

  return (
    <Box>
      <Typography variant="h6" gutterBottom>
        My Credentials ({credentials.length})
      </Typography>
      
      <Grid container spacing={3}>
        {credentials.map((credential) => (
          <Grid item xs={12} md={6} lg={4} key={credential.credentialId}>
            <Card>
              <CardContent>
                <Box display="flex" justifyContent="space-between" alignItems="flex-start" mb={2}>
                  <School color="primary" />
                  <Chip
                    icon={getStatusIcon(credential.status)}
                    label={credential.status}
                    color={getStatusColor(credential.status) as any}
                    size="small"
                  />
                </Box>

                <Typography variant="h6" gutterBottom noWrap>
                  {credential.credentialData.degreeProgram}
                </Typography>

                <Typography variant="body2" color="text.secondary" gutterBottom>
                  {credential.credentialData.issuingUniversity.name}
                </Typography>

                <Typography variant="body2" color="text.secondary" gutterBottom>
                  Student: {credential.credentialData.studentName}
                </Typography>

                <Typography variant="body2" color="text.secondary" gutterBottom>
                  Registration ID: {credential.credentialData.officialRegId}
                </Typography>

                {credential.credentialData.specialization && (
                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    Specialization: {credential.credentialData.specialization}
                  </Typography>
                )}

                <Typography variant="body2" color="text.secondary" gutterBottom>
                  Graduation: {formatDate(credential.credentialData.dateOfGraduation)}
                </Typography>

                <Typography variant="body2" color="text.secondary" gutterBottom>
                  Issued: {formatDate(credential.issueDate)}
                </Typography>

                {(credential.credentialData.cgpa || credential.credentialData.percentage) && (
                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    {credential.credentialData.gradingSystem === 'CGPA' 
                      ? `CGPA: ${credential.credentialData.cgpa}/10`
                      : `Percentage: ${credential.credentialData.percentage}%`}
                  </Typography>
                )}

                <Box display="flex" justifyContent="space-between" mt={2}>
                  <Button
                    size="small"
                    startIcon={<Visibility />}
                    onClick={() => handleViewCredential(credential)}
                  >
                    View Details
                  </Button>
                  
                  {credential.status === 'ISSUED' && (
                    <Tooltip title="Generate shareable link">
                      <IconButton
                        size="small"
                        onClick={() => handleShareCredential(credential)}
                      >
                        <Share />
                      </IconButton>
                    </Tooltip>
                  )}
                </Box>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>

      {/* Share Link Dialog */}
      <Dialog open={shareDialogOpen} onClose={() => setShareDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>
          Share Credential
        </DialogTitle>
        <DialogContent>
          {selectedCredential && (
            <Box mb={2}>
              <Typography variant="subtitle1" gutterBottom>
                {selectedCredential.credentialData.degreeProgram}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                {selectedCredential.credentialData.issuingUniversity.name}
              </Typography>
            </Box>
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
                  <IconButton size="small" onClick={copyShareLink}>
                    <ContentCopy />
                  </IconButton>
                </Tooltip>
              </Box>
              <Typography variant="caption" color="text.secondary" mt={1} display="block">
                Anyone with this link can verify your credential without needing to log in.
              </Typography>
            </Box>
          ) : (
            <Alert severity="error">
              Failed to generate share link. Please try again.
            </Alert>
          )}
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

export default CredentialList;