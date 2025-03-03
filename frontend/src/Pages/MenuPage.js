"use client"

import { useState, useEffect, useContext } from "react"
import { CartContext } from "../CartContext"

// Sample nutritional data for menu items
const nutritionalData = {
  // Sides
  "Chips and Salsa": {
    allergens: "Gluten, Milk",
    dietaryType: "vegetarian",
    calories: 1102,
    kj: 4500,
    fat: 37,
    saturates: 9,
    carbs: 114.8,
    sugars: 7,
    fibre: 1.8,
    protein: 8,
    salt: 2.3,
    lowStock: true,
  },
  "Garlic Bread": {
    allergens: "Gluten, Milk",
    dietaryType: "vegetarian",
    calories: 850,
    kj: 3560,
    fat: 42,
    saturates: 12,
    carbs: 95,
    sugars: 3,
    fibre: 2.5,
    protein: 12,
    salt: 1.8,
    lowStock: false,
  },
  "Onion Rings": {
    allergens: "Gluten",
    dietaryType: "vegan",
    calories: 720,
    kj: 3010,
    fat: 38,
    saturates: 4,
    carbs: 82,
    sugars: 8,
    fibre: 4.2,
    protein: 6,
    salt: 1.2,
    lowStock: false,
  },
  // Mains
  "Beef Burger": {
    allergens: "Gluten, Milk, Eggs",
    dietaryType: "meat",
    calories: 1250,
    kj: 5230,
    fat: 68,
    saturates: 28,
    carbs: 85,
    sugars: 12,
    fibre: 3.5,
    protein: 45,
    salt: 3.8,
    lowStock: false,
  },
  "Veggie Burger": {
    allergens: "Gluten, Milk, Eggs",
    dietaryType: "vegetarian",
    calories: 950,
    kj: 3975,
    fat: 42,
    saturates: 12,
    carbs: 95,
    sugars: 8,
    fibre: 8.5,
    protein: 22,
    salt: 2.5,
    lowStock: false,
  },
  "Fish and Chips": {
    allergens: "Gluten, Fish",
    dietaryType: "fish",
    calories: 1150,
    kj: 4810,
    fat: 58,
    saturates: 14,
    carbs: 120,
    sugars: 2,
    fibre: 5,
    protein: 35,
    salt: 3.2,
    lowStock: true,
  },
  // Drinks
  Cola: {
    allergens: "None",
    dietaryType: "vegan",
    calories: 210,
    kj: 880,
    fat: 0,
    saturates: 0,
    carbs: 53,
    sugars: 53,
    fibre: 0,
    protein: 0,
    salt: 0,
    lowStock: false,
  },
  "Orange Juice": {
    allergens: "None",
    dietaryType: "vegan",
    calories: 180,
    kj: 753,
    fat: 0,
    saturates: 0,
    carbs: 42,
    sugars: 36,
    fibre: 0.5,
    protein: 2,
    salt: 0,
    lowStock: false,
  },
  Milkshake: {
    allergens: "Milk",
    dietaryType: "vegetarian",
    calories: 450,
    kj: 1880,
    fat: 18,
    saturates: 12,
    carbs: 65,
    sugars: 58,
    fibre: 0,
    protein: 9,
    salt: 0.8,
    lowStock: false,
  },
}

