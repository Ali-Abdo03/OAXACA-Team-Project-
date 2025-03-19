import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import "./Navbar.css";
import "./styles.css";
import logo from "./OaxacaLogo.png";

function Navbar() {
    const location = useLocation(); // Get current route

    // Apply different navbar classes based on the page
    const navbarClass = location.pathname === "/menu" ? "navbar navbar-dark" : "navbar navbar-light";

    return (
        <nav className={navbarClass}>
            <div className="nav-left">
           
                {/* Menu icon for mobile navigation */}
                <div className="menu-icon">
                    <i className="fas fa-bars"></i> {/* FontAwesome Icon or Custom */}
                </div>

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
                        <li><Link to="/waiter/menu">Waiter</Link></li>
                        <li><Link to="/kitchen-staff">Kitchen Staff</Link></li>
                    </ul>
                </div>
            )}
        </nav>
    );
}

export default Navbar;
