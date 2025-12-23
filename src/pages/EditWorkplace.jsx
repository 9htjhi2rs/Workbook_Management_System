import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';

const EditWorkplace = () => {
  const { workbookId, workplaceId } = useParams();
  const navigate = useNavigate();
  const [companyName, setCompanyName] = useState('');
  const [positionTitle, setPositionTitle] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchWorkplace = async () => {
      try {
        const response = await api.get(`/workbooks/${workbookId}/workplaces/${workplaceId}`);
        setCompanyName(response.data.companyName);
        setPositionTitle(response.data.positionTitle);
        setStartDate(response.data.startDate);
        setEndDate(response.data.endDate || ''); // Set to empty string if null
      } catch (err) {
        setError(err.response?.data?.error || 'Failed to load workplace for editing.');
        if (err.response?.status === 403) { // Forbidden
          navigate(`/workbooks/${workbookId}`); // Redirect if not owner
        }
      } finally {
        setLoading(false);
      }
    };
    fetchWorkplace();
  }, [workbookId, workplaceId, navigate]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await api.put(`/workbooks/${workbookId}/workplaces/${workplaceId}`, {
        companyName,
        positionTitle,
        startDate,
        endDate: endDate || null, // Send null if empty
      });
      navigate(`/workbooks/${workbookId}`);
    } catch (err) {
      const errorMessages = err.response?.data || { error: 'Failed to update workplace.' };
      if (typeof errorMessages === 'object') {
        setError(Object.values(errorMessages).join(' '));
      } else {
        setError(errorMessages.error || 'Failed to update workplace.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <div className="loading-spinner">Loading workplace...</div>;
  }

  return (
    <div className="container">
      <h1>Edit Workplace in Workbook {workbookId}</h1>
      <form onSubmit={handleSubmit}>
        {error && <p className="error-message">{error}</p>}
        <div>
          <label htmlFor="companyName">Company Name:</label>
          <input
            type="text"
            id="companyName"
            value={companyName}
            onChange={(e) => setCompanyName(e.target.value)}
            required
            minLength="2"
            maxLength="100"
          />
        </div>
        <div>
          <label htmlFor="positionTitle">Position Title:</label>
          <input
            type="text"
            id="positionTitle"
            value={positionTitle}
            onChange={(e) => setPositionTitle(e.target.value)}
            required
            minLength="2"
            maxLength="100"
          />
        </div>
        <div>
          <label htmlFor="startDate">Start Date:</label>
          <input
            type="date"
            id="startDate"
            value={startDate}
            onChange={(e) => setStartDate(e.target.value)}
            required
          />
        </div>
        <div>
          <label htmlFor="endDate">End Date (optional):</label>
          <input
            type="date"
            id="endDate"
            value={endDate}
            onChange={(e) => setEndDate(e.target.value)}
          />
        </div>
        <button type="submit" disabled={submitting}>
          {submitting ? 'Saving...' : 'Save Changes'}
        </button>
        <button type="button" onClick={() => navigate(`/workbooks/${workbookId}`)} disabled={submitting} style={{ backgroundColor: '#6c757d', marginTop: '10px' }}>
          Cancel
        </button>
      </form>
    </div>
  );
};

export default EditWorkplace;