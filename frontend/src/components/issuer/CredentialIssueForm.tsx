import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  Typography,
  Grid,
  Alert,
  CircularProgress,
  Chip,
  Divider,
} from '@mui/material';
import { Add, School } from '@mui/icons-material';
import { issuerApi, CredentialRequest } from '../../services/issuerApi';

interface CredentialIssueFormProps {
  onCredentialIssued?: (credentialId: number) => void;
}

const CredentialIssueForm: React.FC<CredentialIssueFormProps> = ({ onCredentialIssued }) => {
  const [formData, setFormData] = useState<CredentialRequest>({
    studentWalletAddress: '',
    officialRegId: '',
    credentialData: {
      officialRegId: '',
      studentName: '',
      studentID: '',
      degreeProgram: '',
      specialization: '',
      dateOfGraduation: '',
      issuingUniversity: {
        name: '',
        shortCode: '',
        country: '',
      },
      cgpa: undefined,
      percentage: undefined,
      gradingSystem: 'CGPA',
      majorCourses: [],
      uniqueCredentialID: '',
    },
  });

  const [majorCourseInput, setMajorCourseInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    
    if (name.startsWith('university.')) {
      const field = name.split('.')[1];
      setFormData(prev => ({
        ...prev,
        credentialData: {
          ...prev.credentialData,
          issuingUniversity: {
            ...prev.credentialData.issuingUniversity,
            [field]: value,
          },
        },
      }));
    } else if (name.startsWith('credentialData.')) {
      const field = name.split('.')[1];
      setFormData(prev => ({
        ...prev,
        credentialData: {
          ...prev.credentialData,
          [field]: field === 'cgpa' || field === 'percentage' ? (value ? parseFloat(value) : undefined) : value,
        },
      }));
    } else {
      setFormData(prev => ({
        ...prev,
        [name]: value,
      }));
      
      // Also update credentialData.officialRegId when officialRegId changes
      if (name === 'officialRegId') {
        setFormData(prev => ({
          ...prev,
          credentialData: {
            ...prev.credentialData,
            officialRegId: value,
          },
        }));
      }
    }

    // Clear messages when user starts typing
    if (error) setError(null);
    if (success) setSuccess(null);
  };

  const addMajorCourse = () => {
    if (majorCourseInput.trim()) {
      setFormData(prev => ({
        ...prev,
        credentialData: {
          ...prev.credentialData,
          majorCourses: [...(prev.credentialData.majorCourses || []), majorCourseInput.trim()],
        },
      }));
      setMajorCourseInput('');
    }
  };

  const removeMajorCourse = (index: number) => {
    setFormData(prev => ({
      ...prev,
      credentialData: {
        ...prev.credentialData,
        majorCourses: prev.credentialData.majorCourses?.filter((_, i) => i !== index) || [],
      },
    }));
  };

  const generateUniqueId = () => {
    const timestamp = Date.now();
    const random = Math.random().toString(36).substring(2, 8);
    const uniqueId = `CRED-${timestamp}-${random}`.toUpperCase();
    
    setFormData(prev => ({
      ...prev,
      credentialData: {
        ...prev.credentialData,
        uniqueCredentialID: uniqueId,
      },
    }));
  };

  const validateForm = (): boolean => {
    if (!formData.studentWalletAddress || !formData.studentWalletAddress.trim()) {
      setError('Please enter a valid student wallet address');
      return false;
    }
    if (!/^0x[a-fA-F0-9]{40}$/.test(formData.studentWalletAddress)) {
      setError('Please enter a valid Ethereum wallet address (0x followed by 40 hex characters)');
      return false;
    }
    if (!formData.officialRegId.trim()) {
      setError('Please enter the official registration ID');
      return false;
    }
    if (!formData.credentialData.studentName.trim()) {
      setError('Please enter the student name');
      return false;
    }
    if (!formData.credentialData.degreeProgram.trim()) {
      setError('Please enter the degree program');
      return false;
    }
    if (!formData.credentialData.uniqueCredentialID.trim()) {
      setError('Please generate a unique credential ID');
      return false;
    }
    return true;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    setLoading(true);
    setError(null);
    setSuccess(null);

    try {
      const response = await issuerApi.issueCredential(formData);
      setSuccess(`Credential issued successfully! ${response.blockchainHash ? `Blockchain hash: ${response.blockchainHash}` : `Transaction hash: ${response.blockchainTxHash || 'N/A'}`}`);
      
      // Reset form
      setFormData({
        studentWalletAddress: '',
        officialRegId: '',
        credentialData: {
          officialRegId: '',
          studentName: '',
          studentID: '',
          degreeProgram: '',
          specialization: '',
          dateOfGraduation: '',
          issuingUniversity: {
            name: '',
            shortCode: '',
            country: '',
          },
          cgpa: undefined,
          percentage: undefined,
          gradingSystem: 'CGPA',
          majorCourses: [],
          uniqueCredentialID: '',
        },
      });
      
      onCredentialIssued?.(response.credentialId);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to issue credential. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card>
      <CardContent>
        <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <School /> Issue New Credential
        </Typography>

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        {success && (
          <Alert severity="success" sx={{ mb: 2 }}>
            {success}
          </Alert>
        )}

        <Box component="form" onSubmit={handleSubmit}>
          <Grid container spacing={3}>
            {/* Basic Information */}
            <Grid item xs={12}>
              <Typography variant="subtitle1" gutterBottom>
                Basic Information
              </Typography>
            </Grid>

            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Student Wallet Address"
                name="studentWalletAddress"
                value={formData.studentWalletAddress || ''}
                onChange={handleChange}
                required
                disabled={loading}
                placeholder="0x742d35Cc6634C0532925a3b8D4C0C8b3C2e1e416"
                helperText="Enter the student's Ethereum wallet address"
              />
            </Grid>

            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Official Registration ID"
                name="officialRegId"
                value={formData.officialRegId}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </Grid>

            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Student Name"
                name="credentialData.studentName"
                value={formData.credentialData.studentName}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </Grid>

            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Student ID (Academic)"
                name="credentialData.studentID"
                value={formData.credentialData.studentID}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </Grid>

            <Grid item xs={12}>
              <Divider />
            </Grid>

            {/* Academic Information */}
            <Grid item xs={12}>
              <Typography variant="subtitle1" gutterBottom>
                Academic Information
              </Typography>
            </Grid>

            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Degree Program"
                name="credentialData.degreeProgram"
                value={formData.credentialData.degreeProgram}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </Grid>

            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Specialization (Optional)"
                name="credentialData.specialization"
                value={formData.credentialData.specialization}
                onChange={handleChange}
                disabled={loading}
              />
            </Grid>

            <Grid item xs={12} sm={4}>
              <TextField
                fullWidth
                select
                label="Grading System"
                name="credentialData.gradingSystem"
                value={formData.credentialData.gradingSystem}
                onChange={handleChange}
                required
                disabled={loading}
                SelectProps={{
                  native: true,
                }}
              >
                <option value="CGPA">CGPA (out of 10)</option>
                <option value="PERCENTAGE">Percentage (out of 100)</option>
              </TextField>
            </Grid>

            {formData.credentialData.gradingSystem === 'CGPA' ? (
              <Grid item xs={12} sm={4}>
                <TextField
                  fullWidth
                  label="CGPA (Optional)"
                  name="credentialData.cgpa"
                  type="number"
                  inputProps={{ step: 0.01, min: 0, max: 10 }}
                  value={formData.credentialData.cgpa || ''}
                  onChange={handleChange}
                  disabled={loading}
                  helperText="CGPA out of 10"
                />
              </Grid>
            ) : (
              <Grid item xs={12} sm={4}>
                <TextField
                  fullWidth
                  label="Percentage (Optional)"
                  name="credentialData.percentage"
                  type="number"
                  inputProps={{ step: 0.01, min: 0, max: 100 }}
                  value={formData.credentialData.percentage || ''}
                  onChange={handleChange}
                  disabled={loading}
                  helperText="Percentage out of 100"
                />
              </Grid>
            )}

            <Grid item xs={12} sm={4}></Grid>

            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Date of Graduation"
                name="credentialData.dateOfGraduation"
                type="date"
                value={formData.credentialData.dateOfGraduation}
                onChange={handleChange}
                required
                disabled={loading}
                InputLabelProps={{
                  shrink: true,
                }}
              />
            </Grid>

            <Grid item xs={12}>
              <Divider />
            </Grid>

            {/* University Information */}
            <Grid item xs={12}>
              <Typography variant="subtitle1" gutterBottom>
                Issuing University
              </Typography>
            </Grid>

            <Grid item xs={12} sm={4}>
              <TextField
                fullWidth
                label="University Name"
                name="university.name"
                value={formData.credentialData.issuingUniversity.name}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </Grid>

            <Grid item xs={12} sm={4}>
              <TextField
                fullWidth
                label="University Short Code"
                name="university.shortCode"
                value={formData.credentialData.issuingUniversity.shortCode}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </Grid>

            <Grid item xs={12} sm={4}>
              <TextField
                fullWidth
                label="Country"
                name="university.country"
                value={formData.credentialData.issuingUniversity.country}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </Grid>

            <Grid item xs={12}>
              <Divider />
            </Grid>

            {/* Major Courses */}
            <Grid item xs={12}>
              <Typography variant="subtitle1" gutterBottom>
                Major Courses (Optional)
              </Typography>
            </Grid>

            <Grid item xs={12} sm={8}>
              <TextField
                fullWidth
                label="Add Major Course"
                value={majorCourseInput}
                onChange={(e) => setMajorCourseInput(e.target.value)}
                disabled={loading}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    addMajorCourse();
                  }
                }}
              />
            </Grid>

            <Grid item xs={12} sm={4}>
              <Button
                fullWidth
                variant="outlined"
                onClick={addMajorCourse}
                disabled={loading || !majorCourseInput.trim()}
                sx={{ height: '56px' }}
              >
                Add Course
              </Button>
            </Grid>

            {formData.credentialData.majorCourses && formData.credentialData.majorCourses.length > 0 && (
              <Grid item xs={12}>
                <Box display="flex" flexWrap="wrap" gap={1}>
                  {formData.credentialData.majorCourses.map((course, index) => (
                    <Chip
                      key={index}
                      label={course}
                      onDelete={() => removeMajorCourse(index)}
                      disabled={loading}
                    />
                  ))}
                </Box>
              </Grid>
            )}

            <Grid item xs={12}>
              <Divider />
            </Grid>

            {/* Unique Credential ID */}
            <Grid item xs={12}>
              <Typography variant="subtitle1" gutterBottom>
                Credential Identification
              </Typography>
            </Grid>

            <Grid item xs={12} sm={8}>
              <TextField
                fullWidth
                label="Unique Credential ID"
                name="credentialData.uniqueCredentialID"
                value={formData.credentialData.uniqueCredentialID}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </Grid>

            <Grid item xs={12} sm={4}>
              <Button
                fullWidth
                variant="outlined"
                onClick={generateUniqueId}
                disabled={loading}
                sx={{ height: '56px' }}
              >
                Generate ID
              </Button>
            </Grid>

            {/* Submit Button */}
            <Grid item xs={12}>
              <Box display="flex" justifyContent="flex-end" gap={2} mt={2}>
                <Button
                  type="submit"
                  variant="contained"
                  disabled={loading}
                  startIcon={loading ? <CircularProgress size={20} /> : <Add />}
                  size="large"
                >
                  {loading ? 'Issuing Credential...' : 'Issue Credential'}
                </Button>
              </Box>
            </Grid>
          </Grid>
        </Box>
      </CardContent>
    </Card>
  );
};

export default CredentialIssueForm;