import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom"; 
import "../css/Items.css"; 
import { BASE_URL } from "../constant_url";

const Items = () => {
  const navigate = useNavigate();
  const [token, setToken] = useState(localStorage.getItem("token"));

  useEffect(() => {
    const storedToken = localStorage.getItem("token");
    if (!storedToken) {
      alert("You must log in first!");
      navigate("/login");
    } else {
      setToken(storedToken);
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
    biddingAllowed: "no",
    startingBid: "",
  });

  const [errors, setErrors] = useState({});
  const [successMessage, setSuccessMessage] = useState("");

  const handleChange = (e) => {
    const { name, value } = e.target;
  
    if (["price", "startingBid"].includes(name)) {
      if (value === "" || /^(\d*\.?\d*)$/.test(value)) {
        setFormData((prevData) => ({ ...prevData, [name]: value }));
      }
    } else if (name === "quantity") {
      if (value === "" || /^[1-9]\d*$/.test(value)) { 
        setFormData((prevData) => ({ ...prevData, [name]: value }));
      }
    } else if (name === "biddingAllowed" && value === "no") {
      setFormData((prevData) => ({ ...prevData, [name]: value, startingBid: "" }));
    } else {
      setFormData((prevData) => ({ ...prevData, [name]: value }));
    }
  };

  const handleFileChange = (e) => {
    setFormData({ ...formData, images: Array.from(e.target.files) });
  };

  const validateForm = () => {
    let newErrors = {};

    if (!formData.title.trim()) newErrors.title = "Title is required.";
    if (!formData.description.trim()) newErrors.description = "Description is required.";
    if (!formData.price || parseFloat(formData.price) <= 0) newErrors.price = "Price must be greater than zero.";
    if (!formData.categoryId) newErrors.categoryId = "Please select a category.";
    if (!formData.purchaseDate) newErrors.purchaseDate = "Purchase date is required.";
    if (!formData.quantity || parseInt(formData.quantity) <= 0) newErrors.quantity = "Quantity must be greater than zero.";
    if (formData.images.length === 0) newErrors.images = "Please select at least one image.";

    if (formData.biddingAllowed === "yes") {
      if (!formData.startingBid || parseFloat(formData.startingBid) <= 0) {
        newErrors.startingBid = "Starting bid must be greater than zero.";
      }
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrors({});
    setSuccessMessage("");

    if (!validateForm()) return;

    if (!token) {
      setErrors({ general: "Unauthorized: Please log in first." });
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
    formDataToSubmit.append("biddingAllowed", formData.biddingAllowed === "yes");

    if (formData.biddingAllowed === "yes") {
      formDataToSubmit.append("startingBid", formData.startingBid);
    }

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
        biddingAllowed: "no",
        startingBid: "",
      });

      setTimeout(() => {
        navigate("/");
      }, 2000);
    } catch (error) {
      console.error("Error:", error);
      setErrors({ general: error.message || "Failed to post product." });
    }
  };

  return (
    <div className="items-container">
      <h2>Sell Your Product</h2>
      {errors.general && <p className="validation-error">{errors.general}</p>}
      {successMessage && <p className="success">{successMessage}</p>}
      <form onSubmit={handleSubmit} className="items-form" encType="multipart/form-data">
        
        <label>Title:</label>
        <input type="text" name="title" value={formData.title} onChange={handleChange} />
        {errors.title && <p className="validation-error">{errors.title}</p>}

        <label>Description:</label>
        <textarea name="description" value={formData.description} onChange={handleChange} />
        {errors.description && <p className="validation-error">{errors.description}</p>}

        <label>Price ($):</label>
        <input type="number" name="price" value={formData.price} onChange={handleChange} />
        {errors.price && <p className="validation-error">{errors.price}</p>}

        <label>Category:</label>
        <select name="categoryId" value={formData.categoryId} onChange={handleChange}>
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
        {errors.categoryId && <p className="validation-error">{errors.categoryId}</p>}

        <label>Product Images:</label>
        <input type="file" name="images" onChange={handleFileChange} accept="image/*" multiple />
        {errors.images && <p className="validation-error">{errors.images}</p>}

        <label>Purchase Date:</label>
        <input type="date" name="purchaseDate" value={formData.purchaseDate} onChange={handleChange} />
        {errors.purchaseDate && <p className="validation-error">{errors.purchaseDate}</p>}

        <label>Stock Quantity:</label>
        <input type="number" name="quantity" value={formData.quantity} onChange={handleChange} />
        {errors.quantity && <p className="validation-error">{errors.quantity}</p>}

        <label>Bidding Allowed:</label>
        <div className="bidding-options">
          <label className="radio-option">
            <input type="radio" name="biddingAllowed" value="yes" checked={formData.biddingAllowed === "yes"} onChange={handleChange} />
            Yes
          </label>
          <label className="radio-option">
            <input type="radio" name="biddingAllowed" value="no" checked={formData.biddingAllowed === "no"} onChange={handleChange} />
            No
          </label>
        </div>
        {errors.biddingAllowed && <p className="validation-error">{errors.biddingAllowed}</p>}

        {formData.biddingAllowed === "yes" && (
          <>
            <label>Starting Bid Price ($):</label>
            <input type="number" name="startingBid" value={formData.startingBid} onChange={handleChange} />
            {errors.startingBid && <p className="validation-error">{errors.startingBid}</p>}
          </>
        )}
        <button type="submit">Post Product</button>
      </form>
    </div>
  );
};

export default Items;
