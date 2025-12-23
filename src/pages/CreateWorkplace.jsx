import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';

const CreateWorkplace = () => {
  const { workbookId } = useParams();
  const navigate = useNavigate();
  const [companyName, setCompanyName] = useState('');
  const [positionTitle, setPositionTitle] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await api.post(`/workbooks/${workbookId}/workplaces`, {
        companyName,
        positionTitle,
        startDate,
        endDate: endDate || null, // Send null if empty
      });
      navigate(`/workbooks/${workbookId}`);
    } catch (err) {
      const errorMessages = err.response?.data || { error: 'Failed to create workplace.' };
      if (typeof errorMessages === 'object') {
        setError(Object.values(errorMessages).join(' '));
      } else {
        setError(errorMessages.error || 'Failed to create workplace.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container">
      <h1>Add New Workplace to Workbook {workbookId}</h1>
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
        <button type="submit" disabled={loading}>
          {loading ? 'Adding...' : 'Add Workplace'}
        </button>
        <button type="button" onClick={() => navigate(`/workbooks/${workbookId}`)} disabled={loading} style={{ backgroundColor: '#6c757d', marginTop: '10px' }}>
          Cancel
        </button>
      </form>
    </div>
  );
};

export default CreateWorkplace;