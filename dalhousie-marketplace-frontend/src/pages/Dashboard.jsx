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
  Bell,
  Moon,
  Sun,
  Search,
  DollarSign,
  Package,
  TagIcon,
  BarChart2,
  TrendingUp
} from "lucide-react";
import "../css/Dashboard.css";
import DalLogo from "../assets/Dalhousie Logo.svg";
import smillingWoman from "../assets/smillingWoman.jpg";
import CartCounter from "../component/CartCounter";
import Announcements from "./Announcements";
import { BASE_URL } from "../constant_url";

const IconButton = ({ Icon, onClick, darkModeIcon = false }) => (
  <button
    onClick={onClick}
    className={`dal-dashboard-icon-button ${darkModeIcon ? "dal-dashboard-dark-mode-icon" : ""}`}
  >
    <Icon className="dal-dashboard-icon" />
  </button>
);

const Dashboard = () => {
  const navigate = useNavigate();
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [metrics, setMetrics] = useState({
    totalSales: 0,
    totalListings: 0,
    totalBids: 0,
    activeListings: 0
  });
  const [setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem("token");
    if (!token) {
      navigate("/login");
      return;
    }

    const prefersDark = window.matchMedia("(prefers-color-scheme: dark)").matches;
    setIsDarkMode(prefersDark);
  }, [navigate]);

  useEffect(() => {
    const appContainer = document.querySelector(".dal-dashboard-app-container");
    if (isDarkMode) {
      appContainer?.classList.add("dark");
    } else {
      appContainer?.classList.remove("dark");
    }
  }, [isDarkMode]);

  useEffect(() => {
    const fetchMetrics = async () => {
      try {
        const token = localStorage.getItem("token");
        const userId = localStorage.getItem("userId");
        
        if (!token || !userId) {
          navigate("/login");
          return;
        }

        // Try to fetch metrics from the server if the endpoint exists
        try {
          const response = await fetch(`${BASE_URL}/api/dashboard/metrics/${userId}`, {
            headers: {
              'Authorization': `Bearer ${token}`
            }
          });
          
          if (response.ok) {
            const data = await response.json();
            setMetrics(data);
          } else {
            // If the endpoint doesn't exist, simulate demo data
            simulateDemoMetrics();
          }
        } catch (error) {
          console.log("Metrics API endpoint may not exist yet. Using demo data.");
          simulateDemoMetrics();
        }
        
        setLoading(false);
      } catch (error) {
        console.error("Error fetching metrics:", error);
        simulateDemoMetrics();
        setLoading(false);
      }
    };

    const simulateDemoMetrics = () => {
      // Generate random but realistic demo data
      setMetrics({
        totalSales: Math.floor(Math.random() * 5000) + 1000,
        totalListings: Math.floor(Math.random() * 50) + 10,
        totalBids: Math.floor(Math.random() * 100) + 20,
        activeListings: Math.floor(Math.random() * 30) + 5
      });
    };

    fetchMetrics();
  }, [setLoading, navigate]);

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

  const formatCurrency = (value) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 2
    }).format(value);
  };

  return (
    <div className="dal-dashboard-app-container">
      <div className="dal-dashboard-sidebar">
        <img 
          src={DalLogo} 
          alt="Logo" 
          className="dal-dashboard-logo" 
          onClick={() => navigate("/dashboard")} 
        />
        <div className="dal-dashboard-sidebar-icons">
          <IconButton Icon={LayoutGrid} onClick={() => navigate("/dashboard")} />
          <IconButton Icon={ShoppingBag} onClick={() => navigate("/buying")} />
          <IconButton Icon={FileText} onClick={() => navigate("/selling")} />
          <IconButton Icon={Heart} onClick={() => navigate("/wishlist")} />
          <IconButton Icon={User} onClick={() => navigate("/profilepage")} />
          <IconButton Icon={Settings} onClick={() => navigate("/settings")} />
          <IconButton 
            className="dal-dashboard-logout-icon" 
            Icon={LogOut} 
            onClick={handleLogout} 
          />
        </div>
      </div>

      <div className="dal-dashboard-main-content">
        <div className="dal-dashboard-top-bar">
          <div className="dal-dashboard-search-container">
            <input
              type="text"
              placeholder="Search Here"
              className="dal-dashboard-search-input"
              value={searchQuery}
              onChange={handleSearchChange}
              onKeyDown={handleSearchSubmit}
            />
            <Search className="dal-dashboard-search-icon" />
          </div>
          <div className="dal-dashboard-top-bar-icons">
            <CartCounter onClick={() => navigate("/cart")} />
            <IconButton Icon={Bell} onClick={() => navigate("/notifications")} />
            <IconButton
              Icon={isDarkMode ? Sun : Moon}
              onClick={() => setIsDarkMode(!isDarkMode)}
              darkModeIcon={true}
            />
            <img src={smillingWoman} alt="Profile" className="dal-dashboard-profile-image" />
          </div>
        </div>

        <div className="dal-dashboard-content-wrapper">
          <div className="dal-dashboard-welcome-section">
            <h1>Welcome to Dalhousie Marketplace 🎉</h1>
            <p>Find great deals or sell your items easily!</p>
          </div>

          {/* Metrics Section */}
          <div className="dal-dashboard-metrics-grid">
            <div className="dal-dashboard-metric-card">
              <div className="dal-dashboard-metric-icon dal-dashboard-sales-icon">
                <DollarSign size={24} />
              </div>
              <div className="dal-dashboard-metric-content">
                <h3 className="dal-dashboard-metric-title">Total Sales</h3>
                <p className="dal-dashboard-metric-value">{formatCurrency(metrics.totalSales)}</p>
                <p className="dal-dashboard-metric-trend">
                  <TrendingUp size={16} />
                  <span>12% Increase</span>
                </p>
              </div>
            </div>

            <div className="dal-dashboard-metric-card">
              <div className="dal-dashboard-metric-icon dal-dashboard-listings-icon">
                <TagIcon size={24} />
              </div>
              <div className="dal-dashboard-metric-content">
                <h3 className="dal-dashboard-metric-title">Total Listings</h3>
                <p className="dal-dashboard-metric-value">{metrics.totalListings}</p>
                <p className="dal-dashboard-metric-trend">
                  <TrendingUp size={16} />
                  <span>5 New This Week</span>
                </p>
              </div>
            </div>

            <div className="dal-dashboard-metric-card">
              <div className="dal-dashboard-metric-icon dal-dashboard-bids-icon">
                <BarChart2 size={24} />
              </div>
              <div className="dal-dashboard-metric-content">
                <h3 className="dal-dashboard-metric-title">Total Bids</h3>
                <p className="dal-dashboard-metric-value">{metrics.totalBids}</p>
                <p className="dal-dashboard-metric-trend">
                  <TrendingUp size={16} />
                  <span>8 New Today</span>
                </p>
              </div>
            </div>

            <div className="dal-dashboard-metric-card">
              <div className="dal-dashboard-metric-icon dal-dashboard-active-icon">
                <Package size={24} />
              </div>
              <div className="dal-dashboard-metric-content">
                <h3 className="dal-dashboard-metric-title">Active Listings</h3>
                <p className="dal-dashboard-metric-value">{metrics.activeListings}</p>
                <p className="dal-dashboard-metric-detail">
                  <span>{Math.round((metrics.activeListings / metrics.totalListings) * 100)}% of Total</span>
                </p>
              </div>
            </div>
          </div>

          <Announcements />
        </div>
      </div>
    </div>
  );
};

export default Dashboard;