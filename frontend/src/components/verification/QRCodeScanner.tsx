import React, { useEffect, useRef, useState, useCallback } from 'react';
import {
  Box,
  Button,
  Typography,
  Alert,
  CircularProgress,
} from '@mui/material';
import { Close, CameraAlt } from '@mui/icons-material';
import QrScanner from 'qr-scanner';

interface QRCodeScannerProps {
  onScan: (data: string) => void;
  onClose: () => void;
}

const QRCodeScanner: React.FC<QRCodeScannerProps> = ({ onScan, onClose }) => {
  const videoRef = useRef<HTMLVideoElement>(null);
  const [isScanning, setIsScanning] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [qrScanner, setQrScanner] = useState<QrScanner | null>(null);

  const stopScanner = useCallback(() => {
    if (qrScanner) {
      qrScanner.stop();
      qrScanner.destroy();
      setQrScanner(null);
    }
    setIsScanning(false);
  }, [qrScanner]);

  const startScanner = useCallback(async () => {
    try {
      setError(null);
      setIsScanning(true);

      if (!videoRef.current) {
        throw new Error('Video element not available');
      }

      // Check if QR scanner is supported
      const hasCamera = await QrScanner.hasCamera();
      if (!hasCamera) {
        throw new Error('No camera found on this device');
      }

      const scanner = new QrScanner(
        videoRef.current,
        (result) => {
          stopScanner();
          onScan(result.data);
        },
        {
          onDecodeError: () => {
            // Ignore decode errors - they happen when no QR code is in view
          },
          highlightScanRegion: true,
          highlightCodeOutline: true,
          preferredCamera: 'environment', // Use back camera if available
        }
      );

      await scanner.start();
      setQrScanner(scanner);
      setIsScanning(true);

    } catch (err: any) {
      console.error('Error starting QR scanner:', err);
      setError(err.message || 'Failed to start camera. Please check permissions.');
      setIsScanning(false);
    }
  }, [stopScanner, onScan]);

  useEffect(() => {
    startScanner();
    return () => {
      stopScanner();
    };
  }, [startScanner, stopScanner]);

  const handleManualInput = () => {
    const input = prompt('QR Scanner not available. Please enter the credential hash or share link manually:');
    if (input && input.trim()) {
      onScan(input.trim());
    }
  };

  const handleClose = () => {
    stopScanner();
    onClose();
  };

  return (
    <Box>
      {error ? (
        <Box>
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Camera access is required to scan QR codes. Please check your browser permissions or enter the information manually.
          </Typography>
          <Box display="flex" gap={2}>
            <Button variant="outlined" onClick={handleManualInput}>
              Enter Manually
            </Button>
            <Button variant="outlined" onClick={handleClose}>
              Close
            </Button>
          </Box>
        </Box>
      ) : (
        <Box>
          <Box position="relative" sx={{ mb: 2 }}>
            <video
              ref={videoRef}
              style={{
                width: '100%',
                maxWidth: '400px',
                height: 'auto',
                borderRadius: '8px',
                backgroundColor: '#000'
              }}
              playsInline
              muted
            />
            
            {isScanning && (
              <Box
                position="absolute"
                top="50%"
                left="50%"
                sx={{
                  transform: 'translate(-50%, -50%)',
                  color: 'white',
                  textAlign: 'center',
                  pointerEvents: 'none'
                }}
              >
                <CircularProgress color="inherit" size={40} />
                <Typography variant="body2" sx={{ mt: 1 }}>
                  Scanning for QR code...
                </Typography>
              </Box>
            )}
          </Box>

          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Position the QR code within the camera view. The scanner will automatically detect and verify the credential.
          </Typography>

          <Box display="flex" gap={2} justifyContent="center">
            <Button
              variant="outlined"
              startIcon={<CameraAlt />}
              onClick={handleManualInput}
            >
              Enter Manually
            </Button>
            <Button
              variant="outlined"
              startIcon={<Close />}
              onClick={handleClose}
            >
              Close Scanner
            </Button>
          </Box>

          <Alert severity="info" sx={{ mt: 2 }}>
            <Typography variant="body2">
              <strong>Tip:</strong> Make sure the QR code is well-lit and clearly visible within the camera frame.
            </Typography>
          </Alert>
        </Box>
      )}
    </Box>
  );
};

export default QRCodeScanner;