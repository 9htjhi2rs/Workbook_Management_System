import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';

const EditWorkbook = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchWorkbook = async () => {
      try {
        const response = await api.get(`/workbooks/${id}`);
        setName(response.data.name);
        setDescription(response.data.description || '');
      } catch (err) {
        setError(err.response?.data?.error || 'Failed to load workbook for editing.');
        if (err.response?.status === 403) { // Forbidden
          navigate(`/workbooks/${id}`); // Redirect if not owner
        }
      } finally {
        setLoading(false);
      }
    };
    fetchWorkbook();
  }, [id, navigate]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await api.put(`/workbooks/${id}`, { name, description });
      navigate(`/workbooks/${id}`);
    } catch (err) {
      const errorMessages = err.response?.data || { error: 'Failed to update workbook.' };
      if (typeof errorMessages === 'object') {
        setError(Object.values(errorMessages).join(' '));
      } else {
        setError(errorMessages.error || 'Failed to update workbook.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <div className="loading-spinner">Loading workbook...</div>;
  }

  return (
    <div className="container">
      <h1>Edit Workbook</h1>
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
        <button type="submit" disabled={submitting}>
          {submitting ? 'Saving...' : 'Save Changes'}
        </button>
        <button type="button" onClick={() => navigate(`/workbooks/${id}`)} disabled={submitting} style={{ backgroundColor: '#6c757d', marginTop: '10px' }}>
          Cancel
        </button>
      </form>
    </div>
  );
};

export default EditWorkbook;