import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import {
  LayoutGrid,
  FileText,
  Heart,
  Star,
  User,
  Settings,
  LogOut,
  Bell,
  Moon,
  Sun,
  Search,
  Receipt,
  ArrowDown,
  FileText2,
  Download,
  Eye,
} from "lucide-react";
import "../css/Cart.css"; // We can reuse Cart CSS for now
import DalLogo from "../assets/Dalhousie Logo.svg";
import smillingWoman from "../assets/smillingWoman.jpg";
import { BASE_URL } from "../constant_url";
import CartCounter from "../component/CartCounter";

const IconButton = ({ Icon, onClick, darkModeIcon = false, title }) => (
  <button
    onClick={onClick}
    className={`icon-button ${darkModeIcon ? "dark-mode-icon" : ""}`}
    title={title}
  >
    <Icon className="icon" />
  </button>
);

const OrderItem = ({ order, isDarkMode }) => {
  const [isExpanded, setIsExpanded] = useState(false);
  
  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  };
  
  const getStatusColor = (status) => {
    switch(status) {
      case 'PAID':
        return 'text-green-500';
      case 'PENDING':
        return 'text-yellow-500';
      case 'SHIPPED':
        return 'text-blue-500';
      case 'CANCELLED':
        return 'text-red-500';
      default:
        return '';
    }
  };
  
  return (
    <div className={`cart-item ${isDarkMode ? "dark" : ""}`}>
      <div className="order-header" style={{ display: 'flex', justifyContent: 'space-between', width: '100%', cursor: 'pointer' }} onClick={() => setIsExpanded(!isExpanded)}>
        <div>
          <h3>Order #{order.orderId}</h3>
          <p>Placed: {formatDate(order.createdAt || new Date())}</p>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '20px' }}>
          <span className={getStatusColor(order.status)}>{order.status || 'PENDING'}</span>
          <span>${order.total.toFixed(2)}</span>
          <ArrowDown className={`transition-transform ${isExpanded ? 'rotate-180' : ''}`} />
        </div>
      </div>
      
      {isExpanded && (
        <div className="order-details" style={{ marginTop: '10px', width: '100%' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '10px' }}>
            <button className="order-action-btn" style={{ display: 'flex', alignItems: 'center', gap: '5px', padding: '5px 10px', background: '#f0f0f0', borderRadius: '4px' }}>
              <Eye size={16} />
              View Details
            </button>
            <button className="order-action-btn" style={{ display: 'flex', alignItems: 'center', gap: '5px', padding: '5px 10px', background: '#f0f0f0', borderRadius: '4px' }}>
              <Download size={16} />
              Download Receipt
            </button>
          </div>
          
          <h4 style={{ marginBottom: '8px' }}>Order Items:</h4>
          <div className="order-items-list" style={{ borderTop: '1px solid #eee', paddingTop: '10px' }}>
            {order.items.map((item, idx) => (
              <div key={idx} style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '5px' }}>
                <span>{item.title || 'Product'} × {item.quantity || 1}</span>
                <span>${((item.price || 0) * (item.quantity || 1)).toFixed(2)}</span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};

const Orders = () => {
  const navigate = useNavigate();
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Sample order data (in a real app, this would come from an API)
  const sampleOrders = [
    {
      orderId: "ORD123456",
      createdAt: new Date(Date.now() - 2 * 24 * 60 * 60 * 1000),
      status: "PAID",
      total: 245.99,
      items: [
        { title: "MacBook Air M1", price: 199.99, quantity: 1 },
        { title: "Wireless Mouse", price: 23.00, quantity: 2 }
      ]
    },
    {
      orderId: "ORD123457",
      createdAt: new Date(Date.now() - 7 * 24 * 60 * 60 * 1000),
      status: "SHIPPED",
      total: 89.97,
      items: [
        { title: "Bluetooth Headphones", price: 59.99, quantity: 1 },
        { title: "Phone Case", price: 29.98, quantity: 1 }
      ]
    },
    {
      orderId: "ORD123458",
      createdAt: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000),
      status: "DELIVERED",
      total: 349.99,
      items: [
        { title: "iPad", price: 349.99, quantity: 1 }
      ]
    }
  ];

  useEffect(() => {
    const fetchOrders = async () => {
      try {
        // In a real app, you would fetch from API:
        // const userId = localStorage.getItem("userId");
        // const token = localStorage.getItem("token");
        
        // const response = await fetch(`${BASE_URL}/api/orders/${userId}`, {
        //   headers: {
        //     Authorization: `Bearer ${token}`,
        //   },
        // });
        
        // if (!response.ok) {
        //   throw new Error("Failed to fetch orders");
        // }
        
        // const data = await response.json();
        // setOrders(data);

        // For now, use sample data
        setOrders(sampleOrders);
        setLoading(false);
      } catch (err) {
        setError(err.message || "Error fetching orders");
        setLoading(false);
      }
    };

    const prefersDark = window.matchMedia("(prefers-color-scheme: dark)").matches;
    setIsDarkMode(prefersDark);
    fetchOrders();
  }, []);

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    navigate("/login");
  };

  if (loading) {
    return <div>Loading orders...</div>;
  }

  if (error) {
    return <div className="error-message">{error}</div>;
  }

  return (
    <div className={`app-container ${isDarkMode ? "dark" : ""}`}>
      <div className="sidebar">
        <img src={DalLogo} alt="Logo" className="logo" onClick={() => navigate("/buying")} />

        <div className="sidebar-icons">
          <IconButton Icon={LayoutGrid} onClick={() => navigate("/")} />
          <IconButton Icon={FileText} onClick={() => console.log("Files clicked")} />
          <IconButton Icon={Heart} onClick={() => navigate("/wishlist")} />
          <IconButton Icon={Star} onClick={() => console.log("Star clicked")} />
          <IconButton Icon={User} onClick={() => navigate("/profile")} />
          <IconButton Icon={Settings} onClick={() => navigate("/settings")} />
          <IconButton className="LogOut-Icon" Icon={LogOut} onClick={handleLogout} />
        </div>
      </div>

      <div className="main-content">
        <div className="top-bar">
          <div className="search-container-mpListing">
            <input type="text" placeholder="Search orders..." className="search-input" />
            <Search className="search-icon" />
          </div>
          <div className="top-bar-icons">
            <CartCounter
              onClick={() => navigate("/cart")}
              onCartUpdate={(count) => console.log("Cart updated:", count)}
            />
            <IconButton
              Icon={Receipt}
              onClick={() => navigate("/orders")}
              title="Orders & Receipts"
            />
            <IconButton
              Icon={Bell}
              onClick={() => console.log("Notifications clicked")}
            />
            <IconButton
              Icon={isDarkMode ? Sun : Moon}
              onClick={() => setIsDarkMode(!isDarkMode)}
              darkModeIcon={true}
            />
            <img src={smillingWoman} alt="Profile" className="profile-image" />
          </div>
        </div>

        <div className="cart-content">
          <div className="cart-container">
            <h1>My Orders</h1>

            <div className="cart-grid" style={{ gridTemplateColumns: "1fr" }}>
              <div className="cart-items">
                {orders.length === 0 ? (
                  <div className="empty-orders" style={{ textAlign: 'center', padding: '40px 20px' }}>
                    <Receipt size={64} style={{ margin: '0 auto 20px', opacity: 0.5 }} />
                    <h2>No orders yet</h2>
                    <p>When you place orders, they will appear here</p>
                    <button
                      className="cart-button"
                      onClick={() => navigate("/buying")}
                      style={{ margin: '20px auto 0', display: 'block' }}
                    >
                      Start Shopping
                    </button>
                  </div>
                ) : (
                  orders.map((order) => (
                    <OrderItem
                      key={order.orderId}
                      order={order}
                      isDarkMode={isDarkMode}
                    />
                  ))
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Orders;