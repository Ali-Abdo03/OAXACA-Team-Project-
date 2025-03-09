import React, { useState } from "react";
import { NavLink } from "react-router-dom";
import "./styles.css";

const WaiterDashboardLayout = ({ children }) => {
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);

  const toggleSidebar = () => {
    setIsSidebarOpen(!isSidebarOpen);
  };

  return (
    <div className="waiter-dashboard-layout">
      {/* Toggle Button (Tacos Icon) */}
      {!isSidebarOpen && (
        <button className="sidebar-toggle" onClick={toggleSidebar}>
          🌮
        </button>
      )}

      {/* Sidebar */}
      <div className={`sidebar ${isSidebarOpen ? "open" : ""}`}>
        {isSidebarOpen && (
          <button className="close-button" onClick={toggleSidebar}>
            ✖
          </button>
        )}
        <h2 className="sidebar-title">Waiter Dashboard</h2>
        <ul className="sidebar-menu">
          <li>
            <NavLink
              to="/waiter/menu"
              className={({ isActive }) => (isActive ? "sidebar-link active" : "sidebar-link")}
            >
              Menu Page
            </NavLink>
          </li>
          <li>
            <NavLink
              to="/waiter/adjusting-menu"
              className={({ isActive }) => (isActive ? "sidebar-link active" : "sidebar-link")}
            >
              Adjusting Menu
            </NavLink>
          </li>
          <li>
            <NavLink
              to="/waiter/availability"
              className={({ isActive }) => (isActive ? "sidebar-link active" : "sidebar-link")}
              onClick={() => console.log("Navigating to Availability")}
            >
              Availability
            </NavLink>
          </li>
          <li>
            <NavLink
              to="/waiter/status-of-orders"
              className={({ isActive }) => (isActive ? "sidebar-link active" : "sidebar-link")}
              onClick={() => console.log("Navigating to Status of Orders")}
            >
              Status of Orders
            </NavLink>
          </li>
          <li>
            <NavLink
              to="/waiter/notifications"
              className={({ isActive }) => (isActive ? "sidebar-link active" : "sidebar-link")}
              onClick={() => console.log("Navigating to Notifications")}
            >
              Notifications
            </NavLink>
          </li>
        </ul>
      </div>

      {/* Main Content */}
      <div className="main-content">
        {children}
      </div>
    </div>
  );
};

export default WaiterDashboardLayout;