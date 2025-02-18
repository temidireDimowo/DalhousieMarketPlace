import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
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
  Share2,
  ArrowLeft,
  ArrowRight,
  X
} from 'lucide-react';
import '../css/MarketplaceListing.css';
import DalLogo from '../assets/Dalhousie Logo.svg';
import smillingWoman from '../assets/smillingWoman.jpg';
import CarForSale from '../assets/CarForSale.jpg';

const IconButton = ({ Icon, onClick, darkModeIcon = false }) => (
  <button 
    onClick={onClick}
    className={`icon-button ${darkModeIcon ? 'dark-mode-icon' : ''}`}
  >
    <Icon className="icon" />
  </button>
);

const MarketplaceListing = () => {
  const navigate = useNavigate();
  const [message, setMessage] = useState('');
  const [currentImageIndex, setCurrentImageIndex] = useState(0);
  const [isLiked, setIsLiked] = useState(false);
  const [isDarkMode, setIsDarkMode] = useState(false);

  useEffect(() => {
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    setIsDarkMode(prefersDark);
  }, []);

  useEffect(() => {
    const appContainer = document.querySelector('.app-container');
    if (isDarkMode) {
      appContainer.classList.add('dark');
    } else {
      appContainer.classList.remove('dark');
    }
  }, [isDarkMode]);

  const images = [CarForSale];

  const nextImage = () => {
    setCurrentImageIndex((prev) => (prev + 1) % images.length);
  };

  const previousImage = () => {
    setCurrentImageIndex((prev) => (prev - 1 + images.length) % images.length);
  };

  const handleShare = async () => {
    try {
      if (navigator.share) {
        await navigator.share({
          title: '1976 Chevrolet',
          text: 'Check out this 1976 Chevrolet for $300',
          url: window.location.href
        });
      } else {
        await navigator.clipboard.writeText(window.location.href);
        alert('Link copied to clipboard!');
      }
    } catch (error) {
      console.error('Error sharing:', error);
    }
  };

  const handleAddToCart = () => {
    console.log('Added to cart');
    navigate('/cart');
  };

  return (
    <div className="app-container">
      <div className="sidebar">
        <img
          src={DalLogo}
          alt="Logo"
          className="logo"
        />
        <div className="sidebar-icons">
          <IconButton Icon={LayoutGrid} onClick={() => navigate('/')} />
          <IconButton Icon={FileText} onClick={() => console.log('Files clicked')} />
          <IconButton Icon={Heart} onClick={() => console.log('Heart clicked')} />
          <IconButton Icon={Star} onClick={() => console.log('Star clicked')} />
          <IconButton Icon={User} onClick={() => console.log('User clicked')} />
          <IconButton Icon={Settings} onClick={() => console.log('Settings clicked')} />
          <IconButton className="LogOut-Icon" Icon={LogOut} onClick={() => console.log('Logout clicked')} />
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
            <IconButton Icon={ShoppingCart} onClick={() => navigate('/cart')} />
            <IconButton Icon={Bell} onClick={() => console.log('Notifications clicked')} />
            <IconButton 
              Icon={isDarkMode ? Sun : Moon} 
              onClick={() => setIsDarkMode(!isDarkMode)} 
              darkModeIcon={true}
            />
            <img
              src={smillingWoman}
              alt="Profile"
              className="profile-image"
            />
          </div>
        </div>

        <div className="content-area">
          <div className="product-card">
            <button className="close-button" onClick={() => navigate('/')}>
              <X className="w-5 h-5" />
            </button>
            <div className="relative">
              <div className="image-container">
                <img
                  src={images[currentImageIndex]}
                  alt="Car for Sale"
                  className="product-image"
                />
                <button 
                  onClick={previousImage}
                  className="nav-button left"
                  disabled={images.length <= 1}
                >
                  <ArrowLeft className="w-5 h-5" />
                </button>
                <button 
                  onClick={nextImage}
                  className="nav-button right"
                  disabled={images.length <= 1}
                >
                  <ArrowRight className="w-5 h-5" />
                </button>
              </div>

              <div className="product-info">
                <div className="product-header">
                  <div className="product-title">
                    <h2><b>1976 Chevrolet</b></h2>
                    <p className="price">$300</p>
                    <p className="listing-date">Listed - 3 weeks ago</p>
                  </div>
                  <div className="action-buttons">
                    <button onClick={handleShare} className="action-button">
                      <Share2 className="w-5 h-5" />
                    </button>
                    <button onClick={() => setIsLiked(!isLiked)} className="action-button">
                      <Heart className={`w-5 h-5 ${isLiked ? 'liked' : ''}`} />
                    </button>
                    <button 
                      onClick={handleAddToCart}
                      className="add-to-cart-button"
                    >
                      <ShoppingCart className="w-5 h-5" />
                      Add to Cart
                    </button>
                  </div>
                </div>

                <div className="product-details">
                  <p className="condition">
                    <span className="label">Condition:</span> 
                    <span className="value">Used Like New</span>
                  </p>
                  <div className="description">
                    <h2>Description</h2>
                    <p>
                      Paper work in hand, does run and drive but starter is going out, needs an alignment, 
                      tags 2025, fully built small block 350, 3,000 obo.
                    </p>
                  </div>
                </div>

                <div className="message-form">
                  <div className="seller-info">
                    <img src={smillingWoman} alt="Jane Doe" className="seller-image" />
                    <div>
                      <h3>Jane Doe</h3>
                      <div className="rating">
                        <div className="stars">
                          {[1, 2, 3].map((n) => (
                            <span key={n} className="star filled">★</span>
                          ))}
                          {[4, 5].map((n) => (
                            <span key={n} className="star">★</span>
                          ))}
                        </div>
                        <span className="rating-count">(10)</span>
                      </div>
                    </div>
                  </div>

                  <div className="message-section">
                    <span>Send seller a message</span>
                    <textarea
                      placeholder="Hi, is this available?"
                      value={message}
                      onChange={(e) => setMessage(e.target.value)}
                    />
                    <button className="send-button">Send</button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default MarketplaceListing;