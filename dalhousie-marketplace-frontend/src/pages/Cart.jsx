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
  Trash2,
  Plus,
  Minus,
  X
} from 'lucide-react';
import '../css/Cart.css';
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

const CartItem = ({ item, onUpdateQuantity, onRemove, isDarkMode }) => (
  <div className={`cart-item ${isDarkMode ? 'dark' : ''}`}>
    <img src={item.image} alt={item.name} className="cart-item-image" />
    <div className="cart-item-details">
      <h3>{item.name}</h3>
      <p className="seller">Seller: {item.seller}</p>
      <p className="condition">Condition: {item.condition}</p>
    </div>
    <div className="cart-item-actions">
      <div className="quantity-controls">
        <button onClick={() => onUpdateQuantity(item.id, item.quantity - 1)}>
          <Minus className="w-4 h-4" />
        </button>
        <span>{item.quantity}</span>
        <button onClick={() => onUpdateQuantity(item.id, item.quantity + 1)}>
          <Plus className="w-4 h-4" />
        </button>
      </div>
      <p className="price">${(item.price * item.quantity).toFixed(2)}</p>
      <button className="remove-button" onClick={() => onRemove(item.id)}>
        <Trash2 className="w-5 h-5" />
      </button>
    </div>
  </div>
);

const Cart = () => {
  const navigate = useNavigate();
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [cartItems, setCartItems] = useState([
    {
      id: 1,
      name: "1976 Chevrolet",
      seller: "Jane Doe",
      condition: "Used - Like New",
      price: 300.00,
      quantity: 1,
      image: CarForSale
    }
  ]);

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

  const updateQuantity = (itemId, newQuantity) => {
    if (newQuantity < 1) return;
    setCartItems(items =>
      items.map(item =>
        item.id === itemId ? { ...item, quantity: newQuantity } : item
      )
    );
  };

  const removeItem = (itemId) => {
    setCartItems(items => items.filter(item => item.id !== itemId));
  };

  const subtotal = cartItems.reduce((sum, item) => sum + (item.price * item.quantity), 0);
  const tax = subtotal * 0.15;
  const total = subtotal + tax;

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

        <div className="cart-content">
          <div className="cart-container">
            <h1>Shopping Cart ({cartItems.length} items)</h1>
            
            <div className="cart-grid">
              <div className="cart-items">
                {cartItems.map(item => (
                  <CartItem
                    key={item.id}
                    item={item}
                    onUpdateQuantity={updateQuantity}
                    onRemove={removeItem}
                    isDarkMode={isDarkMode}
                  />
                ))}
              </div>

              <div className={`cart-summary ${isDarkMode ? 'dark' : ''}`}>
                <h2>Order Summary</h2>
                <div className="summary-row">
                  <span>Subtotal</span>
                  <span>${subtotal.toFixed(2)}</span>
                </div>
                <div className="summary-row">
                  <span>Tax (15%)</span>
                  <span>${tax.toFixed(2)}</span>
                </div>
                <div className="summary-row total">
                  <span>Total</span>
                  <span>${total.toFixed(2)}</span>
                </div>
                <button className="checkout-button">
                  Proceed to Checkout
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Cart;