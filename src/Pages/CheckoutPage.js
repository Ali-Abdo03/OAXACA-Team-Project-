// CheckoutPage.js
import React from "react";

const CheckoutPage = ({ cart }) => {
  const total = cart.reduce((sum, item) => sum + item.price, 0);

  return (
    <div className="bg-gray-200 min-h-screen">
      <header className="bg-gray-800 text-white text-center py-6">
        <h1 className="text-4xl font-bold uppercase">Checkout</h1>
      </header>

      <main className="p-6">
        <h2 className="text-3xl font-semibold mb-6">Your Cart</h2>
        {cart.map((item, index) => (
          <div
            key={index}
            className="bg-white p-4 rounded-lg shadow-md mb-4 flex justify-between items-center"
          >
            <div>
              <h3 className="text-xl font-bold text-red-600">{item.name}</h3>
              <p className="text-gray-600">{item.description}</p>
              <p className="text-red-500 font-bold">${item.price}</p>
            </div>
          </div>
        ))}

        <h3 className="text-xl font-bold mt-6">Total: ${total.toFixed(2)}</h3>

        <button
          className="mt-6 bg-blue-500 text-white px-6 py-3 rounded-lg shadow-lg hover:bg-blue-600 transition text-xl"
        >
          Place Order
        </button>
      </main>
    </div>
  );
};

export default CheckoutPage;
