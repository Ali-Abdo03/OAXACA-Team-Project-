"use client"

import { useState, useEffect } from "react"
import { useNavigate } from "react-router-dom"

export default function OrderStatusPage() {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [statusFilter, setStatusFilter] = useState("ALL")
  const [tableFilter, setTableFilter] = useState("")
  const [confirmDialog, setConfirmDialog] = useState({ show: false, orderId: null })
  const [recentlyCompletedOrders, setRecentlyCompletedOrders] = useState([])
  const [revertConfirmDialog, setRevertConfirmDialog] = useState({ show: false, orderId: null, prevStatus: null })
  const navigate = useNavigate()

  useEffect(() => {
    fetchOrders()
    const interval = setInterval(fetchOrders, 30000) // Refresh every 30 seconds
    return () => clearInterval(interval) // Cleanup on unmount
  }, [])

  // Clear recently completed orders when the component mounts
  useEffect(() => {
    // This will run only on initial page load/refresh
    setRecentlyCompletedOrders([])
  }, [])

  const fetchOrders = async () => {
    try {
      const response = await fetch("http://localhost:8080/orders")
      if (!response.ok) {
        throw new Error("Failed to fetch orders")
      }
      const data = await response.json()

      setOrders(data)
      setLoading(false)
    } catch (error) {
      console.error("Error fetching orders:", error)
      setError("Failed to load orders. Please try again.")
      setLoading(false)
    }
  }

  // Update the handleStatusUpdate function to use the correct DTO format
  const handleStatusUpdate = async (orderId, newStatus) => {
    try {
      // Send the status in the correct format for StatusUpdateRequest
      const response = await fetch(`http://localhost:8080/orders/${orderId}/status`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ status: newStatus }), // Match the StatusUpdateRequest DTO
      })

      if (!response.ok) {
        throw new Error("Failed to update order status")
      }

      // If the new status is COMPLETED, add the order ID to recently completed orders
      if (newStatus === "COMPLETED") {
        setRecentlyCompletedOrders((prev) => [...prev, orderId])
      }

      // Update local state
      setOrders((orders) => orders.map((order) => (order.id === orderId ? { ...order, status: newStatus } : order)))

      // Refresh orders to get updated data
      fetchOrders()
    } catch (error) {
      console.error("Error updating order status:", error)
      alert("Failed to update order status. Please try again.")
    }
  }

  const handleCancelOrder = async (orderId) => {
    // Show confirmation dialog
    setConfirmDialog({ show: true, orderId })
  }

  const confirmCancelOrder = async () => {
    const orderId = confirmDialog.orderId

    try {
      const response = await fetch(`http://localhost:8080/orders/${orderId}/cancel`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
      })

      if (!response.ok) {
        throw new Error("Failed to cancel order")
      }

      // Update local state
      setOrders((orders) => orders.map((order) => (order.id === orderId ? { ...order, status: "CANCELLED" } : order)))

      // Refresh orders to get updated data
      fetchOrders()
    } catch (error) {
      console.error("Error canceling order:", error)
      alert("Failed to cancel order. Please try again.")
    } finally {
      // Hide the confirmation dialog
      setConfirmDialog({ show: false, orderId: null })
    }
  }

  // Get the previous status for a given current status
  const getPreviousStatus = (currentStatus) => {
    switch (currentStatus) {
      case "PREPARING":
        return "PENDING"
      case "READY":
        return "PREPARING"
      case "COMPLETED":
        return "READY"
      default:
        return null
    }
  }

  // Handle reverting an order to its previous status
  const handleRevertStatus = (orderId, currentStatus) => {
    const prevStatus = getPreviousStatus(currentStatus)
    if (prevStatus) {
      setRevertConfirmDialog({ show: true, orderId, prevStatus })
    }
  }

  // Confirm and execute the status reversion
  const confirmRevertStatus = async () => {
    const { orderId, prevStatus } = revertConfirmDialog

    try {
      const response = await fetch(`http://localhost:8080/orders/${orderId}/status`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ status: prevStatus }),
      })

      if (!response.ok) {
        throw new Error("Failed to revert order status")
      }

      // If we're reverting from COMPLETED, remove from recently completed
      if (orders.find((o) => o.id === orderId)?.status === "COMPLETED") {
        setRecentlyCompletedOrders((prev) => prev.filter((id) => id !== orderId))
      }

      // Update local state
      setOrders((orders) => orders.map((order) => (order.id === orderId ? { ...order, status: prevStatus } : order)))

      // Refresh orders to get updated data
      fetchOrders()
    } catch (error) {
      console.error("Error reverting order status:", error)
      alert("Failed to revert order status. Please try again.")
    } finally {
      // Hide the confirmation dialog
      setRevertConfirmDialog({ show: false, orderId: null, prevStatus: null })
    }
  }

  const getStatusLabel = (status) => {
    switch (status) {
      case "PENDING":
        return "Pending"
      case "PREPARING":
        return "Preparing"
      case "READY":
        return "Ready to Serve"
      case "COMPLETED":
        return "Completed"
      case "CANCELLED":
        return "Cancelled"
      default:
        return status
    }
  }

  const getNextStatusButton = (order) => {
    switch (order.status) {
      case "PENDING":
        return (
          <button className="status-button prepare-button" onClick={() => handleStatusUpdate(order.id, "PREPARING")}>
            Start Preparing
          </button>
        )
      case "PREPARING":
        return (
          <button className="status-button ready-button" onClick={() => handleStatusUpdate(order.id, "READY")}>
            Mark as Ready
          </button>
        )
      case "READY":
        return (
          <button className="status-button complete-button" onClick={() => handleStatusUpdate(order.id, "COMPLETED")}>
            Complete Order
          </button>
        )
      default:
        return null
    }
  }

  const formatDate = (dateString) => {
    try {
      return new Date(dateString).toLocaleString()
    } catch (e) {
      return dateString
    }
  }

  // Filter orders based on current filters
  const filteredOrders = orders.filter((order) => {
    // Hide cancelled orders when viewing "ALL" orders
    if (statusFilter === "ALL" && order.status === "CANCELLED") {
      return false
    }

    // Hide completed orders when viewing "ALL" orders, but only if they weren't just completed in this session
    if (statusFilter === "ALL" && order.status === "COMPLETED" && !recentlyCompletedOrders.includes(order.id)) {
      return false
    }

    // Filter by status
    if (statusFilter !== "ALL" && order.status !== statusFilter) {
      return false
    }

    // Filter by table number
    if (tableFilter && order.tableNumber !== Number.parseInt(tableFilter)) {
      return false
    }

    return true
  })

  if (loading) return <div className="loading-container">Loading orders...</div>
  if (error) return <div className="error-container">{error}</div>

  return (
    <div className="order-status-container">
      <h1 className="page-title">Order Status Management</h1>

      <div className="filters-container">
        <div className="filter-group">
          <label htmlFor="status-filter">Filter by Status:</label>
          <select
            id="status-filter"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="filter-select"
          >
            <option value="ALL">All Active Orders</option>
            <option value="PENDING">Pending</option>
            <option value="PREPARING">Preparing</option>
            <option value="READY">Ready to Serve</option>
            <option value="COMPLETED">Completed</option>
            <option value="CANCELLED">Cancelled</option>
          </select>
        </div>

        <div className="filter-group">
          <label htmlFor="table-filter">Filter by Table:</label>
          <input
            id="table-filter"
            type="number"
            value={tableFilter}
            onChange={(e) => setTableFilter(e.target.value)}
            placeholder="Table #"
            className="filter-input"
          />
        </div>

        <button className="refresh-button" onClick={fetchOrders}>
          Refresh Orders
        </button>
      </div>

      {filteredOrders.length === 0 ? (
        <div className="no-orders-message">
          <p>No orders found matching your filters.</p>
        </div>
      ) : (
        <div className="orders-grid">
          {filteredOrders.map((order) => (
            <div key={order.id} className={`order-card status-${order.status.toLowerCase()}`}>
              <div className="order-header">
                <h2 className="order-title">Order #{order.id}</h2>
                <span className={`status-badge status-${order.status.toLowerCase()}`}>
                  {getStatusLabel(order.status)}
                </span>
                {/* Revert status button - only show for statuses that can be reverted */}
                {["PREPARING", "READY", "COMPLETED"].includes(order.status) && (
                  <button
                    className="revert-button"
                    onClick={() => handleRevertStatus(order.id, order.status)}
                    title={`Revert to ${getStatusLabel(getPreviousStatus(order.status))}`}
                  >
                    ↩
                  </button>
                )}
              </div>

              <div className="order-details">
                <p className="table-number">
                  <strong>Table:</strong> {order.tableNumber || "N/A"}
                </p>
                <p className="order-date">
                  <strong>Date:</strong> {formatDate(order.orderDate)}
                </p>

                <div className="order-items">
                  <h3 className="items-title">Items:</h3>
                  {order.items && order.items.length > 0 ? (
                    <div className="items-list">
                      {order.items.map((item, index) => {
                        // Extract menu item details safely
                        const menuItemName =
                          item.menuItem?.name ||
                          (item.menuItem && typeof item.menuItem === "object" ? "Menu Item" : "Unknown Item")

                        // Calculate price safely
                        const itemPrice = item.price || (item.menuItem && item.menuItem.price) || 0

                        const quantity = item.quantity || 1

                        return (
                          <div key={index} className="order-item">
                            <span className="item-quantity">{quantity}x</span>
                            <span className="item-name">{menuItemName}</span>
                            <span className="item-price">£{(itemPrice * quantity).toFixed(2)}</span>
                          </div>
                        )
                      })}
                    </div>
                  ) : (
                    <p className="no-items">No items</p>
                  )}
                </div>

                <p className="order-total">
                  <strong>Total:</strong> £{(order.totalPrice || 0).toFixed(2)}
                </p>
              </div>

              <div className="order-actions">
                {getNextStatusButton(order)}

                {["PENDING", "PREPARING", "READY"].includes(order.status) && (
                  <button className="status-button cancel-button" onClick={() => handleCancelOrder(order.id)}>
                    Cancel Order
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
      {confirmDialog.show && (
        <div className="confirmation-overlay">
          <div className="confirmation-dialog">
            <h3>Confirm Cancellation</h3>
            <p>Are you sure you want to cancel this order?</p>
            <div className="confirmation-actions">
              <button className="cancel-action" onClick={() => setConfirmDialog({ show: false, orderId: null })}>
                No, Keep Order
              </button>
              <button className="confirm-action" onClick={confirmCancelOrder}>
                Yes, Cancel Order
              </button>
            </div>
          </div>
        </div>
      )}
      {revertConfirmDialog.show && (
        <div className="confirmation-overlay">
          <div className="confirmation-dialog">
            <h3>Confirm Status Reversion</h3>
            <p>Are you sure you want to revert this order to {getStatusLabel(revertConfirmDialog.prevStatus)}?</p>
            <div className="confirmation-actions">
              <button
                className="cancel-action"
                onClick={() => setRevertConfirmDialog({ show: false, orderId: null, prevStatus: null })}
              >
                No, Keep Current Status
              </button>
              <button className="confirm-action" onClick={confirmRevertStatus}>
                Yes, Revert Status
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

