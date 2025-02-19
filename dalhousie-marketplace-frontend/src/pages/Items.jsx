import React, { useState } from "react";
import "../css/Items.css";  // Import CSS for styling
import { useNavigate } from "react-router-dom"; // React Router for navigation
import { BASE_URL } from "../constant_url";

const Items = () => {
  const [formData, setFormData] = useState({
    title: "",
    description: "",
    price: "",
    categoryId: "",
    image: null,        
    purchaseDate: "",   
    quantity: "",         
  });

  const [error, setError] = useState("");
  const navigate = useNavigate();

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleFileChange = (e) => {
    setFormData({ ...formData, image: e.target.files[0] });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (formData.price <= 0 || formData.quantity <= 0) {
      setError("Price and Quantity must be greater than zero.");
      return;
    }

    if (!formData.title || !formData.description || !formData.price || !formData.categoryId || !formData.image || !formData.purchaseDate || !formData.quantity) {
      setError("All fields are required.");
      return;
    }

    setError("");

    const formDataToSubmit = new FormData();
    formDataToSubmit.append("title", formData.title);         
    formDataToSubmit.append("description", formData.description);
    formDataToSubmit.append("price", formData.price);
    formDataToSubmit.append("categoryId", formData.categoryId);
    formDataToSubmit.append("image", formData.image);        
    formDataToSubmit.append("purchaseDate", formData.purchaseDate);
    formDataToSubmit.append("quantity", formData.quantity);

    try {
<<<<<<< HEAD
      const token = localStorage.getItem("jwtToken");

      const response = await fetch("http://localhost:8080/api/listings/create", {
=======
      const response = await fetch(BASE_URL+"/api/items", {
>>>>>>> origin/developer
        method: "POST",
        headers: {
          "Authorization": `Bearer ${token}`
        },
        body: formDataToSubmit,
      });

      if (!response.ok) {
        throw new Error("Failed to post Product.");
      }

      alert("Product posted successfully!");
      setFormData({
        title: "",
        description: "",
        price: "",
        categoryId: "",
        image: null,
        purchaseDate: "",
        quantity: "",
      });
      navigate("/"); 
    } catch (error) {
      console.error("Error:", error);
      setError("Failed to post Product.");
    }
  };

  return (
    <div className="items-container">
      <h2>Sell Your Product</h2>
      {error && <p className="error">{error}</p>}
      <form onSubmit={handleSubmit} className="items-form" encType="multipart/form-data">
        <label>Title:</label>
        <input 
          type="text" 
          name="title" 
          value={formData.title} 
          onChange={handleChange} 
          required 
        />

        <label>Description:</label>
        <textarea 
          name="description" 
          value={formData.description} 
          onChange={handleChange} 
          required 
        />

        <label>Price ($):</label>
        <input 
          type="number" 
          name="price" 
          value={formData.price} 
          onChange={handleChange} 
          required 
        />

        <label>Category:</label>
        <select 
          name="categoryId" 
          value={formData.categoryId} 
          onChange={handleChange} 
          required
        >
          <option value="">Select a Category</option>
          <option value="1">Electronics</option>
          <option value="2">Furniture</option>
          <option value="3">Clothing</option>
          <option value="4">Books</option>
          <option value="5">Others</option>
        </select>

        <label>Product Image:</label>
        <input 
          type="file" 
          name="image" 
          onChange={handleFileChange} 
          accept="image/*" 
          required 
        />

        <label>Purchase Date:</label>
        <input 
          type="date" 
          name="purchaseDate" 
          value={formData.purchaseDate} 
          onChange={handleChange} 
          required 
        />

        <label>Stock Quantity:</label>
        <input 
          type="number" 
          name="quantity" 
          value={formData.quantity} 
          onChange={handleChange} 
          required 
        />

        <button type="submit">Post Product</button>
      </form>
    </div>
  );
};

export default Items;