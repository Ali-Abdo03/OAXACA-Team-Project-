import React, { useState } from "react";

export default function WaiterPage() {
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [price, setPrice] = useState("");
  const [status, setStatus] = useState("");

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
          category: "Mains", // Default category
          filter: "", // Default empty filter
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
    } catch (error) {
      console.error(error);
      setStatus("Error adding menu item. Check console for details.");
    }
  };

  return (
    <div className="p-4 flex flex-col items-center justify-center w-full" style={{ minHeight: "100vh"}}>
      <h1 className="text-2xl mb-4">Add a New Menu Item</h1>

      {status && <p className="mb-4">{status}</p>}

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

        <button
          className="border rounded p-2 hover:bg-gray-100"
          type="submit"
        >
          Add Menu Item
        </button>
      </form>
    </div>
  );
}