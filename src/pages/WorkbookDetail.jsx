import React, { useEffect, useState, useCallback } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api from '../services/api';
import WorkplaceItem from '../components/WorkplaceItem';

const WorkbookDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [workbook, setWorkbook] = useState(null);
  const [workplaces, setWorkplaces] = useState([]);
  const [shares, setShares] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [workplacePage, setWorkplacePage] = useState(0);
  const [totalWorkplacePages, setTotalWorkplacePages] = useState(0);

  const fetchWorkbookDetails = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const workbookRes = await api.get(`/workbooks/${id}`);
      setWorkbook(workbookRes.data);

      const workplacesRes = await api.get(`/workbooks/${id}/workplaces?page=${workplacePage}&size=5`);
      setWorkplaces(workplacesRes.data.content);
      setTotalWorkplacePages(workplacesRes.data.totalPages);

      // Only fetch shares if the user is the owner
      if (workbookRes.data.accessType === 'Owner') {
        const sharesRes = await api.get(`/workbooks/${id}/shares`);
        setShares(sharesRes.data);
      }
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to load workbook details.');
      if (err.response?.status === 403) { // Forbidden
        navigate('/workbooks'); // Redirect if access is denied
      }
    } finally {
      setLoading(false);
    }
  }, [id, navigate, workplacePage]);

  useEffect(() => {
    fetchWorkbookDetails();
  }, [fetchWorkbookDetails]);

  const handleDeleteWorkplace = async (workplaceId) => {
    if (window.confirm('Are you sure you want to delete this workplace?')) {
      try {
        await api.delete(`/workbooks/${id}/workplaces/${workplaceId}`);
        fetchWorkbookDetails(); // Refresh list
      } catch (err) {
        setError(err.response?.data?.error || 'Failed to delete workplace.');
      }
    }
  };

  const handleUnshareWorkbook = async (shareId) => {
    if (window.confirm('Are you sure you want to unshare this workbook with this user?')) {
      try {
        await api.delete(`/workbooks/${id}/shares/${shareId}`);
        fetchWorkbookDetails(); // Refresh shares list
      } catch (err) {
        setError(err.response?.data?.error || 'Failed to unshare workbook.');
      }
    }
  };

  if (loading) {
    return <div className="loading-spinner">Loading workbook details...</div>;
  }

  if (error) {
    return <div className="container error-message">{error}</div>;
  }

  if (!workbook) {
    return <div className="container">Workbook not found.</div>;
  }

  const isOwner = workbook.accessType === 'Owner';

  return (
    <div className="container">
      <h1>{workbook.name}</h1>
      <p><strong>Description:</strong> {workbook.description || 'N/A'}</p>
      <p><strong>Owner:</strong> {workbook.ownerEmail}</p>
      <p><strong>Access Type:</strong> {workbook.accessType}</p>
      <p><strong>Created At:</strong> {new Date(workbook.createdAt).toLocaleDateString()}</p>

      {isOwner && (
        <div className="detail-section">
          <h2>Workplace Entries</h2>
          <Link to={`/workbooks/${id}/workplaces/new`} className="add-button">Add New Workplace</Link>
          {workplaces.length === 0 ? (
            <p>No workplace entries yet.</p>
          ) : (
            <>
              <ul className="detail-list">
                {workplaces.map((workplace) => (
                  <WorkplaceItem
                    key={workplace.id}
                    workplace={workplace}
                    isOwner={isOwner}
                    onEdit={(workplaceId) => navigate(`/workbooks/${id}/workplaces/${workplaceId}/edit`)}
                    onDelete={handleDeleteWorkplace}
                  />
                ))}
              </ul>
              <div className="pagination">
                <button onClick={() => setWorkplacePage(workplacePage - 1)} disabled={workplacePage === 0}>Previous</button>
                <span>Page {workplacePage + 1} of {totalWorkplacePages}</span>
                <button onClick={() => setWorkplacePage(workplacePage + 1)} disabled={workplacePage + 1 >= totalWorkplacePages}>Next</button>
              </div>
            </>
          )}
        </div>
      )}

      {isOwner && (
        <div className="detail-section">
          <h2>Shared With</h2>
          <Link to={`/workbooks/${id}/share`} className="add-button">Share Workbook</Link>
          {shares.length === 0 ? (
            <p>This workbook is not shared with anyone.</p>
          ) : (
            <ul className="detail-list">
              {shares.map((share) => (
                <li key={share.id} className="detail-list-item">
                  <p><strong>User:</strong> {share.sharedWithEmail}</p>
                  <div className="item-actions">
                    <button onClick={() => handleUnshareWorkbook(share.id)} className="delete-button">Unshare</button>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}

      {!isOwner && (
        <div className="detail-section">
          <h2>Workplace Entries (Read-Only)</h2>
          {workplaces.length === 0 ? (
            <p>No workplace entries yet.</p>
          ) : (
            <>
              <ul className="detail-list">
                {workplaces.map((workplace) => (
                  <WorkplaceItem
                    key={workplace.id}
                    workplace={workplace}
                    isOwner={isOwner} // Pass false for read-only view
                  />
                ))}
              </ul>
              <div className="pagination">
                <button onClick={() => setWorkplacePage(workplacePage - 1)} disabled={workplacePage === 0}>Previous</button>
                <span>Page {workplacePage + 1} of {totalWorkplacePages}</span>
                <button onClick={() => setWorkplacePage(workplacePage + 1)} disabled={workplacePage + 1 >= totalWorkplacePages}>Next</button>
              </div>
            </>
          )}
        </div>
      )}
    </div>
  );
};

export default WorkbookDetail;