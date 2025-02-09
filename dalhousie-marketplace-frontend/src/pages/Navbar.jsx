import React from "react";
import { Link, useNavigate } from "react-router-dom";
import "./Navbar.css"; 

const Navbar = () => {
  const isLoggedIn = localStorage.getItem("isLoggedIn");
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem("isLoggedIn"); 
    navigate("/login"); 
  };

  return (
    <nav className="navbar">
      <div className="navbar-left">
        <Link to="/" className="logo">Dalhousie Marketplace</Link>
      </div>

      <div className="navbar-center">
        <input type="text" placeholder="Search items..." className="search-bar" />
      </div>

      <div className="navbar-right">
        <Link to="/" className="nav-link">Home</Link>
        <Link to="/shop" className="nav-link">Shop</Link>
        <Link to="/sell" className="nav-link">Sell an Item</Link>
        <Link to="/my-listings" className="nav-link">My Listings</Link>
        <Link to="/messages" className="nav-link">Messages</Link>

        {isLoggedIn ? (
          <>
            <button className="logout-button" onClick={handleLogout}>Logout</button>
          </>
        ) : (
          <>
            <Link to="/login" className="nav-link">Login</Link>
            <Link to="/signup" className="nav-link">Sign Up</Link>
          </>
        )}
      </div>
    </nav>
  );
};

export default Navbar;
