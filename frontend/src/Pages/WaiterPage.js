import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";

export default function WaiterPage() {
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [price, setPrice] = useState("");
  const [category, setCategory] = useState("Mains");
  const [selectedFilters, setSelectedFilters] = useState([]); // <-- updated
  const [quantity, setQuantity] = useState();
  const [imageUrl, setImageUrl] = useState("");
  const [status, setStatus] = useState("");
  const [menuItems, setMenuItems] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false); // State to toggle modal
  const navigate = useNavigate();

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
  //Checking for valid url
  const isValidUrl = (imageUrlLink) => {
    try {
      new URL(imageUrlLink);
      return true;
    } catch {
      return false;
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStatus("Sending...");

    const trimmedImageUrl = imageUrl.trim();
    if (!trimmedImageUrl || !isValidUrl(trimmedImageUrl)) { //checks if url valid or empty to throw error message.
      setStatus("Please enter a URL, Cannot be empty field");
      return;
    }

    try {
      const response = await fetch("http://localhost:8080/menu", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          name: name.trim() || "Unnamed Item",
          description: description.trim() || "No description available",
          price: parseFloat(price) || 0.01,
          category: category,
<<<<<<< HEAD
          filter: selectedFilters.join(","), // <-- updated
=======
          filter: filter || "",
>>>>>>> d2b66f86 (#61 Updated menupage and waiterpage with new input field for image url which is then the first choice for finding menu item else getimagepath. Also quantity view in current menuitem table)
          quantity: Number(quantity) || 0,
          imageUrl: imageUrl.trim(),
        }),
      });

      if (!response.ok) {
        throw new Error(`Failed to add menu item`);
      }

      setStatus("Menu item added successfully!");
      setName("");
      setDescription("");
      setPrice("");
      setCategory("Mains");
      setSelectedFilters([]); // <-- updated
      setQuantity("");
      setImageUrl("");
      fetchMenuItems();
      setIsModalOpen(false); // Close modal after submission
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

      setMenuItems(menuItems.filter((item) => item.id !== id));
    } catch (error) {
      console.error("Error deleting menu item:", error);
    }
  };

  const handleLogout = () => {
    navigate("/");
  };

  const handleFilterChange = (e) => { // <-- added
    const value = e.target.value;
    setSelectedFilters((prev) =>
      prev.includes(value)
        ? prev.filter((v) => v !== value)
        : [...prev, value]
    );
  };

  return (
    <div className="waiter-page">
      <div className="waiter-container">
        <div className="header">
          <h1 className="title">Current Menu Items</h1>

        </div>

        <button className="open-modal-button" onClick={() => setIsModalOpen(true)}>
          +
        </button>

        {/* Modal Panel for Adding Menu Item */}
        {isModalOpen && (
          <div className="modal-overlay">
            <div className="modal-content">
              <button className="close-modal" onClick={() => setIsModalOpen(false)}>✖</button>
              <h2 className="modal-title">Add a New Menu Item</h2>
              {status && <p className="status-message">{status}</p>}

              <form onSubmit={handleSubmit} className="model-form">
                <div className="form-group">
                  <label className="form-label">Name</label>
                  <input
                    className="form-input"
                    type="text"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Description</label>
                  <textarea
                    className="form-textarea"
                    value={description}
                    onChange={(e) => setDescription(e.target.value)}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Price</label>
                  <input
                    className="form-input"
                    type="number"
                    step="0.01"
                    min="0.00"
                    value={price}
                    onChange={(e) => setPrice(e.target.value)}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Category</label>
                  <select
                    className="form-select"
                    value={category}
                    onChange={(e) => setCategory(e.target.value)}
                    required
                  >
                    <option value="Sides">Sides</option>
                    <option value="Mains">Mains</option>
                    <option value="Drinks">Drinks</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Filter</label>
                  <div className="filter-checkboxes" style={{ display: "flex", gap: "1rem" }}>
                    <label style={{ display: "flex", alignItems: "center", gap: "0.5rem", whiteSpace: "nowrap" }}>

                      Vegetarian
                      <input
                        type="checkbox"
                        value="Vegetarian"
                        checked={selectedFilters.includes("Vegetarian")}
                        onChange={handleFilterChange}
                      />
                    </label>
                    <label style={{ display: "flex", alignItems: "center", gap: "0.5rem", whiteSpace: "nowrap" }}>

                      Gluten-Free
                      <input
                        type="checkbox"
                        value="Gluten-Free"
                        checked={selectedFilters.includes("Gluten-Free")}
                        onChange={handleFilterChange}
                      />
                    </label>
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">Quantity</label>
                  <input
                    className="form-input"
                    type="number"
                    step="0"
                    min="0"
                    value={quantity}
                    onChange={(e) => setQuantity(Number(e.target.value))}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Image URL Address</label>
                  <input
                    className="form-input"
                    type="url"
                    value={imageUrl}
                    onChange={(e) => setImageUrl(e.target.value)}
                  />
                </div>

                <button className="submit-button" type="submit">
                  Add Menu Item
                </button>
              </form>
            </div>
          </div>
        )}

        {/* Menu Table */}
        <div className="menu-table-container">
          <table className="menu-table">
            <thead>
              <tr className="table-header">
                <th className="table-th">Category</th>
                <th className="table-th">Description</th>
                <th className="table-th">Name</th>
                <th className="table-th">Price</th>
                <th className="table-th">Filter</th>
                <th className="table-th">Quantity</th>
                <th className="table-th">Action</th>


              </tr>
            </thead>
            <tbody>
              {menuItems.length === 0 ? (
                <tr>
                  <td colSpan="6" className="table-empty">No menu items available.</td>
                </tr>
              ) : (
                menuItems.map((item) => (
                  <tr key={item.id} className="table-row">
                    <td className="table-td">{item.category}</td>
                    <td className="table-td">{item.description}</td>
                    <td className="table-td">{item.name}</td>
                    <td className="table-td">£{item.price.toFixed(2)}</td>
                    <td className="table-td">{item.filter || "None"}</td>
                    <td className="table-td">{item.quantity}</td>
                    <td className="table-td">
                      <button className="delete-button" onClick={() => handleDelete(item.id)}>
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
    </div>
  );
}
