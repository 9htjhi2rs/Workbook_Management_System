import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

const CreateWorkbook = () => {
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await api.post('/workbooks', { name, description });
      navigate('/workbooks');
    } catch (err) {
      const errorMessages = err.response?.data || { error: 'Failed to create workbook.' };
      if (typeof errorMessages === 'object') {
        setError(Object.values(errorMessages).join(' '));
      } else {
        setError(errorMessages.error || 'Failed to create workbook.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container">
      <h1>Create New Workbook</h1>
      <form onSubmit={handleSubmit}>
        {error && <p className="error-message">{error}</p>}
        <div>
          <label htmlFor="name">Workbook Name:</label>
          <input
            type="text"
            id="name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
            minLength="3"
            maxLength="100"
          />
        </div>
        <div>
          <label htmlFor="description">Description:</label>
          <textarea
            id="description"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            maxLength="500"
            rows="4"
          ></textarea>
        </div>
        <button type="submit" disabled={loading}>
          {loading ? 'Creating...' : 'Create Workbook'}
        </button>
        <button type="button" onClick={() => navigate('/workbooks')} disabled={loading} style={{ backgroundColor: '#6c757d', marginTop: '10px' }}>
          Cancel
        </button>
      </form>
    </div>
  );
};

export default CreateWorkbook;