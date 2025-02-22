import React from "react";
import { Link, useNavigate } from "react-router-dom";
import TrendingItems from "./TrendingItems";
import "../css/Dashboard.css";
import logo from "../assets/DalMarketPlace logo.png";
import { FaHome, FaOpencart, FaPlus, FaComments, FaUser, FaSearch, FaBell, FaHeart, FaSignOutAlt } from "react-icons/fa";

const Dashboard = () => {
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem("userToken"); 
    localStorage.removeItem("userData"); 

    navigate("/");
  };

  return (
    <div className="dashboard-container">
      <nav className="sidebar">
        <div className="logo-container">
          <img src={logo} alt="Dalhousie Marketplace" className="sidebar-logo" />
        </div>
        <ul className="sidebar-menu">
          <li><Link to="/dashboard"><FaHome className="nav-icon" /></Link></li>
          <li><Link to="/selling"><FaPlus className="nav-icon" /></Link></li>
          <li><Link to="/buying"><FaOpencart className="nav-icon" /></Link></li>
          <li><Link to="/messages"><FaComments className="nav-icon" /></Link></li>
        </ul>
        <div className="signout-container">
          <button onClick={handleLogout} className="logout-btn">
            <FaSignOutAlt className="signout-icon" />
          </button>
        </div>
      </nav>

      <div className="top-navbar">
        <div className="search-container">
          <FaSearch className="search-icon" />
          <input type="text" placeholder="Search for items..." className="search-bar" />
        </div>
        <div className="navbar-actions">
          <Link to="/wishlist">
            <FaHeart className="wishlist-icon" />
          </Link>
          <Link to="/notifications"><FaBell className="notification-icon"/></Link>
          <Link to="/profilepage"><FaUser className="profile-icon"/></Link>
        </div>
      </div>

      <div className="dashboard-content">
        <header className="dashboard-header">
          <h1>Welcome to Dalhousie Marketplace 🎉</h1>
          <p>Find great deals or sell your items easily!</p>
        </header>

        <section className="announcements-section">
          <h2>📢 Announcements</h2>
          <div className="announcement-card">
            <p>New items added daily! Check out the latest deals now.</p>
          </div>
        </section>

        <section className="trending-section">
          <TrendingItems />
        </section>
      </div>
    </div>
  );
};

export default Dashboard;
