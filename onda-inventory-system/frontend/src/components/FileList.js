import React, { useState, useEffect } from 'react';
import { Card, Table, Button, Badge, Spinner, Alert } from 'react-bootstrap';
import { toast } from 'react-toastify';
import apiService from '../services/apiService';
import { useAuth } from '../contexts/AuthContext';

const FileList = ({ entityType, entityId, refreshTrigger }) => {
  const [attachments, setAttachments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { user } = useAuth();

  useEffect(() => {
    fetchAttachments();
  }, [entityType, entityId, refreshTrigger]);

  const fetchAttachments = async () => {
    try {
      setLoading(true);
      const response = await apiService.getAttachmentsByEntity(entityType, entityId);
      setAttachments(response.data.content || []);
      setError('');
    } catch (error) {
      console.error('Failed to fetch attachments:', error);
      setError('Failed to load attachments');
    } finally {
      setLoading(false);
    }
  };

  const handleDownload = async (attachment) => {
    try {
      const response = await apiService.downloadFile(attachment.id);
      
      // Create blob and download
      const blob = new Blob([response.data], { type: attachment.contentType });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = attachment.fileName;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
      
      toast.success('File downloaded successfully');
    } catch (error) {
      console.error('Download failed:', error);
      toast.error('Failed to download file');
    }
  };

  const handleDelete = async (attachmentId) => {
    if (!window.confirm('Are you sure you want to delete this file?')) {
      return;
    }

    try {
      await apiService.deleteAttachment(attachmentId);
      toast.success('File deleted successfully');
      fetchAttachments(); // Refresh the list
    } catch (error) {
      console.error('Delete failed:', error);
      toast.error('Failed to delete file');
    }
  };

  const formatFileSize = (bytes) => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  const getFileIcon = (contentType) => {
    if (contentType.startsWith('image/')) return '🖼️';
    if (contentType === 'application/pdf') return '📄';
    if (contentType.includes('word')) return '📝';
    if (contentType.includes('excel') || contentType.includes('sheet')) return '📊';
    return '📎';
  };

  const getFileTypeBadge = (contentType) => {
    if (contentType.startsWith('image/')) return <Badge bg="success">Image</Badge>;
    if (contentType === 'application/pdf') return <Badge bg="danger">PDF</Badge>;
    if (contentType.includes('word')) return <Badge bg="primary">Word</Badge>;
    if (contentType.includes('excel') || contentType.includes('sheet')) return <Badge bg="info">Excel</Badge>;
    return <Badge bg="secondary">File</Badge>;
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleString();
  };

  const canDelete = () => {
    return user && (user.role === 'ADMIN' || user.role === 'TECHNICIAN');
  };

  if (loading) {
    return (
      <Card>
        <Card.Body className="text-center">
          <Spinner animation="border" role="status">
            <span className="visually-hidden">Loading...</span>
          </Spinner>
          <div className="mt-2">Loading attachments...</div>
        </Card.Body>
      </Card>
    );
  }

  if (error) {
    return (
      <Card>
        <Card.Body>
          <Alert variant="danger">{error}</Alert>
        </Card.Body>
      </Card>
    );
  }

  if (attachments.length === 0) {
    return (
      <Card>
        <Card.Body>
          <Alert variant="info" className="mb-0">
            No files attached yet.
          </Alert>
        </Card.Body>
      </Card>
    );
  }

  return (
    <Card>
      <Card.Header>
        <h6 className="mb-0">Attachments ({attachments.length})</h6>
      </Card.Header>
      <Card.Body className="p-0">
        <Table responsive hover className="mb-0">
          <thead>
            <tr>
              <th>File</th>
              <th>Type</th>
              <th>Size</th>
              <th>Uploaded By</th>
              <th>Date</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {attachments.map((attachment) => (
              <tr key={attachment.id}>
                <td>
                  <div className="d-flex align-items-center">
                    <span className="me-2">{getFileIcon(attachment.contentType)}</span>
                    <div>
                      <div className="fw-bold">{attachment.fileName}</div>
                      {attachment.fileName !== attachment.storedFileName && (
                        <small className="text-muted">({attachment.storedFileName})</small>
                      )}
                    </div>
                  </div>
                </td>
                <td>{getFileTypeBadge(attachment.contentType)}</td>
                <td>{formatFileSize(attachment.fileSize)}</td>
                <td>{attachment.uploadedBy}</td>
                <td>
                  <small>{formatDate(attachment.uploadedAt)}</small>
                </td>
                <td>
                  <div className="d-flex gap-2">
                    <Button
                      variant="outline-primary"
                      size="sm"
                      onClick={() => handleDownload(attachment)}
                      title="Download"
                    >
                      📥
                    </Button>
                    {canDelete() && (
                      <Button
                        variant="outline-danger"
                        size="sm"
                        onClick={() => handleDelete(attachment.id)}
                        title="Delete"
                      >
                        🗑️
                      </Button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </Table>
      </Card.Body>
    </Card>
  );
};

export default FileList;
