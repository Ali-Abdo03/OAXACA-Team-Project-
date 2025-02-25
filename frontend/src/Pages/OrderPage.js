import React from 'react';
import '.././OrderPage.css';

const OrderPage = () => {
  return (
    <div className="container">
      <div className="side customer">
        <h2>Customer</h2>
        <p>
          Welcome to our restaurant! You can browse our menu and place your
          order directly from here. Our selection features delicious meals that
          are sure to satisfy your cravings. Just click the button below to
          explore our full menu.
        </p>
        <a href="http://localhost:8080/menu" className="button" target="_blank" rel="noopener noreferrer">
          Go to Menu
        </a>
      </div>

      <div className="side waiter">
        <h2>Waiter</h2>
        <p>
          As a waiter, you have access to the order dashboard where you can
          manage customer orders, check table statuses, and keep everything
          running smoothly. Click the button below to access the waiter
          dashboard.
        </p>
        <a href="http://localhost:8080/waiter" className="button" target="_blank" rel="noopener noreferrer">
          Waiter Dashboard
        </a>
      </div>

      <div className="footer">
        <p>
          Need help? <a href="#">Contact Support</a> | <a href="#">Terms & Conditions</a>
        </p>
      </div>
    </div>
  );
};

export default OrderPage;
