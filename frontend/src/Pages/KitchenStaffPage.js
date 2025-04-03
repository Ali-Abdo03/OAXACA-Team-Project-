"use client"

import { useState, useEffect } from "react"

const KitchenStaffPage = () => {
  const [pendingOrders, setPendingOrders] = useState([])
  const [confirmedOrders, setConfirmedOrders] = useState([])
  const [readyOrders, setReadyOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [notificationSent, setNotificationSent] = useState({})
  const [activeTab, setActiveTab] = useState("pending")
  const [confirmationDialog, setConfirmationDialog] = useState({ show: false, orderId: null })
  const [notifyDialog, setNotifyDialog] = useState({ show: false, orderId: null })
  const [apiBaseUrl, setApiBaseUrl] = useState("http://localhost:8080")

  const [tick, setTick] = useState(0)

  function formatDuration(startTime) {
    if (!startTime) return "N/A"
    const now = Date.now()
    const start = new Date(startTime).getTime()
    const diffMs = now - start
    if (diffMs < 0) return "N/A"

    const seconds = Math.floor(diffMs / 1000) % 60
    const minutes = Math.floor(diffMs / (1000 * 60)) % 60
    const hours = Math.floor(diffMs / (1000 * 60 * 60))

    if (hours > 0) {
      return `${hours}h ${minutes}m ${seconds}s`
    } else if (minutes > 0) {
      return `${minutes}m ${seconds}s`
    } else {
      return `${seconds}s`
    }
  }

  // Existing useEffect for fetching orders, plus a new interval to update time displays
  useEffect(() => {
    // Fetch orders immediately
    fetchOrders()

    // Refresh orders at fixed time interval
    const fetchInterval = setInterval(fetchOrders, 10000)

    // Re-render at fixed time interval
    const renderInterval = setInterval(() => {
      setTick((prev) => prev + 1)
    }, 10000)

    return () => {
      clearInterval(fetchInterval)
      clearInterval(renderInterval)
    }
  }, [])

  const fetchOrders = async () => {
    setLoading(true)
    setError(null)
    try {
      // Fetch pending orders
      const pendingResponse = await fetch(`${apiBaseUrl}/kitchen/pending-orders`)
      if (!pendingResponse.ok) throw new Error("Failed to fetch pending orders")
      const pendingData = await pendingResponse.json()
      setPendingOrders(pendingData)

      // Fetch confirmed orders
      const confirmedResponse = await fetch(`${apiBaseUrl}/kitchen/confirmed-orders`)
      if (!confirmedResponse.ok) throw new Error("Failed to fetch confirmed orders")
      const confirmedData = await confirmedResponse.json()
      setConfirmedOrders(confirmedData)

      // Fetch ready orders
      const readyResponse = await fetch(`${apiBaseUrl}/kitchen/ready-orders`)
      if (!readyResponse.ok) throw new Error("Failed to fetch ready orders")
      const readyData = await readyResponse.json()
      setReadyOrders(readyData)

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
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ orderItemId, available }),
      })
      if (!response.ok) throw new Error("Failed to update item availability")

      setPendingOrders(
        pendingOrders.map((order) =>
          order.id === orderId
            ? {
                ...order,
                items: order.items.map((item) =>
                  item.id === orderItemId ? { ...item, availabilityConfirmed: available } : item
                ),
              }
            : order
        )
      )
    } catch (error) {
      console.error("Error updating item availability:", error)
      alert("Failed to update item availability. Please try again.")
    }
  }

  const handleConfirmOrder = (orderId) => setConfirmationDialog({ show: true, orderId })

  const confirmOrder = async () => {
    const { orderId } = confirmationDialog
    try {
      const order = pendingOrders.find((o) => o.id === orderId)
      if (!order) throw new Error("Order not found")

      const itemAvailabilities = order.items.map((item) => ({
        orderItemId: item.id,
        available: item.availabilityConfirmed || false,
      }))

      const response = await fetch(`${apiBaseUrl}/kitchen/confirm-order`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ orderId, itemAvailabilities }),
      })
      if (!response.ok) {
        const errorData = await response.json()
        throw new Error(errorData.message || "Failed to confirm order")
      }

      fetchOrders()
    } catch (error) {
      console.error("Error confirming order:", error)
      alert(`Failed to confirm order: ${error.message}`)
    } finally {
      setConfirmationDialog({ show: false, orderId: null })
    }
  }

  const handleStartPreparing = async (orderId) => {
    try {
      const response = await fetch(`${apiBaseUrl}/kitchen/${orderId}/prepare`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
      })
      if (!response.ok) throw new Error("Failed to start preparing order")

      fetchOrders()
    } catch (error) {
      console.error("Error starting preparation:", error)
      alert("Failed to start preparing order. Please try again.")
    }
  }

  const handleNotifyWaiter = (orderId) => setNotifyDialog({ show: true, orderId })

  const notifyWaiter = async () => {
    const { orderId } = notifyDialog
    try {
      const response = await fetch(`${apiBaseUrl}/kitchen/${orderId}/notify-ready`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
      })
      if (!response.ok) throw new Error("Failed to notify waiter")

      setNotificationSent((prev) => ({ ...prev, [orderId]: true }))

      const successMessage = document.createElement("div")
      successMessage.className = "notification-success"
      successMessage.textContent = "Waiter has been notified!"
      document.body.appendChild(successMessage)
      setTimeout(() => document.body.removeChild(successMessage), 3000)
    } catch (error) {
      console.error("Error notifying waiter:", error)
      alert("Failed to notify waiter. Please try again.")
    } finally {
      setNotifyDialog({ show: false, orderId: null })
    }
  }

  const formatDate = (dateString) =>
    new Date(dateString).toLocaleString() || dateString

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
        <button
          className={`tab-button ${activeTab === "ready" ? "active" : ""}`}
          onClick={() => setActiveTab("ready")}
        >
          Ready Orders ({readyOrders.length})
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
                    <p><strong>Table:</strong> {order.tableNumber || "N/A"}</p>

                    {/* ADDED: show how long since order was placed */}
                    <p><strong>Time since ordered:</strong> {formatDuration(order.orderDate)}</p>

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
                                <span>{item.availabilityConfirmed ? "Yes" : "No"}</span>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                    <p><strong>Total:</strong> £{order.totalPrice.toFixed(2)}</p>
                  </div>
                  <div className="order-actions">
                    <button onClick={() => handleConfirmOrder(order.id)}>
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
                    <p><strong>Table:</strong> {order.tableNumber || "N/A"}</p>
                    <p><strong>Confirmed:</strong> {formatDate(order.confirmedTime)}</p>

                    {/* ADDED: show how long since order was confirmed */}
                    <p><strong>Time Since Confirmed:</strong> {formatDuration(order.confirmedTime)}</p>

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
                    <p><strong>Total:</strong> £{order.totalPrice.toFixed(2)}</p>
                  </div>
                  <div className="order-actions">
                    <button onClick={() => handleStartPreparing(order.id)}>
                      Start Preparing
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {activeTab === "ready" && (
        <div className="orders-section">
          <h2>Orders Ready for Pickup</h2>
          {readyOrders.length === 0 ? (
            <div className="no-orders-message">
              <p>No orders are ready for pickup.</p>
            </div>
          ) : (
            <div className="orders-grid">
              {readyOrders.map((order) => (
                <div key={order.id} className="order-card ready">
                  <div className="order-header">
                    <h3 className="order-title">Order #{order.id}</h3>
                    <span className="order-date">{formatDate(order.orderDate)}</span>
                  </div>
                  <div className="order-details">
                    <p><strong>Table:</strong> {order.tableNumber || "N/A"}</p>
                    <p><strong>Confirmed:</strong> {formatDate(order.confirmedTime)}</p>
                    <p><strong>Ready:</strong> {formatDate(order.readyTime)}</p>

                    {/* ADDED: show how long since order was ready */}
                    <p><strong>Time Since Ready:</strong> {formatDuration(order.readyTime)}</p>

                    <div className="order-items">
                      <h4>Items:</h4>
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
                    <p><strong>Total:</strong> £{order.totalPrice.toFixed(2)}</p>
                  </div>
                  <div className="order-actions">
                    <button
                      onClick={() => handleNotifyWaiter(order.id)}
                      disabled={notificationSent[order.id]}
                    >
                      {notificationSent[order.id] ? "Waiter Notified" : "Notify Waiter"}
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
              <button onClick={() => setConfirmationDialog({ show: false, orderId: null })}>
                Cancel
              </button>
              <button onClick={confirmOrder}>Confirm Order</button>
            </div>
          </div>
        </div>
      )}

      {notifyDialog.show && (
        <div className="notification-overlay">
          <div className="notification-dialog">
            <h3>Notify Waiter</h3>
            <p>Are you sure you want to notify the waiter that this order is ready?</p>
            <div className="notification-actions">
              <button onClick={() => setNotifyDialog({ show: false, orderId: null })}>
                Cancel
              </button>
              <button onClick={notifyWaiter}>Notify Waiter</button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default KitchenStaffPage
