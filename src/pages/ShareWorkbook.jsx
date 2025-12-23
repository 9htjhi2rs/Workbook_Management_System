import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';

const ShareWorkbook = () => {
  const { workbookId } = useParams();
  const navigate = useNavigate();
  const [sharedWithEmail, setSharedWithEmail] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      await api.post(`/workbooks/${workbookId}/shares`, { sharedWithEmail });
      setSuccess(`Workbook successfully shared with ${sharedWithEmail}!`);
      setSharedWithEmail(''); // Clear input
      setTimeout(() => navigate(`/workbooks/${workbookId}`), 2000);
    } catch (err) {
      const errorMessages = err.response?.data || { error: 'Failed to share workbook.' };
      if (typeof errorMessages === 'object') {
        setError(Object.values(errorMessages).join(' '));
      } else {
        setError(errorMessages.error || 'Failed to share workbook.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container">
      <h1>Share Workbook {workbookId}</h1>
      <form onSubmit={handleSubmit}>
        {error && <p className="error-message">{error}</p>}
        {success && <p className="success-message">{success}</p>}
        <div>
          <label htmlFor="sharedWithEmail">Share with Email:</label>
          <input
            type="email"
            id="sharedWithEmail"
            value={sharedWithEmail}
            onChange={(e) => setSharedWithEmail(e.target.value)}
            required
          />
        </div>
        <button type="submit" disabled={loading}>
          {loading ? 'Sharing...' : 'Share Workbook'}
        </button>
        <button type="button" onClick={() => navigate(`/workbooks/${workbookId}`)} disabled={loading} style={{ backgroundColor: '#6c757d', marginTop: '10px' }}>
          Cancel
        </button>
      </form>
    </div>
  );
};

export default ShareWorkbook;