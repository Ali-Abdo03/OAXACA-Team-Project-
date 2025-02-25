import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import "./Navbar.css"; 
import "./styles.css"; 

function Navbar() {
  const location = useLocation(); // Get current route

  // Apply different navbar classes based on the page
  const navbarClass = location.pathname === "/orderPage" ? "navbar navbar-dark" : "navbar navbar-light";

  return (
    <nav className={navbarClass}>
      <ul className="nav-links">
        <li><Link to="/">Home</Link></li>
        <li><Link to="/orderPage">Order Page</Link></li>
        <li><Link to="/checkout">Checkout</Link></li>
      </ul>
    </nav>
  );
}

export default Navbar;
