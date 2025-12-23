import React from 'react';
import { Link } from 'react-router-dom';

const WorkbookCard = ({ workbook, onDelete }) => {
  const isOwner = workbook.accessType === 'Owner';

  return (
    <div className="card">
      <h3>{workbook.name}</h3>
      <p><strong>Description:</strong> {workbook.description || 'N/A'}</p>
      <p><strong>Owner:</strong> {workbook.ownerEmail}</p>
      <p><strong>Access:</strong> {workbook.accessType}</p>
      <p><strong>Created:</strong> {new Date(workbook.createdAt).toLocaleDateString()}</p>
      <div className="card-actions">
        <Link to={`/workbooks/${workbook.id}`} className="view-button">View Details</Link>
        {isOwner && (
          <>
            <Link to={`/workbooks/${workbook.id}/edit`} className="edit-button">Edit</Link>
            <button onClick={() => onDelete(workbook.id)} className="delete-button">Delete</button>
            <Link to={`/workbooks/${workbook.id}/share`} className="share-button">Share</Link>
          </>
        )}
      </div>
    </div>
  );
};

export default WorkbookCard;