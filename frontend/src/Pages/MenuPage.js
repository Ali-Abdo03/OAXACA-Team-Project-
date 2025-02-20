// MenuPage.js
import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import '.././styles.css';

const MenuPage = () => {
  const [cart, setCart] = useState(() => {
    return JSON.parse(localStorage.getItem("cart")) || [];
  });

  const [filter, setFilter] = useState("all");

  const navigate = useNavigate();

  useEffect(() => {
    localStorage.setItem("cart", JSON.stringify(cart));
  }, [cart]);

  const addToCart = (item) => {
    setCart((prevCart) => {
      const existingItem = prevCart.find((cartItem) => cartItem.name === item.name);
      if (existingItem) {
        return prevCart.map((cartItem) =>
          cartItem.name === item.name ? { ...cartItem, quantity: cartItem.quantity + 1 } : cartItem
        );
      }
      return [...prevCart, { ...item, quantity: 1 }];
    });
  };

  const getFilteredMenu = () => {
    if (filter === "all") return menuItems;

    let filteredItems = {};
    Object.keys(menuItems).forEach(category => {
      filteredItems[category] = menuItems[category].filter(item =>
        item.tags && item.tags.includes(filter)
      );
    });
    return filteredItems;
  };

  return (
    <div className="bg-gray-200 min-h-screen">
      <header className="bg-gray-800 text-white text-center py-6">
        <h1 className="text-4xl font-bold uppercase">Menu</h1>
      </header>

      <div className="flex justify-start mt-4">
        <label className="mr-2 text-lg">Filter by: </label>
        <select
          onChange={(e) => setFilter(e.target.value)}
          value={filter}
          className="p-2 border rounded-md"
        >
          <option value="all">All</option>
          <option value="vegetarian">Vegetarian</option>
          <option value="gluten-free">Gluten-Free</option>
        </select>
      </div>

      <main className="p-6">
        {["starters", "mains", "desserts"].map((category) => (
          <section key={category} className="mb-10">
            <h2 className="text-3xl font-semibold mb-4">{category.charAt(0).toUpperCase() + category.slice(1)}</h2>
            {getFilteredMenu()[category].map((item, index) => (
              <MenuItem key={index} item={item} addToCart={addToCart} />
            ))}
          </section>
        ))}

        <button
          onClick={() => navigate("/checkout")}
          className="mt-6 bg-red-500 text-white px-6 py-3 rounded-lg shadow-lg hover:bg-red-600 transition text-xl"
        >
          Go to Checkout
        </button>
      </main>
    </div>
  );
};

const MenuItem = ({ item, addToCart }) => (
  <div className="bg-white p-4 rounded-lg shadow-md mb-4 flex justify-between items-center">
    <div>
      <h3 className="text-xl font-bold text-red-600">{item.name}</h3>
      <p className="text-gray-600">{item.description}</p>
      <p className="text-red-500 font-bold mt-2">${item.price}</p>
    </div>
    <button
      onClick={() => addToCart(item)}
      className="bg-green-500 text-white px-4 py-2 rounded-lg hover:bg-green-600 transition"
    >
      Add to Cart
    </button>
  </div>
);

// Added tags to the menu items so they can be filtered
const menuItems = {
  starters: [
    { name: "Guacamole", description: "Freshly made guacamole with tortilla chips.", price: 6.99, tags: ["vegetarian", "gluten-free"] },
    { name: "Quesadillas", description: "Cheese-filled tortillas with a choice of meat.", price: 8.99, tags: ["vegetarian"] },
  ],
  mains: [
    { name: "Tacos al Pastor", description: "Marinated pork with pineapple and onion.", price: 9.99, tags: [] },
    { name: "Enchiladas Verdes", description: "Chicken enchiladas topped with green sauce.", price: 12.99, tags: ["gluten-free"] },
  ],
  desserts: [
    { name: "Churros", description: "Sweet fried dough with cinnamon sugar.", price: 4.99, tags: ["vegetarian"] },
    { name: "Flan", description: "Creamy caramel custard dessert.", price: 5.99, tags: [] },
  ],
};

export default MenuPage;
