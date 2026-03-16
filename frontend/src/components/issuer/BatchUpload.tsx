import React, { useState, useRef } from 'react';
import {
  Box,
  Card,
  CardContent,
  Button,
  Typography,
  Alert,
  CircularProgress,
  LinearProgress,
  Divider,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  Collapse,
} from '@mui/material';
import {
  CloudUpload,
  CheckCircle,
  Error,
  ExpandLess,
  ExpandMore,
  Description,
} from '@mui/icons-material';
import { issuerApi, BatchResponse, BatchProgressResponse } from '../../services/issuerApi';

interface BatchUploadProps {
  onBatchCompleted?: (batchId: string) => void;
}

const BatchUpload: React.FC<BatchUploadProps> = ({ onBatchCompleted }) => {
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [uploading, setUploading] = useState(false);
  const [batchResponse, setBatchResponse] = useState<BatchResponse | null>(null);
  const [progress, setProgress] = useState<BatchProgressResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [showErrors, setShowErrors] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const handleFileSelect = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (file) {
      // Validate file type
      const allowedTypes = ['text/csv', 'application/json', '.csv', '.json'];
      const fileExtension = '.' + file.name.split('.').pop()?.toLowerCase();
      
      if (!allowedTypes.includes(file.type) && !allowedTypes.includes(fileExtension)) {
        setError('Please select a CSV or JSON file');
        return;
      }

      // Validate file size (max 10MB)
      if (file.size > 10 * 1024 * 1024) {
        setError('File size must be less than 10MB');
        return;
      }

      setSelectedFile(file);
      setError(null);
      setBatchResponse(null);
      setProgress(null);
    }
  };

  const handleUpload = async () => {
    if (!selectedFile) {
      setError('Please select a file first');
      return;
    }

    setUploading(true);
    setError(null);
    setBatchResponse(null);
    setProgress(null);

    try {
      const response = await issuerApi.issueBatchCredentials(selectedFile);
      setBatchResponse(response);
      
      // Start polling for progress if batch is processing
      if (response.batchId) {
        pollBatchProgress(response.batchId);
      }
      
      onBatchCompleted?.(response.batchId);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to upload batch file. Please try again.');
    } finally {
      setUploading(false);
    }
  };

  const pollBatchProgress = async (batchId: string) => {
    try {
      const progressResponse = await issuerApi.getBatchProgress(batchId);
      setProgress(progressResponse);

      // Continue polling if still processing
      if (progressResponse.status === 'PROCESSING') {
        setTimeout(() => pollBatchProgress(batchId), 2000);
      }
    } catch (error) {
      console.error('Error polling batch progress:', error);
    }
  };

  const handleDragOver = (event: React.DragEvent) => {
    event.preventDefault();
  };

  const handleDrop = (event: React.DragEvent) => {
    event.preventDefault();
    const files = event.dataTransfer.files;
    if (files.length > 0) {
      const file = files[0];
      // Simulate file input change
      const fakeEvent = {
        target: { files: [file] }
      } as any;
      handleFileSelect(fakeEvent);
    }
  };

  const formatFileSize = (bytes: number) => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  const getProgressPercentage = () => {
    if (!progress || progress.totalCredentials === 0) return 0;
    return (progress.processedCredentials / progress.totalCredentials) * 100;
  };

  return (
    <Card>
      <CardContent>
        <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <CloudUpload /> Batch Credential Upload
        </Typography>

        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          Upload a CSV or JSON file containing multiple credentials to issue them in batch.
        </Typography>

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        {/* File Upload Area */}
        <Box
          sx={{
            border: '2px dashed',
            borderColor: selectedFile ? 'success.main' : 'grey.300',
            borderRadius: 2,
            p: 4,
            textAlign: 'center',
            bgcolor: selectedFile ? 'success.50' : 'grey.50',
            cursor: 'pointer',
            transition: 'all 0.2s',
            '&:hover': {
              borderColor: 'primary.main',
              bgcolor: 'primary.50',
            },
          }}
          onDragOver={handleDragOver}
          onDrop={handleDrop}
          onClick={() => fileInputRef.current?.click()}
        >
          <input
            ref={fileInputRef}
            type="file"
            accept=".csv,.json"
            onChange={handleFileSelect}
            style={{ display: 'none' }}
          />

          {selectedFile ? (
            <Box>
              <CheckCircle color="success" sx={{ fontSize: 48, mb: 2 }} />
              <Typography variant="h6" gutterBottom>
                File Selected
              </Typography>
              <Typography variant="body2" color="text.secondary">
                {selectedFile.name} ({formatFileSize(selectedFile.size)})
              </Typography>
            </Box>
          ) : (
            <Box>
              <CloudUpload sx={{ fontSize: 48, color: 'text.secondary', mb: 2 }} />
              <Typography variant="h6" gutterBottom>
                Drop your file here or click to browse
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Supported formats: CSV, JSON (Max size: 10MB)
              </Typography>
            </Box>
          )}
        </Box>

        {/* Upload Button */}
        {selectedFile && (
          <Box sx={{ mt: 3, display: 'flex', justifyContent: 'center' }}>
            <Button
              variant="contained"
              onClick={handleUpload}
              disabled={uploading}
              startIcon={uploading ? <CircularProgress size={20} /> : <CloudUpload />}
              size="large"
            >
              {uploading ? 'Uploading...' : 'Upload and Process'}
            </Button>
          </Box>
        )}

        {/* Batch Progress */}
        {progress && (
          <Box sx={{ mt: 3 }}>
            <Divider sx={{ mb: 2 }} />
            <Typography variant="h6" gutterBottom>
              Processing Progress
            </Typography>
            
            <Box sx={{ mb: 2 }}>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">
                  {progress.processedCredentials} of {progress.totalCredentials} processed
                </Typography>
                <Typography variant="body2">
                  {Math.round(getProgressPercentage())}%
                </Typography>
              </Box>
              <LinearProgress 
                variant="determinate" 
                value={getProgressPercentage()} 
                sx={{ height: 8, borderRadius: 4 }}
              />
            </Box>

            <Box display="flex" gap={2} mb={2}>
              <Typography variant="body2" color="success.main">
                ✓ Successful: {progress.successfulCredentials}
              </Typography>
              <Typography variant="body2" color="error.main">
                ✗ Failed: {progress.failedCredentials}
              </Typography>
            </Box>

            {progress.status === 'COMPLETED' && (
              <Alert severity="success">
                Batch processing completed successfully!
              </Alert>
            )}

            {progress.status === 'FAILED' && (
              <Alert severity="error">
                Batch processing failed. Please check the errors below.
              </Alert>
            )}
          </Box>
        )}

        {/* Batch Results */}
        {batchResponse && (
          <Box sx={{ mt: 3 }}>
            <Divider sx={{ mb: 2 }} />
            <Typography variant="h6" gutterBottom>
              Batch Results
            </Typography>
            
            <Alert 
              severity={batchResponse.failedCredentials > 0 ? 'warning' : 'success'}
              sx={{ mb: 2 }}
            >
              {batchResponse.message}
            </Alert>

            <Box display="flex" gap={4} mb={2}>
              <Typography variant="body2">
                <strong>Total:</strong> {batchResponse.totalCredentials}
              </Typography>
              <Typography variant="body2" color="success.main">
                <strong>Successful:</strong> {batchResponse.successfulCredentials}
              </Typography>
              <Typography variant="body2" color="error.main">
                <strong>Failed:</strong> {batchResponse.failedCredentials}
              </Typography>
            </Box>

            {/* Error Details */}
            {batchResponse.errors && batchResponse.errors.length > 0 && (
              <Box>
                <Button
                  onClick={() => setShowErrors(!showErrors)}
                  endIcon={showErrors ? <ExpandLess /> : <ExpandMore />}
                  sx={{ mb: 1 }}
                >
                  {showErrors ? 'Hide' : 'Show'} Error Details ({batchResponse.errors.length})
                </Button>
                
                <Collapse in={showErrors}>
                  <List dense>
                    {batchResponse.errors.map((error, index) => (
                      <ListItem key={index}>
                        <ListItemIcon>
                          <Error color="error" />
                        </ListItemIcon>
                        <ListItemText 
                          primary={error}
                          primaryTypographyProps={{ variant: 'body2' }}
                        />
                      </ListItem>
                    ))}
                  </List>
                </Collapse>
              </Box>
            )}
          </Box>
        )}

        {/* File Format Help */}
        <Box sx={{ mt: 4 }}>
          <Divider sx={{ mb: 2 }} />
          <Typography variant="subtitle2" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <Description /> File Format Requirements
          </Typography>
          
          <Typography variant="body2" color="text.secondary" paragraph>
            <strong>CSV Format:</strong> Include headers for studentId, officialRegId, studentName, studentID, 
            degreeProgram, specialization, dateOfGraduation, universityName, universityShortCode, 
            universityCountry, cumulativeGPA, majorCourses (comma-separated), uniqueCredentialID
          </Typography>
          
          <Typography variant="body2" color="text.secondary">
            <strong>JSON Format:</strong> Array of credential objects with the same fields as above.
          </Typography>
        </Box>
      </CardContent>
    </Card>
  );
};

export default BatchUpload;