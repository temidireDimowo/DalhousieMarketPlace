import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "../css/Dashboard.css";
import TrendingItems from "./TrendingItems";
import Announcements from "./Announcements";
import { useDarkMode } from "../pages/DarkModeContext";



const Dashboard = () => {
  const navigate = useNavigate();
  const { isDarkMode } = useDarkMode();

  useEffect(() => {
    const token = localStorage.getItem("token");
    if (!token) {
      navigate("/login");
      return;
    }

  }, [navigate]);



  return (

    <div className={`dashboard-content ${isDarkMode ? "dark" : ""}`}>

    <div className="dashboard-welcome-section">
            <h1>Welcome to Dalhousie Marketplace 🎉</h1>
            <p>Find great deals or sell your items easily!</p>
          </div>

          <Announcements />

          <div className="dashboard-trending-section">
            <TrendingItems />
          </div>
    </div>
  );
};

export default Dashboard;
