"use client"

import { useState, useEffect } from "react"
import { useNavigate } from "react-router-dom"

const WaiterNotifications = () => {
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [apiBaseUrl, setApiBaseUrl] = useState("http://localhost:8080")
  const [showAlertForm, setShowAlertForm] = useState(false)
  const [alertFormData, setAlertFormData] = useState({
    tableNumber: "",
    message: "",
    orderId: "",
    priority: 2, // Default to medium priority
  })
  const navigate = useNavigate()

  useEffect(() => {
    fetchNotifications()
    const interval = setInterval(fetchNotifications, 10000) // Refresh every 10 seconds
    return () => clearInterval(interval) // Cleanup on unmount
  }, [])

  const fetchNotifications = async () => {
    setLoading(true)
    setError(null)
    try {
      const response = await fetch(`${apiBaseUrl}/notifications`)
      if (!response.ok) {
        throw new Error("Failed to fetch notifications")
      }
      const data = await response.json()
      setNotifications(data)
      setLoading(false)
    } catch (error) {
      console.error("Error fetching notifications:", error)
      setError("Failed to load notifications. Please try again.")
      setLoading(false)
    }
  }

  const markAsRead = async (id) => {
    try {
      const response = await fetch(`${apiBaseUrl}/notifications/${id}/read`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
      })

      if (!response.ok) {
        throw new Error("Failed to mark notification as read")
      }

      // Update local state
      setNotifications(
        notifications.map((notification) => (notification.id === id ? { ...notification, read: true } : notification)),
      )
    } catch (error) {
      console.error("Error marking notification as read:", error)
      alert("Failed to mark notification as read. Please try again.")
    }
  }

  const markAllAsRead = async () => {
    try {
      const response = await fetch(`${apiBaseUrl}/notifications/read-all`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
      })

      if (!response.ok) {
        throw new Error("Failed to mark all notifications as read")
      }

      // Update local state
      setNotifications(notifications.map((notification) => ({ ...notification, read: true })))
    } catch (error) {
      console.error("Error marking all notifications as read:", error)
      alert("Failed to mark all notifications as read. Please try again.")
    }
  }

  const deleteNotification = async (id) => {
    try {
      const response = await fetch(`${apiBaseUrl}/notifications/${id}`, {
        method: "DELETE",
        headers: {
          "Content-Type": "application/json",
        },
      })

      if (!response.ok) {
        throw new Error("Failed to delete notification")
      }

      // Update local state
      setNotifications(notifications.filter((notification) => notification.id !== id))
    } catch (error) {
      console.error("Error deleting notification:", error)
      alert("Failed to delete notification. Please try again.")
    }
  }

  const viewOrder = (orderId) => {
    navigate(`/orders/${orderId}`)
  }

  const formatDate = (dateString) => {
    try {
      return new Date(dateString).toLocaleString()
    } catch (e) {
      return dateString
    }
  }

  const getNotificationTypeLabel = (type) => {
    switch (type) {
      case "ORDER_READY":
        return "Order Ready"
      case "ORDER_CONFIRMED":
        return "Order Confirmed"
      case "ORDER_CANCELLED":
        return "Order Cancelled"
      case "WAITER_HELP":
        return "Waiter Help Needed"
      case "CUSTOMER_CALL":
        return "Customer Call"
      default:
        return type
    }
  }

  const getNotificationTypeClass = (type) => {
    switch (type) {
      case "ORDER_READY":
        return "order-ready"
      case "ORDER_CONFIRMED":
        return "order-confirmed"
      case "ORDER_CANCELLED":
        return "order-cancelled"
      case "WAITER_HELP":
        return "waiter-help"
      case "CUSTOMER_CALL":
        return "customer-call"
      default:
        return ""
    }
  }

  const handleAlertFormChange = (e) => {
    const { name, value } = e.target
    setAlertFormData({
      ...alertFormData,
      [name]: value,
    })
  }

  const handlePrioritySelect = (priority) => {
    setAlertFormData({
      ...alertFormData,
      priority,
    })
  }

  const handleAlertFormSubmit = async (e) => {
    e.preventDefault()
    try {
      const response = await fetch(`${apiBaseUrl}/notifications/waiter-help`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          tableNumber: Number.parseInt(alertFormData.tableNumber),
          message: alertFormData.message,
          orderId: alertFormData.orderId ? Number.parseInt(alertFormData.orderId) : null,
          priority: alertFormData.priority,
        }),
      })

      if (!response.ok) {
        throw new Error("Failed to create alert")
      }

      // Reset form and close it
      setAlertFormData({
        tableNumber: "",
        message: "",
        orderId: "",
        priority: 2,
      })
      setShowAlertForm(false)

      // Refresh notifications
      fetchNotifications()
    } catch (error) {
      console.error("Error creating alert:", error)
      alert("Failed to create alert. Please try again.")
    }
  }

  const unreadCount = notifications.filter((notification) => !notification.read).length

  if (loading && notifications.length === 0) {
    return <div className="loading-container">Loading notifications...</div>
  }

  if (error) {
    return (
      <div className="error-container">
        <p>{error}</p>
        <button className="refresh-button" onClick={fetchNotifications}>
          Try Again
        </button>
      </div>
    )
  }

  return (
    <div className="notifications-container">
      <h1 className="page-title">Waiter Notifications</h1>

      <div className="notifications-header">
        <div className="notification-count">
          Notifications <span>{unreadCount}</span>
        </div>
        <div className="notification-actions">
          <button className="create-alert-button" onClick={() => setShowAlertForm(true)}>
            Create Alert
          </button>
          <button className="mark-all-read-button" onClick={markAllAsRead} disabled={unreadCount === 0}>
            Mark All as Read
          </button>
          <button className="refresh-button" onClick={fetchNotifications}>
            Refresh
          </button>
        </div>
      </div>

      {notifications.length === 0 ? (
        <div className="no-notifications">
          <p>No notifications to display.</p>
        </div>
      ) : (
        <div className="notifications-list">
          {notifications.map((notification) => (
            <div
              key={notification.id}
              className={`notification-card ${notification.read ? "read" : ""} ${getNotificationTypeClass(
                notification.type,
              )}`}
            >
              <div className="notification-header">
                <div className="notification-type">{getNotificationTypeLabel(notification.type)}</div>
                <div className="notification-time">{formatDate(notification.createdAt)}</div>
              </div>
              <div className="notification-message">{notification.message}</div>
              {notification.tableNumber && (
                <div className="notification-order-info">
                  <p>
                    <strong>Table:</strong> {notification.tableNumber}
                  </p>
                </div>
              )}
              {notification.order && (
                <div className="notification-order-info">
                  <p>
                    <strong>Order ID:</strong> #{notification.order.id}
                  </p>
                  <p>
                    <strong>Table:</strong> {notification.order.tableNumber || "N/A"}
                  </p>
                  <p>
                    <strong>Status:</strong> {notification.order.status}
                  </p>
                  <p>
                    <strong>Total:</strong> £{notification.order.totalPrice.toFixed(2)}
                  </p>
                </div>
              )}
              <div className="notification-actions-row">
                <div className="notification-status">{notification.read ? "Read" : "Unread"}</div>
                <div className="notification-buttons">
                  {!notification.read && (
                    <button className="mark-read-button" onClick={() => markAsRead(notification.id)}>
                      Mark as Read
                    </button>
                  )}
                  {notification.order && (
                    <button className="view-order-button" onClick={() => viewOrder(notification.order.id)}>
                      View Order
                    </button>
                  )}
                  <button className="delete-button" onClick={() => deleteNotification(notification.id)}>
                    Delete
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {showAlertForm && (
        <div className="alert-form-overlay">
          <div className="alert-form">
            <h3>Create Waiter Alert</h3>
            <form onSubmit={handleAlertFormSubmit}>
              <div className="form-group">
                <label htmlFor="tableNumber">Table Number *</label>
                <input
                  type="number"
                  id="tableNumber"
                  name="tableNumber"
                  value={alertFormData.tableNumber}
                  onChange={handleAlertFormChange}
                  required
                  min="1"
                />
              </div>
              <div className="form-group">
                <label htmlFor="message">Message *</label>
                <textarea
                  id="message"
                  name="message"
                  value={alertFormData.message}
                  onChange={handleAlertFormChange}
                  required
                  placeholder="Describe the situation or help needed..."
                />
              </div>
              <div className="form-group">
                <label htmlFor="orderId">Order ID (Optional)</label>
                <input
                  type="number"
                  id="orderId"
                  name="orderId"
                  value={alertFormData.orderId}
                  onChange={handleAlertFormChange}
                  min="1"
                />
              </div>
              <div className="form-group">
                <label>Priority</label>
                <div className="priority-options">
                  <div
                    className={`priority-option low ${alertFormData.priority === 1 ? "selected" : ""}`}
                    onClick={() => handlePrioritySelect(1)}
                  >
                    Low
                  </div>
                  <div
                    className={`priority-option medium ${alertFormData.priority === 2 ? "selected" : ""}`}
                    onClick={() => handlePrioritySelect(2)}
                  >
                    Medium
                  </div>
                  <div
                    className={`priority-option high ${alertFormData.priority === 3 ? "selected" : ""}`}
                    onClick={() => handlePrioritySelect(3)}
                  >
                    High
                  </div>
                </div>
              </div>
              <div className="form-actions">
                <button type="button" className="cancel-button" onClick={() => setShowAlertForm(false)}>
                  Cancel
                </button>
                <button type="submit" className="submit-button">
                  Create Alert
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default WaiterNotifications
