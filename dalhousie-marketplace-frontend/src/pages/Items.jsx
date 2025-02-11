import React, { useState } from "react";
import "../css/Items.css";  // Import CSS for styling
import { useNavigate } from "react-router-dom"; // React Router for navigation
import { BASE_URL } from "../constant_url";

const Items = () => {
  const [formData, setFormData] = useState({
    title: "",
    description: "",
    price: "",
    category: "",
  });

  const [error, setError] = useState("");
  const navigate = useNavigate(); // Navigation Hook

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!formData.title || !formData.description || !formData.price || !formData.category) {
      setError("All fields are required.");
      return;
    }

    setError("");

    try {
      const response = await fetch(BASE_URL+"/api/items", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(formData),
      });

      if (!response.ok) {
        throw new Error("Failed to post item.");
      }

      alert("Item posted successfully!");
      setFormData({ title: "", description: "", price: "", category: "" });
      navigate("/"); // Redirect back to home page after successful post
    } catch (error) {
      console.error("Error:", error);
      setError("Failed to post item.");
    }
  };

  return (
    <div className="items-container">
      <h2>Sell Your Item</h2>
      {error && <p className="error">{error}</p>}
      <form onSubmit={handleSubmit} className="items-form">
        <label>Title:</label>
        <input type="text" name="title" value={formData.title} onChange={handleChange} required />

        <label>Description:</label>
        <textarea name="description" value={formData.description} onChange={handleChange} required />

        <label>Price ($):</label>
        <input type="number" name="price" value={formData.price} onChange={handleChange} required />

        <label>Category:</label>
        <select name="category" value={formData.category} onChange={handleChange} required>
          <option value="">Select a Category</option>
          <option value="Electronics">Electronics</option>
          <option value="Furniture">Furniture</option>
          <option value="Clothing">Clothing</option>
          <option value="Books">Books</option>
          <option value="Others">Others</option>
        </select>

        <button type="submit">Post Item</button>
      </form>
    </div>
  );
};

export default Items;