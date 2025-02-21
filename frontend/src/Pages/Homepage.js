// Homepage.jsx
import React from 'react';
import { Link } from 'react-router-dom';

const Homepage = () => {
  return (
    
    <div className="homepage">
      <div className="hero-section">
        <div className="hero-content">
          <div className="logo-container">
            <h1 className="restaurant-name">Oaxaca</h1>
            <p className="cuisine-type">MEXICAN CUISINE</p>
          </div>
          
          <div className="cta-section">
            <h2 className="main-cta">Felicidad en la Comida</h2>
          </div>

          <div className="location">
            <p>9 Victoria Road, London SW42 1BA</p>
          
          </div>
          
          <div className="powered-by">
            <p>Online ordering coming soon</p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Homepage;
  
