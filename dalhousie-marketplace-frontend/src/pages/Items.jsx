import React, { useState, useEffect } from "react";
import "../css/Items.css"; 
import { useNavigate } from "react-router-dom"; 
import { BASE_URL } from "../constant_url";

const Items = () => {
  const navigate = useNavigate();

  // ✅ Redirect unauthorized users to Login Page
  useEffect(() => {
    const token = localStorage.getItem("token");
    if (!token) {
      alert("You must log in first!");
      navigate("/login");
    }
  }, [navigate]);

  const [formData, setFormData] = useState({
    title: "",
    description: "",
    price: "",
    categoryId: "",
    images: [],         
    purchaseDate: "",   
    quantity: "",         
  });

  const [error, setError] = useState("");
  const [successMessage, setSuccessMessage] = useState("");

  // Handle text inputs
  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  // Handle multiple file selection
  const handleFileChange = (e) => {
    setFormData({ ...formData, images: Array.from(e.target.files) });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccessMessage("");

    // Validate input fields
    if (!formData.title || !formData.description || !formData.price || !formData.categoryId || !formData.purchaseDate || !formData.quantity) {
      setError("All fields are required.");
      return;
    }

    if (formData.price <= 0 || formData.quantity <= 0) {
      setError("Price and Quantity must be greater than zero.");
      return;
    }

    if (formData.images.length === 0) {
      setError("Please select at least one image.");
      return;
    }

    const token = localStorage.getItem("token");  

    if (!token) {
      setError("Unauthorized: Please log in first.");
      navigate("/login");
      return;
    }

    const formDataToSubmit = new FormData();
    formDataToSubmit.append("title", formData.title);         
    formDataToSubmit.append("description", formData.description);
    formDataToSubmit.append("price", formData.price);
    formDataToSubmit.append("categoryId", formData.categoryId);  
    formDataToSubmit.append("purchaseDate", formData.purchaseDate);
    formDataToSubmit.append("quantity", formData.quantity);

    // ✅ Append multiple images
    formData.images.forEach((image) => {
      formDataToSubmit.append("images", image);
    });

    try {
      const response = await fetch(BASE_URL + "/api/listings/create", { 
        method: "POST",
        headers: {
          "Authorization": `Bearer ${token}`, 
        },
        body: formDataToSubmit,
      });

      const responseData = await response.text();

      if (!response.ok) {
        throw new Error(responseData || "Failed to post product.");
      }

      setSuccessMessage("Product posted successfully!");
      setFormData({
        title: "",
        description: "",
        price: "",
        categoryId: "",
        images: [],
        purchaseDate: "",
        quantity: "",
      });

      setTimeout(() => {
        navigate("/");
      }, 2000); // ✅ Redirect after 2 seconds
    } catch (error) {
      console.error("Error:", error);
      setError(error.message || "Failed to post product.");
    }
  };

  return (
    <div className="items-container">
      <h2>Sell Your Product</h2>
      {error && <p className="error">{error}</p>}
      {successMessage && <p className="success">{successMessage}</p>}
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
          <option value="5">Sports</option>
          <option value="6">Toys</option>
          <option value="7">Health & Beauty</option>
          <option value="8">Automotive</option>
          <option value="9">Real Estate</option>
          <option value="10">Others</option>
        </select>

        <label>Product Images:</label>
        <input 
          type="file" 
          name="images" 
          onChange={handleFileChange} 
          accept="image/*" 
          multiple  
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
