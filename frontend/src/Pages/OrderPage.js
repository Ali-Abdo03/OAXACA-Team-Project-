"use client"

import { useState } from "react"
import { useNavigate } from "react-router-dom"
import ".././OrderPage.css"
import LoginPopup from "../components/LoginPopup"

const OrderPage = () => {
  const [showWaiterPopup, setShowWaiterPopup] = useState(false)
  const [showKitchenPopup, setShowKitchenPopup] = useState(false)
  const navigate = useNavigate()

  const handleWaiterLoginSuccess = (userData) => {
    setShowWaiterPopup(false)
    navigate("/waiter/menu")
  }

  const handleKitchenLoginSuccess = (userData) => {
    setShowKitchenPopup(false)
    navigate("/kitchen-staff")
  }

  return (
    <div className="container">
      <div className="containers">
        <div className="side customer">
          <div className="content">
            <h2>Customer</h2>
            <p>
              Welcome to our restaurant! You can browse our menu and place your order directly from here. Our selection
              features delicious meals that are sure to satisfy your cravings.
            </p>
            <a href="/menu" className="button">
              Go to Menu
            </a>
          </div>
        </div>

        <div className="side waiter">
          <div className="content">
            <h2>Waiter</h2>
            <p>
              As a waiter, you have access to the order dashboard where you can manage customer orders, check table
              statuses, and keep everything running smoothly.
            </p>
            <button
              className="button"
              onClick={() => setShowWaiterPopup(true)} // Show waiter popup on click
            >
              Waiter Dashboard
            </button>
          </div>
        </div>

        <div className="side kitchen">
          <div className="content">
            <h2>Kitchen Staff</h2>
            <p>
              As a kitchen staff member, you have access to the order dashboard where you can manage customer orders,
              notify waiters when an order is ready and track how long it takes.
            </p>
            <button
              className="button"
              onClick={() => setShowKitchenPopup(true)} // Show kitchen popup on click
            >
              Kitchen Staff
            </button>
          </div>
        </div>
      </div>

      <div className="footer">
        <p>
          Need help? <a href="#">Contact Support</a> | <a href="#">Terms & Conditions</a>
        </p>
      </div>

      {showWaiterPopup && (
        <LoginPopup
          title="Waiter Login"
          role="waiter"
          onClose={() => setShowWaiterPopup(false)}
          onLogin={handleWaiterLoginSuccess}
        />
      )}

      {showKitchenPopup && (
        <LoginPopup
          title="Kitchen Staff Login"
          role="kitchen"
          onClose={() => setShowKitchenPopup(false)}
          onLogin={handleKitchenLoginSuccess}
        />
      )}
    </div>
  )
}

export default OrderPage