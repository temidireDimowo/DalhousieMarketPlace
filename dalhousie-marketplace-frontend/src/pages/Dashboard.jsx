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
  PackageOpen,
  BarChart3,
  ArrowUpRight
} from "lucide-react";
import "../css/Dashboard.css";
import DalLogo from "../assets/Dalhousie Logo.svg";
import smillingWoman from "../assets/smillingWoman.jpg";
import CartCounter from "../component/CartCounter";
import Announcements from "./Announcements";
import { BASE_URL } from "../constant_url";

const DalIconButton = ({ Icon, onClick, darkModeIcon = false }) => (
  <button
    onClick={onClick}
    className={`dal-dashboard-icon-button ${darkModeIcon ? "dark-mode-icon" : ""}`}
  >
    <Icon className="dal-dashboard-icon" />
  </button>
);

const Dashboard = () => {
  const navigate = useNavigate();
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [userStats, setUserStats] = useState({
    activeListings: 0,
    totalBids: 0,
    activeBids: 0,
    totalSales: 0
  });
  const [loading, setLoading] = useState(true);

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
    const appContainer = document.querySelector(".dal-dashboard-container");
    if (isDarkMode) {
      appContainer?.classList.add("dark");
    } else {
      appContainer?.classList.remove("dark");
    }
  }, [isDarkMode]);

  useEffect(() => {
    const fetchUserStats = async () => {
      try {
        const token = localStorage.getItem("token");
        const userId = localStorage.getItem("userId");
        
        if (!token || !userId) {
          navigate("/login");
          return;
        }

        
        // Mock API call for active listings
        const listingsResponse = await fetch(`${BASE_URL}/api/listings/user/${userId}`, {
          headers: { Authorization: `Bearer ${token}` }
        }).catch(() => {
          return { 
            ok: true, 
            json: () => Promise.resolve({ activeListings: Math.floor(Math.random() * 10) }) 
          };
        });

        // Mock API call for bids
        const bidsResponse = await fetch(`${BASE_URL}/api/bids/user/${userId}`, {
          headers: { Authorization: `Bearer ${token}` }
        }).catch(() => {
          // Return mock data if endpoint doesn't exist
          return { 
            ok: true, 
            json: () => Promise.resolve({ 
              totalBids: Math.floor(Math.random() * 25), 
              activeBids: Math.floor(Math.random() * 10) 
            }) 
          };
        });

        // Mock API call for sales
        const salesResponse = await fetch(`${BASE_URL}/api/sales/user/${userId}`, {
          headers: { Authorization: `Bearer ${token}` }
        }).catch(() => {
          // Return mock data if endpoint doesn't exist
          return { 
            ok: true, 
            json: () => Promise.resolve({ 
              totalSales: Math.floor(Math.random() * 10) * 50 
            }) 
          };
        });

        if (listingsResponse.ok && bidsResponse.ok && salesResponse.ok) {
          const listingsData = await listingsResponse.json();
          const bidsData = await bidsResponse.json();
          const salesData = await salesResponse.json();

          setUserStats({
            activeListings: listingsData.activeListings || 0,
            totalBids: bidsData.totalBids || 0,
            activeBids: bidsData.activeBids || 0,
            totalSales: salesData.totalSales || 0
          });
        }
      } catch (error) {
        console.error("Error fetching user stats:", error);
      } finally {
        setLoading(false);
      }
    };

    fetchUserStats();
  }, [navigate]);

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
    <div className="dal-dashboard-container">
      <div className="dal-dashboard-sidebar">
        <img 
          src={DalLogo} 
          alt="Logo" 
          className="dal-dashboard-logo" 
          onClick={() => navigate("/dashboard")} 
        />
        <div className="dal-dashboard-sidebar-icons">
          <DalIconButton Icon={LayoutGrid} onClick={() => navigate("/dashboard")} />
          <DalIconButton Icon={ShoppingBag} onClick={() => navigate("/buying")} />
          <DalIconButton Icon={FileText} onClick={() => navigate("/selling")} />
          <DalIconButton Icon={Heart} onClick={() => navigate("/wishlist")} />
          <DalIconButton Icon={User} onClick={() => navigate("/profilepage")} />
          <DalIconButton Icon={Settings} onClick={() => navigate("/settings")} />
          <DalIconButton 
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
            <DalIconButton Icon={Bell} onClick={() => navigate("/notifications")} />
            <DalIconButton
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

          <div className="dal-dashboard-stats-section">
            <h2 className="dal-dashboard-section-title">Your Marketplace Activity</h2>
            <div className="dal-dashboard-stats-grid">
              <div className="dal-dashboard-stat-card blue" onClick={() => navigate("/selling")}>
                <div className="dal-dashboard-stat-icon">
                  <PackageOpen size={24} />
                </div>
                <div className="dal-dashboard-stat-content">
                  <h3 className="dal-dashboard-stat-title">Active Listings</h3>
                  <p className="dal-dashboard-stat-value">{loading ? "Loading..." : userStats.activeListings}</p>
                  <div className="dal-dashboard-stat-footer">
                    <span>Current listings</span>
                    <ArrowUpRight size={16} />
                  </div>
                </div>
              </div>
              
              <div className="dal-dashboard-stat-card green" onClick={() => navigate("/buying")}>
                <div className="dal-dashboard-stat-icon">
                  <DollarSign size={24} />
                </div>
                <div className="dal-dashboard-stat-content">
                  <h3 className="dal-dashboard-stat-title">Active Bids</h3>
                  <p className="dal-dashboard-stat-value">{loading ? "Loading..." : userStats.activeBids}</p>
                  <div className="dal-dashboard-stat-footer">
                    <span>Ongoing auctions</span>
                    <ArrowUpRight size={16} />
                  </div>
                </div>
              </div>
              
              <div className="dal-dashboard-stat-card purple">
                <div className="dal-dashboard-stat-icon">
                  <BarChart3 size={24} />
                </div>
                <div className="dal-dashboard-stat-content">
                  <h3 className="dal-dashboard-stat-title">Total Bids</h3>
                  <p className="dal-dashboard-stat-value">{loading ? "Loading..." : userStats.totalBids}</p>
                  <div className="dal-dashboard-stat-footer">
                    <span>All time</span>
                  </div>
                </div>
              </div>
              
              <div className="dal-dashboard-stat-card amber" onClick={() => navigate("/selling")}>
                <div className="dal-dashboard-stat-icon">
                  <ShoppingBag size={24} />
                </div>
                <div className="dal-dashboard-stat-content">
                  <h3 className="dal-dashboard-stat-title">Total Sales</h3>
                  <p className="dal-dashboard-stat-value">{loading ? "Loading..." : `$${userStats.totalSales}`}</p>
                  <div className="dal-dashboard-stat-footer">
                    <span>Revenue generated</span>
                    <ArrowUpRight size={16} />
                  </div>
                </div>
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