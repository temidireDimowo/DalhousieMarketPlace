import React from "react";
import "./Home.css";
import { Link } from "react-router-dom";

function Home() {
  return (
    <div className="home-container">
      {/* Header Section */}
      <header className="navbar">
        <h1 className="logo">Dalhousie Marketplace</h1>
        {/* <nav>
          <Link to="/register" className="nav-link">Register</Link>
          <Link to="/login" className="nav-link">Login</Link>
        </nav> */}
      </header>

      {/* <div className="content" style={{
        backgroundColor: 'white',
        color: 'black',
        padding: '20px',
        borderRadius: '10px',
        boxShadow: '0 4px 8px rgba(0, 0, 0, 0.1)'
      }}>
        <h2 className="tagline">Buy & Sell with Dalhousie Students</h2>
        <p className="description">Your trusted marketplace for trading books, electronics, furniture, and more.</p>
        <div className="cta-buttons">
          <Link to="/shop" className="shop-button">Start Shopping</Link>
          <Link to="/sell" className="sell-button">Sell an Item</Link>
        </div>
      </div> */}

      {/* Main Content Section */}
      <div className="content">
        <h2 className="tagline">Buy & Sell with Dalhousie Students</h2>
        <p className="description">Your trusted marketplace for trading books, electronics, furniture, and more.</p>
        <div className="cta-buttons">
          <Link to="/shop" className="shop-button">Start Shopping</Link>
          <Link to="/sell" className="sell-button">Sell an Item</Link>
        </div>
      </div>
    </div>
  );
}

export default Home;
