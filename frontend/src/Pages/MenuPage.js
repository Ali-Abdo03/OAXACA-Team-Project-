import React, { useState, useEffect, useContext} from "react";
import {Link} from "react-router-dom";
import { CartContext } from "../CartContext";

const MenuPage = () => {
  const [menuItems, setMenuItems] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showAlert, setShowAlert] = useState(false);

<<<<<<< Updated upstream
  const [filter, setFilter] = useState("all");

  const navigate = useNavigate();
=======
  // Use the CartContext instead of local state
  const { cart, addToCart: contextAddToCart } = useContext(CartContext);
>>>>>>> Stashed changes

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

<<<<<<< Updated upstream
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

=======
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

>>>>>>> Stashed changes
  return (
    <div className="menu-container">
      {showAlert && (
        <div className="fixed top-24 right-4 z-50 bg-green-500 text-white px-4 py-2 rounded-lg shadow-lg">
          Item added to cart!
        </div>
      )}

<<<<<<< Updated upstream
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
=======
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
>>>>>>> Stashed changes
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

<<<<<<< Updated upstream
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

=======
>>>>>>> Stashed changes
export default MenuPage;
