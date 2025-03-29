import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import "./Navbar.css";
import "./styles.css";
import logo from "./OaxacaLogo.png";
import { useNavigate } from "react-router-dom"
import { useState } from "react";
import LoginPopup from './LoginPopup';

function Navbar() {
    const location = useLocation(); // Get current route
    const [showWaiterPopup, setShowWaiterPopup] = useState(false);
    const [showKitchenPopup, setShowKitchenPopup] = useState(false);
    const navigate = useNavigate()

    const handleWaiterLoginSuccess = (userData) => {
        setShowWaiterPopup(false)
        navigate("/waiter/menu")
    }

    const handleKitchenLoginSuccess = (userData) => {
        setShowKitchenPopup(false)
        navigate("/kitchen-staff")
    }

    // Apply different navbar classes based on the page
    const navbarClass = location.pathname === "/menu" ? "navbar navbar-dark" : "navbar navbar-light";

    return (
        <nav className={navbarClass}>
            <div className="nav-left">
                <ul className="nav-links">
                    <li><Link to="/">Home</Link></li>
                    <li><Link to="/menu">Menu</Link></li>
                    <li><Link to="/checkout">Checkout</Link></li>
                </ul>
            </div>
            {/* OaxacaLogo */}
            <div className="nav-center">
                   <Link to="/">
                <img src={logo} alt="Restaurant Logo" style={{ height: "75px", width: "100" }} />
                </Link>
            </div>
            {location.pathname === '/' && (
                <div className="nav-right">
                    <ul className="nav-links">
                        <li>
                            <Link 
                                to="#" 
                                className="navbar-link" 
                                onClick={(e) => {
                                    e.preventDefault(); // Prevent navigation
                                    setShowWaiterPopup(true); // Show the popup
                                }}
                            >
                                Waiter
                            </Link>
                        </li>
                        <li>
                            <Link 
                                to="#"
                                className="navbar-link" 
                                onClick={(e) => {
                                    e.preventDefault(); // Prevent navigation
                                    setShowKitchenPopup(true); // Show the popup
                                }}
                            >
                                Kitchen Staff
                            </Link>
                        </li>
                    </ul>
                </div>
            )}
            {/* Waiter Login Popup */}
            {showWaiterPopup && (
            <LoginPopup
                title="Waiter Login"
                role="waiter"
                onClose={() => setShowWaiterPopup(false)} // Close on cancel
                onLogin={handleWaiterLoginSuccess}
            />
            )}

            {/* Kitchen staff Login Popup */}
            {showKitchenPopup && (
            <LoginPopup
                title="Kitchen Staff Login"
                role="kitchen"
                onClose={() => setShowKitchenPopup(false)} // Close on cancel
                onLogin={handleKitchenLoginSuccess}
            />
            )}
        </nav>
    );
}

export default Navbar;
