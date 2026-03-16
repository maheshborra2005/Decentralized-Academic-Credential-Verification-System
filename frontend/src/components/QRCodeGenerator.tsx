import React, { useEffect, useRef } from 'react';
import {
  Box,
  Typography,
  Button,
  Paper,
  IconButton,
  Tooltip,
} from '@mui/material';
import { Download, ContentCopy } from '@mui/icons-material';

// Import qrcode-generator
const QRCode = require('qrcode-generator');

interface QRCodeGeneratorProps {
  data: string;
  title?: string;
  size?: number;
  onDownload?: () => void;
}

const QRCodeGenerator: React.FC<QRCodeGeneratorProps> = ({ 
  data, 
  title = 'QR Code', 
  size = 200,
  onDownload 
}) => {
  const canvasRef = useRef<HTMLCanvasElement>(null);

  useEffect(() => {
    generateQRCode();
  }, [data, size]);

  const generateQRCode = async () => {
    if (!canvasRef.current || !data) return;

    try {
      // Create QR code
      const qr = QRCode(0, 'M');
      qr.addData(data);
      qr.make();

      const canvas = canvasRef.current;
      const ctx = canvas.getContext('2d');
      
      if (ctx) {
        canvas.width = size;
        canvas.height = size;
        
        // Clear canvas
        ctx.fillStyle = '#FFFFFF';
        ctx.fillRect(0, 0, size, size);
        
        // Get QR code modules
        const moduleCount = qr.getModuleCount();
        const cellSize = Math.floor(size / moduleCount);
        const offset = Math.floor((size - cellSize * moduleCount) / 2);
        
        ctx.fillStyle = '#000000';
        
        for (let row = 0; row < moduleCount; row++) {
          for (let col = 0; col < moduleCount; col++) {
            if (qr.isDark(row, col)) {
              ctx.fillRect(
                offset + col * cellSize,
                offset + row * cellSize,
                cellSize,
                cellSize
              );
            }
          }
        }
      }
    } catch (error) {
      console.error('Error generating QR code:', error);
      
      // Fallback to placeholder
      const canvas = canvasRef.current;
      const ctx = canvas?.getContext('2d');
      
      if (ctx && canvas) {
        canvas.width = size;
        canvas.height = size;
        
        ctx.fillStyle = '#f0f0f0';
        ctx.fillRect(0, 0, size, size);
        
        ctx.fillStyle = '#666666';
        ctx.font = '14px Arial';
        ctx.textAlign = 'center';
        ctx.fillText('QR Code', size / 2, size / 2 - 10);
        ctx.fillText('Error', size / 2, size / 2 + 10);
      }
    }
  };

  const handleDownload = () => {
    if (!canvasRef.current) return;

    const link = document.createElement('a');
    link.download = `${title.replace(/\s+/g, '_').toLowerCase()}_qr_code.png`;
    link.href = canvasRef.current.toDataURL();
    link.click();
    
    onDownload?.();
  };

  const handleCopyData = async () => {
    try {
      await navigator.clipboard.writeText(data);
      // You could add a toast notification here
    } catch (error) {
      console.error('Failed to copy data:', error);
    }
  };

  return (
    <Paper elevation={2} sx={{ p: 3, textAlign: 'center' }}>
      <Typography variant="h6" gutterBottom>
        {title}
      </Typography>
      
      <Box display="flex" justifyContent="center" mb={2}>
        <canvas ref={canvasRef} />
      </Box>
      
      <Typography variant="body2" color="text.secondary" sx={{ mb: 2, wordBreak: 'break-all' }}>
        {data}
      </Typography>
      
      <Box display="flex" gap={1} justifyContent="center">
        <Tooltip title="Download QR Code">
          <IconButton onClick={handleDownload} color="primary">
            <Download />
          </IconButton>
        </Tooltip>
        
        <Tooltip title="Copy Data">
          <IconButton onClick={handleCopyData} color="primary">
            <ContentCopy />
          </IconButton>
        </Tooltip>
      </Box>
    </Paper>
  );
};

export default QRCodeGenerator;