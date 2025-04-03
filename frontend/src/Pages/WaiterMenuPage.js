import React, { useState, useEffect } from "react";
import WaiterDashboardLayout from "../components/WaiterDashboardLayout";
import { useNavigate } from "react-router-dom";
import "../components/DefaultMenuItemImage.png";

const WaiterMenuPage = () => {
  const [menuItems, setMenuItems] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [hoveredItem, setHoveredItem] = useState(null);

  useEffect(() => {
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

    fetchMenuItems();
  }, []);

  const getImagePath = (itemName) => {
    const formattedName = itemName.toLowerCase().replace(/\s+/g, "-");
    return `/${formattedName}.png`;
  };

  const renderNutritionInfo = (item) => {
    const bgStyle = {
      backgroundImage: `url(${getImagePath(item.name) || "/placeholder.png"})`,
    };

    return (
      <div className="nutrition-info" style={{ width: "300px" }}>
        <div style={bgStyle} className="absolute inset-0 opacity-20 bg-cover bg-center z-0"></div>
        <div className="relative z-10">
          <div className="allergen-section">
            <h4>Allergen & Nutrition information</h4>
            <p>This dish contains: {item.allergens || "None"}</p>
          </div>

          {item.dietaryType === "vegetarian" && (
            <span className="bg-green-700 inline-block text-white px-2 py-1 rounded mr-1 mb-2">V Vegetarian</span>
          )}
          {item.dietaryType === "vegan" && (
            <span className="bg-green-700 inline-block text-white px-2 py-1 rounded mr-1 mb-2">Ve Vegan</span>
          )}
          
          <div className="nutrition-grid">
            <div>Energy</div>
            <div className="text-right">
              {item.calories || "0"}Kcal
              <br />
              {item.kj || "0"}kJ
            </div>

            <div>Fat</div>
            <div className="text-right">{item.fat || "0"}g</div>

            <div className="pl-4">of which saturates</div>
            <div className="text-right">{item.saturates || "0"}g</div>

            <div>Carbohydrates</div>
            <div className="text-right">{item.carbs || "0"}g</div>

            <div className="pl-4">of which sugars</div>
            <div className="text-right">{item.sugars || "0"}g</div>

            <div>Fibre</div>
            <div className="text-right">{item.fibre || "0"}g</div>

            <div>Protein</div>
            <div className="text-right">{item.protein || "0"}g</div>

            <div>Salt</div>
            <div className="text-right">{item.salt || "0"}g</div>
          </div>
        </div>
      </div>
    );
  };
  
  const renderMenuItem = (item) => {
    return (
      <div key={item.id} className="menu-item">
        {item.imageUrl && item.imageUrl !== "" ? ( // Checks if there is url link and not empty to use the image url link for new added item but for old fixed menu item with the getImagePath for image.
          <img src={item.imageUrl} alt={item.name} className="menu-item-image" onError={(e) => (e.target.src = "../components/DefaultMenuItemImage.png")} />
        ) : (
          <img src={getImagePath(item.name)} alt={item.name} className="menu-item-image" onError={(e) => (e.target.src = "../components/DefaultMenuItemImage.png")}/>
        )}
        <div className="menu-content">
          <div className="menu-header">
            <h3>{item.name}</h3>
            <span className="price">£{item.price.toFixed(2)}</span>
            <div
              className="info-icon"
              onMouseEnter={() => setHoveredItem(item.id)} // **Added mouseEnter handler**
              onMouseLeave={() => setHoveredItem(null)} // **Added mouseLeave handler**
            >
              i
              {hoveredItem === item.id && renderNutritionInfo(item)} {/* **Show nutrition info when hovered** */}
            </div>
          </div>
        </div>
        <p className="menu-description">{item.description}</p>
        </div>
    );
  };

  if (loading) {
    return (
      <WaiterDashboardLayout>
      <div className="flex justify-center items-center h-screen">
        Loading menu...
      </div>
      </WaiterDashboardLayout>
    );
  }

  if (error) {
    return(
    <WaiterDashboardLayout>
     <div className="text-red-500 text-center p-4">Error: {error}</div>;
     </WaiterDashboardLayout>
    ); 
  }


  return (
    <WaiterDashboardLayout>
    <div className="menu-container">
      <h1 className="menu-title"></h1>
      {/* SIDES COLUMN */}
      <div className="menu-column">
        <h2>Sides</h2>
        {menuItems["SIDES"]?.map(renderMenuItem)}
      </div>

      {/* MAINS COLUMN */}
      <div className="menu-column">
        <h2>Mains</h2>
        {menuItems["MAINS"]?.map(renderMenuItem)}
      </div>

      {/* DRINKS COLUMN */}
      <div className="menu-column">
        <h2>Drinks</h2>
        {menuItems["DRINKS"]?.map(renderMenuItem)}
      </div>
    </div>
    </WaiterDashboardLayout>
  );
};

export default WaiterMenuPage;