const MenuPage = () => {
  const [menuItems, setMenuItems] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showAlert, setShowAlert] = useState(false)
  const [filter, setFilter] = useState("none") // Default filter is "none"
  const [hoveredItem, setHoveredItem] = useState(null)

  const { cart, addToCart: contextAddToCart } = useContext(CartContext)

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

      // Add nutritional data to menu items
      const itemsWithNutrition = items.map((item) => {
        const nutritionInfo = nutritionalData[item.name] || {
          allergens: "None",
          dietaryType: "vegetarian",
          calories: 0,
          kj: 0,
          fat: 0,
          saturates: 0,
          carbs: 0,
          sugars: 0,
          fibre: 0,
          protein: 0,
          salt: 0,
          lowStock: false,
        }

        return {
          ...item,
          ...nutritionInfo,
        }
      })

      const categorizedItems = itemsWithNutrition.reduce((acc, item) => {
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

  const handleAddToCart = (item) => {
    contextAddToCart(item)
    setShowAlert(true)
    setTimeout(() => setShowAlert(false), 2000)
  }

  const getImagePath = (itemName) => {
    const formattedName = itemName.toLowerCase().replace(/\s+/g, "-")
    return `${formattedName}.png`
  }

  const filterItem = (item) => {
    if (filter === "none") return true // Show all items
    return item.filter && item.filter.includes(filter) // Check `filter` column in database
  }

  if (loading) return <div className="flex justify-center items-center h-screen">Loading menu...</div>
  if (error) return <div className="text-red-500 text-center p-4">Error: {error}</div>

  // Helper function to render nutrition info
  const renderNutritionInfo = (item) => {
    return (
      <div className="nutrition-info bg-gray-900 text-white p-3 rounded-md mt-2 mb-2 relative">
        <div className="allergen-section mb-2">
          <h4 className="font-bold">Allergen & Nutrition information</h4>
          <p>This dish contains: {item.allergens || "No allergens listed"}</p>
        </div>

        <div className="dietary-type mb-2">
          {item.dietaryType === "vegetarian" && (
            <span className="bg-green-700 text-white px-2 py-1 rounded mr-1">V Vegetarian</span>
          )}
          {item.dietaryType === "vegan" && (
            <span className="bg-green-700 text-white px-2 py-1 rounded mr-1">Ve Vegan</span>
          )}
          {item.dietaryType === "meat" && (
            <span className="bg-red-700 text-white px-2 py-1 rounded mr-1">Contains Meat</span>
          )}
          {item.dietaryType === "fish" && (
            <span className="bg-blue-700 text-white px-2 py-1 rounded mr-1">Contains Fish</span>
          )}
        </div>

        <div className="nutrition-grid grid grid-cols-2 gap-1">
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

        {item.lowStock && (
          <div className="mt-2 bg-yellow-500 text-black p-1 text-center text-sm">
            Our kitchen is running low on this item.
          </div>
        )}
      </div>
    )
  }

  // Helper function to render a menu item
  const renderMenuItem = (item) => {
    return (
      <div key={item.id} className="menu-item">
        <img src={getImagePath(item.name) || "/placeholder.svg"} alt={item.name} />
        <div className="menu-content">
          <div className="menu-header">
            <h3>{item.name}</h3>
            <div className="flex items-center">
              <div
                className="info-button mr-2 relative"
                onMouseEnter={() => setHoveredItem(item.id)}
                onMouseLeave={() => setHoveredItem(null)}
              >
                <span className="rounded-full bg-red-500 text-white w-5 h-5 flex items-center justify-center text-xs font-bold">
                  i
                </span>

                {hoveredItem === item.id && (
                  <div className="absolute z-50 w-64 right-0 top-6">{renderNutritionInfo(item)}</div>
                )}
              </div>
              <span>£{item.price.toFixed(2)}</span>
            </div>
          </div>
          <p className="menu-description">{item.description}</p>

          <button onClick={() => handleAddToCart(item)} className="add-to-cart">
            Add to Cart
          </button>
        </div>
      </div>
    )
  }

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

      {showAlert && (
        <div className="fixed top-24 right-4 z-50 bg-green-500 text-white px-4 py-2 rounded-lg shadow-lg">
          Item added to cart!
        </div>
      )}

      {/* SIDES COLUMN */}
      <div className="menu-column">
        <h2>Sides</h2>
        {menuItems["SIDES"]?.filter(filterItem).map(renderMenuItem)}
      </div>

      {/* MAINS COLUMN */}
      <div className="menu-column">
        <h2>Mains</h2>
        {menuItems["MAINS"]?.filter(filterItem).map(renderMenuItem)}
      </div>

      {/* DRINKS COLUMN */}
      <div className="menu-column">
        <h2>Drinks</h2>
        {menuItems["DRINKS"]?.filter(filterItem).map(renderMenuItem)}
      </div>
    </div>
  )
}

export default MenuPage