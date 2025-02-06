import { useState } from "react";
import { Link } from "react-router-dom";
import "./Sidebar.css";
import logo from "../DalMarketPlace logo.png";
const Sidebar = () => {
  const [isCollapsed, setIsCollapsed] = useState(false);

  return (
    <div className={`sidebar ${isCollapsed ? "collapsed" : ""}`}>
      <button className="toggle-btn" onClick={() => setIsCollapsed(!isCollapsed)}>
        {isCollapsed ? "➡" : "⬅"}
      </button>

      <div className="logo-container">
        <img src={logo} alt="Dalhousie Marketplace" className="sidebar-logo" />
      </div>

      <ul>
        <li><Link to="/dashboard">🏠 {isCollapsed ? "" : "Dashboard"}</Link></li>
        <li><Link to="/selling">🛒 {isCollapsed ? "" : "Sell Items"}</Link></li>
        <li><Link to="/buying">💰 {isCollapsed ? "" : "Buy Items"}</Link></li>
        <li><Link to="/profile">👤 {isCollapsed ? "" : "Profile"}</Link></li>
        <li><Link to="/messages">💬 {isCollapsed ? "" : "Messages"}</Link></li>
      </ul>
    </div>
  );
};

export default Sidebar;
