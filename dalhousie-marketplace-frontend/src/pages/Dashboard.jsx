import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import {
  LayoutGrid,
  FileText,
  Heart,
  User,
  ShoppingBag,
  Settings,
  LogOut,
  Receipt,
  Bell,
  Moon,
  Sun,
  Search,
} from "lucide-react";
import "../css/Dashboard.css";
import DalLogo from "../assets/Dalhousie Logo.svg";
import smillingWoman from "../assets/smillingWoman.jpg";
import CartCounter from "../component/CartCounter";
import TrendingItems from "./TrendingItems";
import Announcements from "./Announcements";

const IconButton = ({ Icon, onClick, darkModeIcon = false }) => (
  <button
    onClick={onClick}
    className={`dashboard-icon-button ${
      darkModeIcon ? "dashboard-dark-mode-icon" : ""
    }`}
  >
    <Icon className="dashboard-icon" />
  </button>
);

const Dashboard = () => {
  const navigate = useNavigate();
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");

  useEffect(() => {
    const token = localStorage.getItem("token");
    if (!token) {
      navigate("/login");
      return;
    }

    const prefersDark = window.matchMedia(
      "(prefers-color-scheme: dark)"
    ).matches;
    setIsDarkMode(prefersDark);
  }, [navigate]);

  useEffect(() => {
    const appContainer = document.querySelector(".dashboard-app-container");
    if (isDarkMode) {
      appContainer?.classList.add("dark");
    } else {
      appContainer?.classList.remove("dark");
    }
  }, [isDarkMode]);

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    navigate("/login");
  };

  const handleSearchChange = (e) => {
    setSearchQuery(e.target.value);
  };

  const handleSearchSubmit = (e) => {
    if (e.key === "Enter") {
      navigate(`/buying?keyword=${encodeURIComponent(searchQuery)}`);
    }
  };

  return (
    <div className="dashboard-app-container">
      <div className="dashboard-sidebar">
        <img
          src={DalLogo}
          alt="Logo"
          className="dashboard-logo"
          onClick={() => navigate("/dashboard")}
        />
        <div className="dashboard-sidebar-icons">
          <IconButton
            Icon={LayoutGrid}
            onClick={() => navigate("/dashboard")}
          />
          <IconButton Icon={ShoppingBag} onClick={() => navigate("/buying")} />
          <IconButton Icon={FileText} onClick={() => navigate("/selling")} />
          <IconButton Icon={Heart} onClick={() => navigate("/wishlist")} />
          <IconButton Icon={User} onClick={() => navigate("/profilepage")} />
          <IconButton Icon={Settings} onClick={() => navigate("/settings")} />
          <IconButton
            className="dashboard-logout-icon"
            Icon={LogOut}
            onClick={handleLogout}
          />
        </div>
      </div>

      <div className="dashboard-main-content">
        <div className="dashboard-top-bar">
          <div className="dashboard-search-container">
            <input
              type="text"
              placeholder="Search Here"
              className="dashboard-search-input"
              value={searchQuery}
              onChange={handleSearchChange}
              onKeyDown={handleSearchSubmit}
            />
            <Search className="dashboard-search-icon" />
          </div>
          <div className="dashboard-top-bar-icons">
            <CartCounter onClick={() => navigate("/cart")} />
            <IconButton
              Icon={Receipt}
              onClick={() => navigate("/orders")}
              title="Orders & Receipts"
            />
            <IconButton
              Icon={Bell}
              onClick={() => navigate("/notifications")}
            />
            <IconButton
              Icon={isDarkMode ? Sun : Moon}
              onClick={() => setIsDarkMode(!isDarkMode)}
              darkModeIcon={true}
            />
            <img
              src={smillingWoman}
              alt="Profile"
              className="dashboard-profile-image"
            />
          </div>
        </div>

        <div className="dashboard-content-wrapper">
          <div className="dashboard-welcome-section">
            <h1>Welcome to Dalhousie Marketplace 🎉</h1>
            <p>Find great deals or sell your items easily!</p>
          </div>

          <Announcements />

          <div className="dashboard-trending-section">
            <TrendingItems />
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
