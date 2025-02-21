import React, { useState, useEffect, useContext} from "react";
import {Link} from "react-router-dom";
import { CartContext } from "../CartContext";

const MenuPage = () => {
  const [menuItems, setMenuItems] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showAlert, setShowAlert] = useState(false);

  // Use the CartContext instead of local state
  const { cart, addToCart: contextAddToCart } = useContext(CartContext);

  useEffect(() => {
    fetchMenuItems();
  }, []);

  const fetchMenuItems = async () => {
    try {
      const response = await fetch('http://localhost:8080/menu'); 
      if (!response.ok) {
        throw new Error('Failed to fetch menu items');
      }
      const items = await response.json();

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
      setError(err.message);
      setLoading(false);
    }
  };

  const handleAddToCart = (item) => {
    contextAddToCart(item);  // Use the context's addToCart function
    setShowAlert(true);
    setTimeout(() => setShowAlert(false), 2000);
  };

  const getImagePath = (itemName) => {
    // Convert name to lowercase and replace spaces with hyphens to match image filenames
    const formattedName = itemName.toLowerCase().replace(/\s+/g, '-');
    return `${formattedName}.png`;
  };

  if (loading) return <div className="flex justify-center items-center h-screen">Loading menu...</div>;
  if (error) return <div className="text-red-500 text-center p-4">Error: {error}</div>;

  return (
    <div className="menu-container">
      {showAlert && (
        <div className="fixed top-24 right-4 z-50 bg-green-500 text-white px-4 py-2 rounded-lg shadow-lg">
          Item added to cart!
        </div>
      )}


      {/* SIDES COLUMN */}
      <div className="menu-column">
        <h2>Sides</h2>
        {menuItems['SIDES']?.map((item) => (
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
        {menuItems['MAINS']?.map((item) => (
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
        {menuItems['DRINKS']?.map((item) => (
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
