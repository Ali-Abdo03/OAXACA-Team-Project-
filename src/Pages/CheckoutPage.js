import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import '.././styles.css';

const CheckoutPage = () => {
  const [cart, setCart] = useState(() => JSON.parse(localStorage.getItem("cart")) || []);
  const navigate = useNavigate();

  useEffect(() => {
    localStorage.setItem("cart", JSON.stringify(cart));
  }, [cart]);

  const updateQuantity = (name, change) => {
    setCart((prevCart) =>
      prevCart
        .map((item) =>
          item.name === name ? { ...item, quantity: Math.max(item.quantity + change, 1) } : item
        )
        .filter((item) => item.quantity > 0)
    );
  };

  const placeOrder = async () => {
    try {
      const response = await fetch("https://haventset_upbackend", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ order: cart }),
      });

      if (response.ok) {
        alert("Order placed successfuly");
          localStorage.removeItem("cart");
        setCart([]);

        navigate("/");
      } else {
        alert("fialed to place order");
      }
    } 
    
    catch (error) {
      console.error("Error placing order :", error);
      alert(" Error placing order");
    }
  };

  const total = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);

  return (
    <div className="bg-gray-200 min-h-screen">
      <header className="bg-gray-800 text-white text-center py-6">
        <h1 className="text-4xl font-bold uppercase">Checkout</h1>
      </header>

      <main className="p-6">
        <h2 className="text-3xl font-semibold mb-6">Your Cart</h2>
        {cart.length === 0 ? (
          <p className="text-xl text-gray-600">Your cart is empty.</p>
        ) : (
          cart.map((item, index) => (
            <div
              key={index}
              className="bg-white p-4 rounded-lg shadow-md mb-4 flex justify-between items-center"
            >
              <div>
                <h3 className="text-xl font-bold text-red-600">{item.name}</h3>
                <p className="text-gray-600">{item.description}</p>
                <p className="text-red-500 font-bold">${(item.price * item.quantity).toFixed(2)}</p>
              </div>
              <div className="flex items-center">
                <button
                  onClick={() => updateQuantity(item.name, -1)}
                  className="bg-gray-300 px-3 py-1 rounded-l hover:bg-gray-400"
                >
                  -
                </button>
                <span className="px-4">{item.quantity}</span>
                <button
                  onClick={() => updateQuantity(item.name, 1)}
                  className="bg-gray-300 px-3 py-1 rounded-r hover:bg-gray-400"
                >
                  +
                </button>
              </div>
            </div>
          ))
        )}

        <h3 className="text-xl font-bold mt-6">Total: ${total.toFixed(2)}</h3>

        <button
          onClick={placeOrder}
          className="mt-6 bg-blue-500 text-white px-6 py-3 rounded-lg shadow-lg hover:bg-blue-600 transition text-xl"
        >
          Place Order
        </button>
      </main>
    </div>
  );
};

export default CheckoutPage;
