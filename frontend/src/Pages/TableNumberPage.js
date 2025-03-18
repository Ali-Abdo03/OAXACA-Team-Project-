"use client"

import { useState } from "react"
import { useNavigate } from "react-router-dom"

const TableNumberPage = () => {
  const [tableNumber, setTableNumber] = useState("")
  const [error, setError] = useState("")
  const navigate = useNavigate()

  const handleSubmit = (e) => {
    e.preventDefault()

    // Validate table number
    const tableNum = Number.parseInt(tableNumber)
    if (!tableNumber || isNaN(tableNum) || tableNum <= 0) {
      setError("Please enter a valid table number")
      return
    }

    // Save table number to localStorage
    localStorage.setItem("tableNumber", tableNumber)

    // Redirect to menu page
    navigate("/menu")
  }

  return (
    <div className="table-number-container">
      <div className="table-number-card">
        <h1>Welcome to Our Restaurant</h1>
        <p>Please enter your table number to continue</p>

        {error && <div className="error-message">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="input-group">
            <label htmlFor="tableNumber">Table Number</label>
            <input
              type="number"
              id="tableNumber"
              value={tableNumber}
              onChange={(e) => setTableNumber(e.target.value)}
              placeholder="Enter table number"
              min="1"
            />
          </div>

          <button type="submit" className="submit-button">
            Continue to Menu
          </button>
        </form>
      </div>
    </div>
  )
}

export default TableNumberPage

