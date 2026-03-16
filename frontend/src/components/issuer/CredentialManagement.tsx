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
  TextField,
  InputAdornment,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  TablePagination,
} from '@mui/material';
import {
  School,
  Visibility,
  Block,
  Search,
  CheckCircle,
  Cancel,
  FilterList,
} from '@mui/icons-material';
import { CredentialSummaryResponse } from '../../types';
import { issuerApi } from '../../services/issuerApi';

interface CredentialManagementProps {
  onCredentialSelect?: (credential: CredentialSummaryResponse) => void;
}

const CredentialManagement: React.FC<CredentialManagementProps> = ({ onCredentialSelect }) => {
  const [credentials, setCredentials] = useState<CredentialSummaryResponse[]>([]);
  const [filteredCredentials, setFilteredCredentials] = useState<CredentialSummaryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState<'ALL' | 'ISSUED' | 'REVOKED'>('ALL');
  const [revokeDialogOpen, setRevokeDialogOpen] = useState(false);
  const [selectedCredential, setSelectedCredential] = useState<CredentialSummaryResponse | null>(null);
  const [revoking, setRevoking] = useState(false);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);

  useEffect(() => {
    loadCredentials();
  }, []);

  useEffect(() => {
    filterCredentials();
  }, [credentials, searchTerm, statusFilter]);

  const loadCredentials = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await issuerApi.getIssuedCredentials();
      setCredentials(data);
    } catch (error: any) {
      console.error('Error loading credentials:', error);
      setError(error.response?.data?.message || 'Failed to load credentials');
    } finally {
      setLoading(false);
    }
  };

  const filterCredentials = () => {
    let filtered = credentials;

    // Apply search filter
    if (searchTerm) {
      filtered = filtered.filter(credential =>
        credential.credentialData.studentName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        credential.credentialData.degreeProgram.toLowerCase().includes(searchTerm.toLowerCase()) ||
        credential.credentialData.studentID.toLowerCase().includes(searchTerm.toLowerCase()) ||
        credential.officialRegId.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }

    // Apply status filter
    if (statusFilter !== 'ALL') {
      filtered = filtered.filter(credential => credential.status === statusFilter);
    }

    setFilteredCredentials(filtered);
    setPage(0); // Reset to first page when filtering
  };

  const handleViewCredential = (credential: CredentialSummaryResponse) => {
    onCredentialSelect?.(credential);
  };

  const handleRevokeClick = (credential: CredentialSummaryResponse) => {
    setSelectedCredential(credential);
    setRevokeDialogOpen(true);
  };

  const handleRevokeConfirm = async () => {
    if (!selectedCredential) return;

    setRevoking(true);
    try {
      await issuerApi.revokeCredential(selectedCredential.credentialId);
      
      // Update the credential in the list
      setCredentials(prev =>
        prev.map(cred =>
          cred.credentialId === selectedCredential.credentialId
            ? { ...cred, status: 'REVOKED' as any }
            : cred
        )
      );
      
      setRevokeDialogOpen(false);
      setSelectedCredential(null);
    } catch (error: any) {
      setError(error.response?.data?.message || 'Failed to revoke credential');
    } finally {
      setRevoking(false);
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

  const handleChangePage = (_event: unknown, newPage: number) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event: React.ChangeEvent<HTMLInputElement>) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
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

  const paginatedCredentials = filteredCredentials.slice(
    page * rowsPerPage,
    page * rowsPerPage + rowsPerPage
  );

  return (
    <Box>
      <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
        <School /> Credential Management
      </Typography>

      {/* Summary Cards */}
      <Grid container spacing={2} sx={{ mb: 3 }}>
        <Grid item xs={12} sm={4}>
          <Card>
            <CardContent>
              <Typography variant="h4" color="primary">
                {credentials.length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Total Credentials
              </Typography>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Card>
            <CardContent>
              <Typography variant="h4" color="success.main">
                {credentials.filter(c => c.status === 'ISSUED').length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Active Credentials
              </Typography>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Card>
            <CardContent>
              <Typography variant="h4" color="error.main">
                {credentials.filter(c => c.status === 'REVOKED').length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Revoked Credentials
              </Typography>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Filters */}
      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Grid container spacing={2} alignItems="center">
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                placeholder="Search by student name, degree, student ID, or registration ID..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                InputProps={{
                  startAdornment: (
                    <InputAdornment position="start">
                      <Search />
                    </InputAdornment>
                  ),
                }}
              />
            </Grid>
            <Grid item xs={12} sm={3}>
              <TextField
                fullWidth
                select
                label="Status Filter"
                value={statusFilter}
                onChange={(e) => setStatusFilter(e.target.value as any)}
                SelectProps={{
                  native: true,
                }}
                InputProps={{
                  startAdornment: (
                    <InputAdornment position="start">
                      <FilterList />
                    </InputAdornment>
                  ),
                }}
              >
                <option value="ALL">All Statuses</option>
                <option value="ISSUED">Issued</option>
                <option value="REVOKED">Revoked</option>
              </TextField>
            </Grid>
            <Grid item xs={12} sm={3}>
              <Typography variant="body2" color="text.secondary">
                Showing {filteredCredentials.length} of {credentials.length} credentials
              </Typography>
            </Grid>
          </Grid>
        </CardContent>
      </Card>

      {/* Credentials Table */}
      <Card>
        <TableContainer component={Paper}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Student</TableCell>
                <TableCell>Degree Program</TableCell>
                <TableCell>University</TableCell>
                <TableCell>Issue Date</TableCell>
                <TableCell>Status</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {paginatedCredentials.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={6} align="center">
                    <Box py={4}>
                      <School sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
                      <Typography variant="h6" color="text.secondary" gutterBottom>
                        No Credentials Found
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        {searchTerm || statusFilter !== 'ALL' 
                          ? 'No credentials match your current filters.'
                          : 'You haven\'t issued any credentials yet.'
                        }
                      </Typography>
                    </Box>
                  </TableCell>
                </TableRow>
              ) : (
                paginatedCredentials.map((credential) => (
                  <TableRow key={credential.credentialId} hover>
                    <TableCell>
                      <Box>
                        <Typography variant="body2" fontWeight="medium">
                          {credential.credentialData.studentName}
                        </Typography>
                        <Typography variant="caption" color="text.secondary">
                          ID: {credential.credentialData.studentID}
                        </Typography>
                      </Box>
                    </TableCell>
                    <TableCell>
                      <Box>
                        <Typography variant="body2">
                          {credential.credentialData.degreeProgram}
                        </Typography>
                        {credential.credentialData.specialization && (
                          <Typography variant="caption" color="text.secondary">
                            {credential.credentialData.specialization}
                          </Typography>
                        )}
                      </Box>
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2">
                        {credential.credentialData.issuingUniversity?.name || 'Unknown University'}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2">
                        {formatDate(credential.issueDate)}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Chip
                        icon={getStatusIcon(credential.status)}
                        label={credential.status}
                        color={getStatusColor(credential.status) as any}
                        size="small"
                      />
                    </TableCell>
                    <TableCell align="right">
                      <Box display="flex" gap={1} justifyContent="flex-end">
                        <Tooltip title="View Details">
                          <IconButton
                            size="small"
                            onClick={() => handleViewCredential(credential)}
                          >
                            <Visibility />
                          </IconButton>
                        </Tooltip>
                        
                        {credential.status === 'ISSUED' && (
                          <Tooltip title="Revoke Credential">
                            <IconButton
                              size="small"
                              color="error"
                              onClick={() => handleRevokeClick(credential)}
                            >
                              <Block />
                            </IconButton>
                          </Tooltip>
                        )}
                      </Box>
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </TableContainer>
        
        <TablePagination
          rowsPerPageOptions={[5, 10, 25, 50]}
          component="div"
          count={filteredCredentials.length}
          rowsPerPage={rowsPerPage}
          page={page}
          onPageChange={handleChangePage}
          onRowsPerPageChange={handleChangeRowsPerPage}
        />
      </Card>

      {/* Revoke Confirmation Dialog */}
      <Dialog open={revokeDialogOpen} onClose={() => setRevokeDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>
          Revoke Credential
        </DialogTitle>
        <DialogContent>
          {selectedCredential && (
            <Box>
              <Alert severity="warning" sx={{ mb: 2 }}>
                This action cannot be undone. The credential will be permanently marked as revoked on the blockchain.
              </Alert>
              
              <Typography variant="subtitle1" gutterBottom>
                Credential Details:
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Student: {selectedCredential.credentialData.studentName}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Degree: {selectedCredential.credentialData.degreeProgram}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                University: {selectedCredential.credentialData.issuingUniversity?.name || 'Unknown University'}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Issue Date: {formatDate(selectedCredential.issueDate)}
              </Typography>
            </Box>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setRevokeDialogOpen(false)} disabled={revoking}>
            Cancel
          </Button>
          <Button
            onClick={handleRevokeConfirm}
            color="error"
            variant="contained"
            disabled={revoking}
            startIcon={revoking ? <CircularProgress size={20} /> : <Block />}
          >
            {revoking ? 'Revoking...' : 'Revoke Credential'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default CredentialManagement;