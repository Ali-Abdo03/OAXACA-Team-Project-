"use client"

import { useState, useEffect, useContext } from "react"
import { useLocation, useNavigate } from "react-router-dom"
import { CartContext } from "../CartContext"
import TableNumberPopUp from "../components/TableNumberPopUp" 
import "../components/DefaultMenuItemImage.png"; 

const MenuPage = () => {
  const [menuItems, setMenuItems] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showAlert, setShowAlert] = useState(false)
  const [callWaiter, setCallWaiter] = useState(false)
  const [filter, setFilter] = useState("none") // Default filter is "none"
  const [hoveredItem, setHoveredItem] = useState(null)
  const [category, setCategory] = useState("All") // Added missing category state
  const [showTableNumberPopup, setShowTableNumberPopup] = useState(false)

  const location = useLocation()
  const navigate = useNavigate()

  const { cart, addToCart: contextAddToCart } = useContext(CartContext)

  useEffect(() => {
    const tableNumber = localStorage.getItem("tableNumber")
    if (!tableNumber) {
      navigate("/table-number")
      return
    }
    // If we have a table number, proceed with fetching menu items
  }, [navigate])

  useEffect(() => {
    fetchMenuItems()
  }, [])

  const fetchMenuItems = async () => {
    try {
      const response = await fetch("http://localhost:8080/menu")
      if (!response.ok) {
        throw new Error("Failed to fetch menu items")
      }
      const items = await response.json()

      console.log("Fetched menu items:", items) // Debugging log to check data

      if (!Array.isArray(items) || items.length === 0) {
        throw new Error("No menu items found")
      }

      const categorizedItems = items.reduce((acc, item) => {
        const category = item.category ? item.category.toUpperCase() : "UNCATEGORIZED"
        if (!acc[category]) acc[category] = []
        acc[category].push(item)
        return acc
      }, {})

      setMenuItems(categorizedItems)
      setLoading(false)
    } catch (err) {
      console.error("Error fetching menu:", err)
      setError(err.message)
      setLoading(false)
    }
  }

  const handleCategoryClick = (selectedCategory) => {
    setCategory(selectedCategory)
  }

  const handleAddToCart = (item) => {
    contextAddToCart(item)
    setShowAlert(true)
    setTimeout(() => setShowAlert(false), 2000)
  }

  const handleTableNumberSave = (tableNumber) => {
    localStorage.setItem("tableNumber", tableNumber)
    alert(`Table number updated to ${tableNumber}`)
    setShowTableNumberPopup(false)  // Close popup after saving
  }

  const getImagePath = (itemName) => {
    const formattedName = itemName.toLowerCase().replace(/\s+/g, "-")
    return `${formattedName}.png`
  }

  const filterItem = (item) => {
    if (filter === "none") return true; // Show all items

    const itemFilter = item.filter ? item.filter.toLowerCase() : "";
    return itemFilter.includes(filter.toLowerCase());
  }

  // Merged handleCallWaiter function with backend integration
  const handleCallWaiter = async () => {
    // Get the table number from localStorage or prompt the user
    let tableNumber = localStorage.getItem("tableNumber")

    if (!tableNumber) {
      setShowTableNumberPopup(true)  // Open the popup if table number is not set
      return
    }
    setCallWaiter(true)

    try {
      const response = await fetch(`http://localhost:8080/customer/call-waiter/${tableNumber}`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
      })

      const data = await response.json()

      if (data.success) {
        // Keep the button active for 30 seconds if successful
        setTimeout(() => setCallWaiter(false), 30000)
      } else {
        alert(data.message || "Failed to call waiter. Please try again.")
        setCallWaiter(false)
      }
    } catch (error) {
      console.error("Error calling waiter:", error)
      alert("Failed to call waiter. Please try again.")
      setCallWaiter(false)
    }
  }

  const renderNutritionInfo = (item) => {
    const bgStyle = {
      backgroundImage: `url(${item.imageUrl || getImagePath(item.name)})`, //uses image url link first but if not then image path.
    }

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
    )
  }

  // Added logic to render each menu item and show nutrition info on hover
  const renderMenuItem = (item) => {
    return (
      <div key={item.id} className="menu-item">
        {item.imageUrl && item.imageUrl !== "" ? ( // Checks if there is url link and not empty to use the image url link for new added item but for old fixed menu item wiith the getImagePath for image.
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
              onMouseEnter={() => setHoveredItem(item.id)} // Added mouseEnter handler
              onMouseLeave={() => setHoveredItem(null)} // Added mouseLeave handler
            >
              i{hoveredItem === item.id && renderNutritionInfo(item)} {/* Show nutrition info when hovered */}
            </div>
          </div>
        </div>
        <p className="menu-description">{item.description}</p>

        <button onClick={() => handleAddToCart(item)} className="add-to-cart">
          Add to Cart
        </button>
      </div>
    )
  }

  if (loading) return <div className="flex justify-center items-center h-screen">Loading menu...</div>
  if (error) return <div className="text-red-500 text-center p-4">Error: {error}</div>

  return (
    <div className="menu-container">
      <div className="filter">
        <span className="filter-label">Filter</span>
        <select name="filter" id="filter" value={filter} onChange={(e) => setFilter(e.target.value)}>
          <option value="none">None</option>
          <option value="vegetarian">Vegetarian</option>
          <option value="gluten-free">Gluten-free</option>
        </select>
      </div>

      {showTableNumberPopup && (
        <TableNumberPopUp
          isOpen={showTableNumberPopup}
          onClose={() => setShowTableNumberPopup(false)}
          onSave={handleTableNumberSave}
        />
      )}

      {showAlert && <div className="item-added-alert">Item added to cart!</div>}

    
    <div className="table-change-wrapper">
      {localStorage.getItem("tableNumber") && (
        <div className="table-info">
          <span className="table-label">Table: {localStorage.getItem("tableNumber")}</span>
          <button
            onClick={() => setShowTableNumberPopup(true)}
            className="change-table-btn"
          >
            Change
          </button>
        </div>
      )}
    </div>

    <div className="callwaiter">
      <button
        className={`call-waiter-button ${callWaiter ? "active" : ""}`}
        onClick={handleCallWaiter}
        disabled={callWaiter}
      >
        {callWaiter ? "Waiter Called" : "Call Waiter"}
      </button>
      {callWaiter && (
        <div className="waiter-called-message">
          Your waiter has been notified and will be with you shortly.
        </div>
      )}
    </div>


      {/* SIDES COLUMN */}
      <div className="menu-column">
        <h2>Sides</h2>
        {menuItems["SIDES"]?.filter(filterItem).map(renderMenuItem)} {/* Render menu items */}
      </div>

      {/* MAINS COLUMN */}
      <div className="menu-column">
        <h2>Mains</h2>
        {menuItems["MAINS"]?.filter(filterItem).map(renderMenuItem)} {/* Render menu items */}
      </div>

      {/* DRINKS COLUMN */}
      <div className="menu-column">
        <h2>Drinks</h2>
        {menuItems["DRINKS"]?.filter(filterItem).map(renderMenuItem)} {/* Render menu items */}
      </div>
    </div>
  )
}

export default MenuPage