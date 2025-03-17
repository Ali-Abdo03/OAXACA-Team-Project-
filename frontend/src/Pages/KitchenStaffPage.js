"use client"

import { useState, useEffect } from "react"

const KitchenStaffPage = () => {
  const [pendingOrders, setPendingOrders] = useState([])
  const [confirmedOrders, setConfirmedOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [activeTab, setActiveTab] = useState("pending")
  const [confirmationDialog, setConfirmationDialog] = useState({ show: false, orderId: null })
  const [apiBaseUrl, setApiBaseUrl] = useState("http://localhost:8080")

  useEffect(() => {
    fetchOrders()
    const interval = setInterval(fetchOrders, 30000) // Refresh every 30 seconds
    return () => clearInterval(interval) // Cleanup on unmount
  }, [])

  const fetchOrders = async () => {
    setLoading(true)
    setError(null)
    try {
      // Fetch pending orders
      console.log("Fetching pending orders from:", `${apiBaseUrl}/kitchen/pending-orders`)
      const pendingResponse = await fetch(`${apiBaseUrl}/kitchen/pending-orders`)
      if (!pendingResponse.ok) {
        throw new Error("Failed to fetch pending orders")
      }
      const pendingData = await pendingResponse.json()
      setPendingOrders(pendingData)

      // Fetch confirmed orders
      console.log("Fetching confirmed orders from:", `${apiBaseUrl}/kitchen/confirmed-orders`)
      const confirmedResponse = await fetch(`${apiBaseUrl}/kitchen/confirmed-orders`)
      if (!confirmedResponse.ok) {
        throw new Error("Failed to fetch confirmed orders")
      }
      const confirmedData = await confirmedResponse.json()
      console.log("Confirmed orders data:", confirmedData)
      setConfirmedOrders(confirmedData)

      setLoading(false)
    } catch (error) {
      console.error("Error fetching orders:", error)
      setError("Failed to load orders. Please try again.")
      setLoading(false)
    }
  }

  const handleItemAvailabilityChange = async (orderId, orderItemId, available) => {
    try {
      const response = await fetch(`${apiBaseUrl}/kitchen/item-availability`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          orderItemId: orderItemId,
          available: available,
        }),
      })

      if (!response.ok) {
        throw new Error("Failed to update item availability")
      }

      // Update local state to reflect the change
      setPendingOrders(
        pendingOrders.map((order) => {
          if (order.id === orderId) {
            const updatedItems = order.items.map((item) => {
              if (item.id === orderItemId) {
                return { ...item, availabilityConfirmed: available }
              }
              return item
            })
            return { ...order, items: updatedItems }
          }
          return order
        }),
      )
    } catch (error) {
      console.error("Error updating item availability:", error)
      alert("Failed to update item availability. Please try again.")
    }
  }

  const handleConfirmOrder = async (orderId) => {
    // Show confirmation dialog
    setConfirmationDialog({ show: true, orderId })
  }

  const confirmOrder = async () => {
    const orderId = confirmationDialog.orderId
    try {
      // Get the current order from state
      const order = pendingOrders.find((o) => o.id === orderId)
      if (!order) {
        throw new Error("Order not found")
      }

      // Prepare the item availabilities
      const itemAvailabilities = order.items.map((item) => ({
        orderItemId: item.id,
        available: item.availabilityConfirmed || false,
      }))

      console.log("Confirming order with data:", {
        orderId: orderId,
        itemAvailabilities: itemAvailabilities,
      })

      const response = await fetch(`${apiBaseUrl}/kitchen/confirm-order`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          orderId: orderId,
          itemAvailabilities: itemAvailabilities,
        }),
      })

      if (!response.ok) {
        const errorData = await response.json()
        throw new Error(errorData.message || "Failed to confirm order")
      }

      // Refresh orders after confirmation
      fetchOrders()
    } catch (error) {
      console.error("Error confirming order:", error)
      alert(`Failed to confirm order: ${error.message}`)
    } finally {
      // Hide the confirmation dialog
      setConfirmationDialog({ show: false, orderId: null })
    }
  }

  const handleStartPreparing = async (orderId) => {
    try {
      const response = await fetch(`${apiBaseUrl}/kitchen/${orderId}/prepare`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
      })

      if (!response.ok) {
        throw new Error("Failed to start preparing order")
      }

      // Refresh orders after starting preparation
      fetchOrders()
    } catch (error) {
      console.error("Error starting preparation:", error)
      alert("Failed to start preparing order. Please try again.")
    }
  }

  const formatDate = (dateString) => {
    try {
      return new Date(dateString).toLocaleString()
    } catch (e) {
      return dateString
    }
  }

  if (loading && pendingOrders.length === 0 && confirmedOrders.length === 0) {
    return <div className="loading-container">Loading orders...</div>
  }

  if (error) {
    return (
      <div className="error-container">
        <p>{error}</p>
        <button className="refresh-button" onClick={fetchOrders}>
          Try Again
        </button>
      </div>
    )
  }

  return (
    <div className="kitchen-staff-container">
      <h1 className="page-title">Kitchen Staff Dashboard</h1>

      <div className="tabs-container">
        <button
          className={`tab-button ${activeTab === "pending" ? "active" : ""}`}
          onClick={() => setActiveTab("pending")}
        >
          Pending Orders ({pendingOrders.length})
        </button>
        <button
          className={`tab-button ${activeTab === "confirmed" ? "active" : ""}`}
          onClick={() => setActiveTab("confirmed")}
        >
          Confirmed Orders ({confirmedOrders.length})
        </button>
      </div>

      <button className="refresh-button" onClick={fetchOrders}>
        Refresh Orders
      </button>

      {activeTab === "pending" && (
        <div className="orders-section">
          <h2>Orders Awaiting Confirmation</h2>
          {pendingOrders.length === 0 ? (
            <div className="no-orders-message">
              <p>No pending orders to confirm.</p>
            </div>
          ) : (
            <div className="orders-grid">
              {pendingOrders.map((order) => (
                <div key={order.id} className="order-card">
                  <div className="order-header">
                    <h3 className="order-title">Order #{order.id}</h3>
                    <span className="order-date">{formatDate(order.orderDate)}</span>
                  </div>
                  <div className="order-details">
                    <p className="table-number">
                      <strong>Table:</strong> {order.tableNumber || "N/A"}
                    </p>
                    <div className="order-items">
                      <h4>Items to Confirm:</h4>
                      <table className="items-table">
                        <thead>
                          <tr>
                            <th>Item</th>
                            <th>Qty</th>
                            <th>Available?</th>
                          </tr>
                        </thead>
                        <tbody>
                          {order.items.map((item) => (
                            <tr key={item.id}>
                              <td>{item.menuItem.name}</td>
                              <td>{item.quantity}</td>
                              <td>
                                <div className="availability-toggle">
                                  <label className="switch">
                                    <input
                                      type="checkbox"
                                      checked={item.availabilityConfirmed || false}
                                      onChange={(e) =>
                                        handleItemAvailabilityChange(order.id, item.id, e.target.checked)
                                      }
                                    />
                                    <span className="slider round"></span>
                                  </label>
                                  <span className="availability-label">
                                    {item.availabilityConfirmed ? "Yes" : "No"}
                                  </span>
                                </div>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                    <p className="order-total">
                      <strong>Total:</strong> £{order.totalPrice.toFixed(2)}
                    </p>
                  </div>
                  <div className="order-actions">
                    <button className="confirm-button" onClick={() => handleConfirmOrder(order.id)}>
                      Confirm Order
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {activeTab === "confirmed" && (
        <div className="orders-section">
          <h2>Confirmed Orders Ready to Prepare</h2>
          {confirmedOrders.length === 0 ? (
            <div className="no-orders-message">
              <p>No confirmed orders to prepare.</p>
            </div>
          ) : (
            <div className="orders-grid">
              {confirmedOrders.map((order) => (
                <div key={order.id} className="order-card confirmed">
                  <div className="order-header">
                    <h3 className="order-title">Order #{order.id}</h3>
                    <span className="order-date">{formatDate(order.orderDate)}</span>
                  </div>
                  <div className="order-details">
                    <p className="table-number">
                      <strong>Table:</strong> {order.tableNumber || "N/A"}
                    </p>
                    <p className="confirmed-time">
                      <strong>Confirmed:</strong> {formatDate(order.confirmedTime)}
                    </p>
                    <div className="order-items">
                      <h4>Items to Prepare:</h4>
                      <table className="items-table">
                        <thead>
                          <tr>
                            <th>Item</th>
                            <th>Qty</th>
                          </tr>
                        </thead>
                        <tbody>
                          {order.items.map((item) => (
                            <tr key={item.id}>
                              <td>{item.menuItem.name}</td>
                              <td>{item.quantity}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                    <p className="order-total">
                      <strong>Total:</strong> £{order.totalPrice.toFixed(2)}
                    </p>
                  </div>
                  <div className="order-actions">
                    <button className="prepare-button" onClick={() => handleStartPreparing(order.id)}>
                      Start Preparing
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {confirmationDialog.show && (
        <div className="confirmation-overlay">
          <div className="confirmation-dialog">
            <h3>Confirm Order</h3>
            <p>Are you sure all items are available and you want to confirm this order?</p>
            <div className="confirmation-actions">
              <button className="cancel-action" onClick={() => setConfirmationDialog({ show: false, orderId: null })}>
                Cancel
              </button>
              <button className="confirm-action" onClick={confirmOrder}>
                Confirm Order
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default KitchenStaffPage

