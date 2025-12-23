import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import WorkbookCard from '../components/WorkbookCard';
import { useAuth } from '../context/AuthContext';

const Home = () => {
  const { isAuthenticated } = useAuth();
  const [workbooks, setWorkbooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const fetchWorkbooks = async (pageNumber) => {
    setLoading(true);
    setError('');
    try {
      const response = await api.get(`/workbooks?page=${pageNumber}&size=10`);
      setWorkbooks(response.data.content);
      setTotalPages(response.data.totalPages);
      setPage(response.data.number);
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to load workbooks.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (isAuthenticated) {
      fetchWorkbooks(page);
    } else {
      setLoading(false);
    }
  }, [page, isAuthenticated]);

  const handleDeleteWorkbook = async (id) => {
    if (window.confirm('Are you sure you want to delete this workbook? This action cannot be undone.')) {
      try {
        await api.delete(`/workbooks/${id}`);
        fetchWorkbooks(page); // Refresh the list
      } catch (err) {
        setError(err.response?.data?.error || 'Failed to delete workbook.');
      }
    }
  };

  if (loading) {
    return <div className="loading-spinner">Loading workbooks...</div>;
  }

  return (
    <div className="container">
      <h1>My Workbooks</h1>
      {error && <p className="error-message">{error}</p>}
      <Link to="/workbooks/new" className="add-button" style={{ marginBottom: '20px', display: 'inline-block' }}>
        Create New Workbook
      </Link>

      {workbooks.length === 0 && isAuthenticated ? (
        <p style={{ textAlign: 'center', marginTop: '20px' }}>No workbooks found. Create one to get started!</p>
      ) : workbooks.length === 0 && !isAuthenticated ? (
        <p style={{ textAlign: 'center', marginTop: '20px' }}>Please log in to view your workbooks.</p>
      ) : (
        <>
          <div className="card-list">
            {workbooks.map((workbook) => (
              <WorkbookCard key={workbook.id} workbook={workbook} onDelete={handleDeleteWorkbook} />
            ))}
          </div>
          <div className="pagination">
            <button onClick={() => setPage(page - 1)} disabled={page === 0}>Previous</button>
            <span>Page {page + 1} of {totalPages}</span>
            <button onClick={() => setPage(page + 1)} disabled={page + 1 >= totalPages}>Next</button>
          </div>
        </>
      )}
    </div>
  );
};

export default Home;