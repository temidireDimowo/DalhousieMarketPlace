import React, { useState, useEffect, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import {
  LayoutGrid,
  FileText,
  Heart,
  Star,
  User,
  Settings,
  LogOut,
  ShoppingCart,
  Bell,
  Moon,
  Sun,
  Search,
  Trash2,
  Plus,
  Minus,
} from "lucide-react";
import "../css/Cart.css";
import DalLogo from "../assets/Dalhousie Logo.svg";
import smillingWoman from "../assets/smillingWoman.jpg";
import { BASE_URL } from "../constant_url";
import CartCounter from "../component/CartCounter";

const IconButton = ({ Icon, onClick, darkModeIcon = false }) => (
  <button
    onClick={onClick}
    className={`icon-button ${darkModeIcon ? "dark-mode-icon" : ""}`}
  >
    <Icon className="icon" />
  </button>
);

const CartItem = ({ item, onUpdateQuantity, onRemove, isDarkMode }) => (
  <div className={`cart-item ${isDarkMode ? "dark" : ""}`}>
    <img
      src={item.listing.imageUrl || "/api/placeholder/400/320"}
      alt={item.listing.title}
      className="cart-item-image"
    />
    <div className="cart-item-details">
      <h3>{item.listing.title}</h3>
      <p className="seller">
        Seller: {item.listing.seller.username || "Anonymous"}
      </p>
      <p className="condition">Condition: {item.listing.status || "N/A"}</p>
    </div>
    <div className="cart-item-actions">
      <div className="quantity-controls">
        <button
          onClick={() => onUpdateQuantity(item.listing.id, item.quantity - 1)}
        >
          <Minus className="w-4 h-4" />
        </button>
        <span>{item.quantity}</span>
        <button
          onClick={() => onUpdateQuantity(item.listing.id, item.quantity + 1)}
        >
          <Plus className="w-4 h-4" />
        </button>
      </div>
      <p className="price">${(item.price * item.quantity).toFixed(2)}</p>
      <button
        className="remove-button"
        onClick={() => onRemove(item.listing.id)}
      >
        <Trash2 className="w-5 h-5" />
      </button>
    </div>
  </div>
);

const Cart = () => {
  const navigate = useNavigate();
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [cartData, setCartData] = useState({
    cartId: null,
    userId: null,
    cartItems: [],
    totalPrice: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchCartItems = useCallback(async () => {
    try {
      const userId = localStorage.getItem("userId");
      const token = localStorage.getItem("token");

      if (!userId || !token) {
        navigate("/login");
        return;
      }

      const response = await fetch(`${BASE_URL}/api/cart/${userId}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (!response.ok) {
        if (response.status === 401) {
          navigate("/login");
          return;
        }
        throw new Error("Failed to fetch cart items");
      }

      const data = await response.json();
      setCartData(data);
      setLoading(false);
    } catch (err) {
      setError(err.message || "Error fetching cart items");
      setLoading(false);
    }
  }, [navigate]);

  useEffect(() => {
    const prefersDark = window.matchMedia(
      "(prefers-color-scheme: dark)"
    ).matches;
    setIsDarkMode(prefersDark);
    fetchCartItems();
  }, [fetchCartItems]);

  const updateQuantity = async (cartItemId, newQuantity) => {
    if (newQuantity < 1) return;

    try {
      const token = localStorage.getItem("token");
      const userId = localStorage.getItem("userId");

      const response = await fetch(
        `${BASE_URL}/api/cart/${userId}/items/${cartItemId}?quantity=${newQuantity}`,
        {
          method: "PUT",
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        }
      );

      if (!response.ok) {
        if (response.status === 401) {
          navigate("/login");
          return;
        }
        throw new Error("Failed to update quantity");
      }

      const updatedCart = await response.json();
      setCartData(updatedCart);
    } catch (err) {
      setError(err.message || "Error updating quantity");
    }
  };

  const removeItem = async (itemListingId) => {
    try {
      const token = localStorage.getItem("token");
      const userId = localStorage.getItem("userId");

      const response = await fetch(
        // item.listing.id
        `${BASE_URL}/api/cart/${userId}/items/${itemListingId}`,
        {
          method: "DELETE",
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      if (!response.ok) {
        if (response.status === 401) {
          navigate("/login");
          return;
        }
        throw new Error("Failed to remove item");
      }

      const updatedCart = await response.json();
      setCartData(updatedCart);
    } catch (err) {
      setError(err.message || "Error removing item");
    }
  };

  const subtotal = cartData.totalPrice || 0;
  const tax = subtotal * 0.15;
  const total = subtotal + tax;

  if (loading) {
    return <div>Loading cart...</div>;
  }

  if (error) {
    return <div className="error-message">{error}</div>;
  }

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    navigate("/login");
  };

  return (
    <div className={`app-container ${isDarkMode ? "dark" : ""}`}>
      <div className="sidebar">
        <img src={DalLogo} alt="Logo" className="logo" onClick={() => navigate("/buying")} />

        <div className="sidebar-icons">
          <IconButton Icon={LayoutGrid} onClick={() => navigate("/")} />
          <IconButton
            Icon={FileText}
            onClick={() => console.log("Files clicked")}
          />
          <IconButton Icon={Heart} onClick={() => navigate("/wishlist")} />
          <IconButton Icon={Star} onClick={() => console.log("Star clicked")} />
          <IconButton Icon={User} onClick={() => navigate("/profile")} />
          <IconButton Icon={Settings} onClick={() => navigate("/settings")} />
          <IconButton
            className="LogOut-Icon"
            Icon={LogOut}
            onClick={handleLogout}
          />
        </div>
      </div>

      <div className="main-content">
        <div className="top-bar">
          <div className="search-container-mpListing">
            <input
              type="text"
              placeholder="Search Here"
              className="search-input"
            />
            <Search className="search-icon" />
          </div>
          <div className="top-bar-icons">
            <CartCounter
              onClick={() => navigate("/cart")}
              onCartUpdate={(count) => console.log("Cart updated:", count)}
            />
            <IconButton
              Icon={Bell}
              onClick={() => console.log("Notifications clicked")}
            />
            <IconButton
              Icon={isDarkMode ? Sun : Moon}
              onClick={() => setIsDarkMode(!isDarkMode)}
              darkModeIcon={true}
            />
            <img src={smillingWoman} alt="Profile" className="profile-image" />
          </div>
        </div>

        <div className="cart-content">
          <div className="cart-container">
            <h1>Shopping Cart ({cartData.cartItems.length} items)</h1>

            <div className="cart-grid">
              <div className="cart-items">
                {cartData.cartItems.map((item) => (
                  <CartItem
                    key={item.cartItemId}
                    item={item}
                    onUpdateQuantity={updateQuantity}
                    onRemove={removeItem}
                    isDarkMode={isDarkMode}
                  />
                ))}
              </div>

              <div className={`cart-summary ${isDarkMode ? "dark" : ""}`}>
                <h2>Order Summary</h2>
                <div className="summary-row">
                  <span>Subtotal</span>
                  <span>${subtotal.toFixed(2)}</span>
                </div>
                <div className="summary-row">
                  <span>Tax (15%)</span>
                  <span>${tax.toFixed(2)}</span>
                </div>
                <div className="summary-row total">
                  <span>Total</span>
                  <span>${total.toFixed(2)}</span>
                </div>
                <button className="checkout-button">Proceed to Checkout</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Cart;
