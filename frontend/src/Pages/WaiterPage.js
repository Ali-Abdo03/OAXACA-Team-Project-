import React, { useState, useEffect } from "react";

export default function WaiterPage() {
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [price, setPrice] = useState("");
  const [category, setCategory] = useState("Mains"); // Default category
  const [filter, setFilter] = useState(""); // Default filter (None)
  const [status, setStatus] = useState("");
  const [menuItems, setMenuItems] = useState([]); // Store menu items

  // Fetch all menu items from the backend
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
      setMenuItems(items);
    } catch (error) {
      console.error("Error fetching menu items:", error);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStatus("Sending...");

    try {
      const response = await fetch("http://localhost:8080/menu", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          name: name.trim() || "Unnamed Item",
          description: description.trim() || "No description available",
          price: parseFloat(price) || 0.01, // Default price is a positive number
          category: category, // User-selected category
          filter: filter || "", // Default empty filter
        }),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`Failed to add menu item: ${errorText}`);
      }

      setStatus("Menu item added successfully!");
      setName("");
      setDescription("");
      setPrice("");
      setCategory("Mains"); // Reset to default
      setFilter(""); // Reset to default

      fetchMenuItems(); // Refresh menu item list
    } catch (error) {
      console.error(error);
      setStatus("Error adding menu item. Check console for details.");
    }
  };

  const handleDelete = async (id) => {
    try {
      const response = await fetch(`http://localhost:8080/menu/${id}`, {
        method: "DELETE",
      });

      if (!response.ok) {
        throw new Error("Failed to delete menu item");
      }

      setMenuItems(menuItems.filter((item) => item.id !== id)); // Remove item from state
    } catch (error) {
      console.error("Error deleting menu item:", error);
    }
  };

  return (
    <div className="p-4 flex flex-col items-center justify-center w-full" style={{ minHeight: "100vh" }}>
      <h1 className="text-2xl mb-4">Add a New Menu Item</h1>

      {status && <p className="mb-4">{status}</p>}

      {/* Form for adding new menu items */}
      <form onSubmit={handleSubmit} className="flex flex-col gap-4 w-full max-w-sm">
        <div>
          <label className="block mb-1">Name</label>
          <input
            className="border w-full p-2 rounded"
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />
        </div>

        <div>
          <label className="block mb-1">Description</label>
          <textarea
            className="border w-full p-2 rounded"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            required
          />
        </div>

        <div>
          <label className="block mb-1">Price</label>
          <input
            className="border w-full p-2 rounded"
            type="number"
            step="0.01"
            value={price}
            onChange={(e) => setPrice(e.target.value)}
            required
          />
        </div>

        <div>
          <label className="block mb-1">Category</label>
          <select
            className="border w-full p-2 rounded"
            value={category}
            onChange={(e) => setCategory(e.target.value)}
            required
          >
            <option value="Sides">Sides</option>
            <option value="Mains">Mains</option>
            <option value="Drinks">Drinks</option>
          </select>
        </div>

        <div>
          <label className="block mb-1">Filter</label>
          <select
            className="border w-full p-2 rounded"
            value={filter}
            onChange={(e) => setFilter(e.target.value)}
          >
            <option value="">None</option>
            <option value="Vegetarian">Vegetarian</option>
            <option value="Gluten-Free">Gluten-Free</option>
          </select>
        </div>

        <button className="border rounded p-2 hover:bg-gray-100" type="submit">
          Add Menu Item
        </button>
      </form>

      {/* Display all menu items */}
      <h2 className="text-2xl mt-6 mb-2">Current Menu Items</h2>
      <div className="overflow-x-auto w-full max-w-4xl">
        <table className="border-collapse border border-gray-400 w-full">
          <thead>
            <tr className="bg-gray-200">
              <th className="border p-2">Category</th>
              <th className="border p-2">Description</th>
              <th className="border p-2">Name</th>
              <th className="border p-2">Price</th>
              <th className="border p-2">Filter</th>

            </tr>
          </thead>
          <tbody>
            {menuItems.length === 0 ? (
              <tr>
                <td colSpan="6" className="text-center p-4">No menu items available.</td>
              </tr>
            ) : (
              menuItems.map((item) => (
                <tr key={item.id}>
                  <td className="border p-2">{item.category}</td>
                  <td className="border p-2">{item.description}</td>
                  <td className="border p-2">{item.name}</td>
                  <td className="border p-2">£{item.price.toFixed(2)}</td>
                  <td className="border p-2">{item.filter || "None"}</td>
                  <td className="border p-2">
                    <button
                      className="bg-red-500 text-white px-2 py-1 rounded"
                      onClick={() => handleDelete(item.id)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
