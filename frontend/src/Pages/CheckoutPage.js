import React, { useContext, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { CartContext } from '../CartContext';

const CheckoutPage = () => {
    const navigate = useNavigate();
    const { cart, removeFromCart, updateQuantity, getTotal, clearCart } = useContext(CartContext);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [error, setError] = useState(null);
    const [customerInfo, setCustomerInfo] = useState({
        name: '',
        email: '',
        phone: '',
        tableNumber: ''
    });

    const handleInputChange = (e) => {
        const { name, value } = e.target;

        // For tableNumber, only allow numeric input
        if (name === 'tableNumber' && value !== '' && !/^\d+$/.test(value)) {
            return; // Don't update state if input contains non-numeric characters
        }
        setCustomerInfo(prev => ({
            ...prev,
            [name]: value
        }));
    };

    const handleQuantityChange = (itemId, newQuantity) => {
        updateQuantity(itemId, parseInt(newQuantity));
    };

    const handleRemoveItem = (itemId) => {
        removeFromCart(itemId);
    };

    const handleSubmitOrder = async (e) => {
        e.preventDefault();
        setIsSubmitting(true);
        setError(null);

        if (cart.length === 0) {
            setError("Your cart is empty");
            setIsSubmitting(false);
            return;
        }

        try {
            const orderItems = cart.map(item=> ({
                menuItem:{
                    id: item.id
                },
                quantity :item.quantity || 1,
                
            }));
            const orderData = {
                tableNumber: parseInt(customerInfo.tableNumber),
                totalPrice: getTotal(),
                items: orderItems,
                status:"PENDING",
                orderDate: new Date().toISOString()
            };

            const response = await fetch('http://localhost:8080/orders', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(orderData)
            });

            if (!response.ok) {
                throw new Error('Failed to submit order');
            }

            // Clear cart and redirect to confirmation page
            clearCart();
            navigate('/order-confirmation');

        } catch (err) {
            setError(err.message);
        } finally {
            setIsSubmitting(false);
        }
    };

    return (
      <div className="checkout-container">
          <div className="checkout-header">
              <h1>Checkout</h1>
          </div>

          {error && (
              <div className="error-message">
                  {error}
              </div>
          )}

          <div className="checkout-grid">
              {/* Cart Items Section */}
              <div className="order-summary">
                  <h2>Order Summary</h2>
                  
                  {cart.length === 0 ? (
                      <p className="text-gray-500">Your cart is empty</p>
                  ) : (
                      <div>
                          {cart.map((item) => (
                              <div key={item.id} className="cart-item">
                                  <div className="item-details">
                                      <h3 className="item-name">{item.name}</h3>
                                      <p className="item-price">£{item.price.toFixed(2)}</p>
                                  </div>
                                  
                                  <div className="quantity-controls">
                                      <input
                                          type="number"
                                          min="1"
                                          value={item.quantity || 1}
                                          onChange={(e) => handleQuantityChange(item.id, e.target.value)}
                                          className="quantity-input"
                                      />
                                      <button
                                          onClick={() => handleRemoveItem(item.id)}
                                          className="remove-button"
                                      >
                                          Remove
                                      </button>
                                  </div>
                              </div>
                          ))}
                          
                          <div className="total-section">
                              <p className="total-amount">
                                  Total: £{getTotal().toFixed(2)}
                              </p>
                          </div>
                      </div>
                  )}
              </div>

              {/* Customer Information Form */}
              <div className="customer-form">
                  <h2>Customer Information</h2>
                  
                  <form onSubmit={handleSubmitOrder}>
                      <div className="form-group">
                          <label className="form-label" htmlFor="name">
                              Name
                          </label>
                          <input
                              type="text"
                              id="name"
                              name="name"
                              value={customerInfo.name}
                              onChange={handleInputChange}
                              required
                              className="form-input"
                          />
                      </div>

                      <div className="form-group">
                          <label className="form-label" htmlFor="email">
                              Email
                          </label>
                          <input
                              type="email"
                              id="email"
                              name="email"
                              value={customerInfo.email}
                              onChange={handleInputChange}
                              required
                              className="form-input"
                          />
                      </div>

                      <div className="form-group">
                          <label className="form-label" htmlFor="phone">
                              Phone
                          </label>
                          <input
                              type="tel"
                              id="phone"
                              name="phone"
                              value={customerInfo.phone}
                              onChange={handleInputChange}
                              required
                              className="form-input"
                          />
                      </div>

                      <div className="form-group">
                          <label className="form-label" htmlFor="tableNumber">
                              Table Number
                          </label>
                          <input
                              type="text"
                              id="tableNumber"
                              name="tableNumber"
                              value={customerInfo.tableNumber}
                              onChange={handleInputChange}
                              required
                              pattern="[0-9]*"
                              inputMode="numeric"
                              className="form-input"
                          />
                      </div>

                      <button
                          type="submit"
                          disabled={isSubmitting || cart.length === 0}
                          className="submit-button"
                      >
                          {isSubmitting ? 'Placing Order...' : 'Place Order'}
                      </button>
                  </form>
              </div>
          </div>
      </div>
  );
};
export default CheckoutPage;