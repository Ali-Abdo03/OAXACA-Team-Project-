import React, { useState } from "react";
import "./TableNumberPopUp.css"; // Add custom styles

const TableNumberPopUp = ({ isOpen, onClose, onSave }) => {
  const [tableNumber, setTableNumber] = useState("");

  const handleSave = () => {
    if (!tableNumber || isNaN(Number.parseInt(tableNumber)) || Number.parseInt(tableNumber) <= 0) {
      alert("Please enter a valid table number");
      return;
    }
    onSave(tableNumber);
    onClose();
  };

  if (!isOpen) return null;

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <h3>Change Table Number</h3>
        <input
          type="number"
          min="1"
          value={tableNumber}
          onChange={(e) => setTableNumber(e.target.value)}
          placeholder="Enter table number"
          className="modal-input"
        />
        <div className="modal-actions">
          <button onClick={handleSave} className="save-button">Save</button>
          <button onClick={onClose} className="cancel-button">Cancel</button>
        </div>
      </div>
    </div>
  );
};

export default TableNumberPopUp;
