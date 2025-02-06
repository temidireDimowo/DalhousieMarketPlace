import { Link } from "react-router-dom";
import "./Dashboard.css";
import Announcements from "./Announcements";
import TrendingItems from "./TrendingItems";
import logo from "../DalMarketPlace logo.png";

const Dashboard = () => {
  return (
    <div className="dashboard-container">
       {/* Sidebar */}
       <nav className="sidebar">
        <div className="logo-container">
          <img src={logo} alt="Dalhousie Marketplace" className="sidebar-logo" />
        </div>
        <ul>
          <li><Link to="/selling">🛒 Sell Items</Link></li>
          <li><Link to="/buying">💰 Buy Items</Link></li>
          <li><Link to="/profile">👤 Profile</Link></li>
          <li><Link to="/messages">💬 Messages</Link></li>
        </ul>
      </nav>

      <div className="dashboard-content">
        <h1>Welcome to Dalhousie Marketplace! 🎉</h1>
        <p>Find great deals or sell your items easily!</p>

        <Announcements />
        <TrendingItems />
      </div>
    </div>
  );
};

export default Dashboard;
