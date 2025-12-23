import React from 'react';

const WorkplaceItem = ({ workplace, onEdit, onDelete, isOwner }) => {
  return (
    <li className="detail-list-item">
      <div>
        <p><strong>Company:</strong> {workplace.companyName}</p>
        <p><strong>Position:</strong> {workplace.positionTitle}</p>
        <p><strong>Dates:</strong> {workplace.startDate} to {workplace.endDate || 'Present'}</p>
      </div>
      {isOwner && (
        <div className="item-actions">
          <button onClick={() => onEdit(workplace.id)} className="edit-button">Edit</button>
          <button onClick={() => onDelete(workplace.id)} className="delete-button">Delete</button>
        </div>
      )}
    </li>
  );
};

export default WorkplaceItem;