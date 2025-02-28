import React, { useState, useEffect, useContext } from "react";
import { CartContext } from "../CartContext";

const MenuPage = () => {
  const [menuItems, setMenuItems] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showAlert, setShowAlert] = useState(false);
  const [callWaiter, setCallWaiter] = useState(false);
  const [filter, setFilter] = useState("none"); // Default filter is "none"

  const { cart, addToCart: contextAddToCart } = useContext(CartContext);

  useEffect(() => {
    fetchMenuItems();
  }, []);

  const fetchMenuItems = async () => {
    try {
      const response = await fetch("http://localhost:8080/menu");
      if (!response.ok) {
        throw new Error("Failed to fetch menu items");
      }
      const items = await response.json();

      console.log("Fetched menu items:", items); // Debugging log to check data

      if (!Array.isArray(items) || items.length === 0) {
        throw new Error("No menu items found");
      }

      const categorizedItems = items.reduce((acc, item) => {
        const category = item.category ? item.category.toUpperCase() : "UNCATEGORIZED";
        if (!acc[category]) acc[category] = [];
        acc[category].push(item);
        return acc;
      }, {});

      setMenuItems(categorizedItems);
      setLoading(false);
    } catch (err) {
      console.error("Error fetching menu:", err);
      setError(err.message);
      setLoading(false);
    }
  };

  const handleAddToCart = (item) => {
    contextAddToCart(item);
    setShowAlert(true);
    setTimeout(() => setShowAlert(false), 2000);
  };

  const getImagePath = (itemName) => {
    const formattedName = itemName.toLowerCase().replace(/\s+/g, "-");
    return `${formattedName}.png`;
  };

  const filterItem = (item) => {
    if (filter === "none") return true; // Show all items
    return item.filter && item.filter.includes(filter); // Check `filter` column in database
  };

  const handleCallWaiter = () => {
    setCallWaiter(true);
    setTimeout(() => setCallWaiter(false), 5000);
  };

  if (loading)
    return (
      <div className="flex justify-center items-center h-screen">
        Loading menu...
      </div>
    );
  if (error) return <div className="text-red-500 text-center p-4">Error: {error}</div>;

  return (
    <div className="menu-container">
      <div className="filter">
        <span className="filter-label">Filter</span>
        <select
          name="filter"
          id="filter"
          value={filter}
          onChange={(e) => setFilter(e.target.value)}
        >
          <option value="none">None</option>
          <option value="vegetarian">Vegetarian</option>
          <option value="gluten-free">Gluten-free</option>
        </select>
      </div>

      {showAlert && (
        <div className="fixed top-24 right-4 z-50 bg-green-500 text-white px-4 py-2 rounded-lg shadow-lg">
          Item added to cart!
        </div>
      )}

      <div className="callwaiter">
        <button
          className={`call-waiter-button ${callWaiter ? "active" : ""}`}
          onClick={handleCallWaiter}
        >
          {callWaiter ? "Calling Waiter.." : "Call Waiter"}
        </button>
      </div>

      {/* SIDES COLUMN */}
      <div className="menu-column">
        <h2>Sides</h2>
        {menuItems["SIDES"]?.filter(filterItem).map((item) => (
          <div key={item.id} className="menu-item">
            <img src={getImagePath(item.name)} alt={item.name} />
            <div className="menu-content">
              <div className="menu-header">
                <h3>{item.name}</h3>
                <span>£{item.price.toFixed(2)}</span>
              </div>
              <p className="menu-description">{item.description}</p>
              <button onClick={() => handleAddToCart(item)} className="add-to-cart">
                Add to Cart
              </button>
            </div>
          </div>
        ))}
      </div>

      {/* MAINS COLUMN */}
      <div className="menu-column">
        <h2>Mains</h2>
        {menuItems["MAINS"]?.filter(filterItem).map((item) => (
          <div key={item.id} className="menu-item">
            <img src={getImagePath(item.name)} alt={item.name} />
            <div className="menu-content">
              <div className="menu-header">
                <h3>{item.name}</h3>
                <span>£{item.price.toFixed(2)}</span>
              </div>
              <p className="menu-description">{item.description}</p>
              <button onClick={() => handleAddToCart(item)} className="add-to-cart">
                Add to Cart
              </button>
            </div>
          </div>
        ))}
      </div>

      {/* DRINKS COLUMN */}
      <div className="menu-column">
        <h2>Drinks</h2>
        {menuItems["DRINKS"]?.filter(filterItem).map((item) => (
          <div key={item.id} className="menu-item">
            <img src={getImagePath(item.name)} alt={item.name} />
            <div className="menu-content">
              <div className="menu-header">
                <h3>{item.name}</h3>
                <span>£{item.price.toFixed(2)}</span>
              </div>
              <p className="menu-description">{item.description}</p>
              <button onClick={() => handleAddToCart(item)} className="add-to-cart">
                Add to Cart
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default MenuPage;
