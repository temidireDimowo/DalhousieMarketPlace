import React, { useState, useEffect } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import {
  LayoutGrid, FileText, Heart, Star, User, Settings, LogOut, Bell, Moon, Sun, Search, ChevronDown, DollarSign,
} from "lucide-react";
import "../css/BuyingPage.css";
import DalLogo from "../assets/Dalhousie Logo.svg";
import smillingWoman from "../assets/smillingWoman.jpg";
import { BASE_URL } from "../constant_url";
import CartCounter from "../component/CartCounter";



const IconButton = ({ Icon, onClick, darkModeIcon = false }) => (
  <button
    onClick={onClick}
    className={`icon-button ${darkModeIcon ? "dark-mode-icon" : ""}`}
  >
    <Icon className="icon" />
  </button>
);


const ProductCard = ({ product, onToggleWishlist }) => {
  const [isWishlisted, setIsWishlisted] = useState(false);
  const [imageUrl, setImageUrl] = useState(null);
  const [isAddingToCart, setIsAddingToCart] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    let objectUrl = '';
    
    const fetchData = async () => {
      try {
        const token = localStorage.getItem('token');
        if (!token) {
          navigate('/login');
          return;
        }
  
        // Fetch listing image
        const metadataResponse = await fetch(
          `${BASE_URL}/api/listings/${product.id}/images`,
          {
            headers: {
              'Authorization': `Bearer ${token}`
            }
          }
        );
  
        if (metadataResponse.ok) {
          const imageMetadata = await metadataResponse.json();
          const primaryImage = imageMetadata.find(img => img.isPrimary) || imageMetadata[0];
          
          if (primaryImage) {
            const imageResponse = await fetch(primaryImage.url, {
              headers: {
                'Authorization': `Bearer ${token}`
              }
            });
            if (imageResponse.ok) {
              const blob = await imageResponse.blob();
              objectUrl = URL.createObjectURL(blob);
              setImageUrl(objectUrl);
            }
          }
        }
  
        // Check wishlist status
        const isInWishlist = await checkWishlistStatus(product.id);
        setIsWishlisted(isInWishlist);
  
      } catch (error) {
        console.error('Error fetching data:', error);
        if (error.response?.status === 401) {
          navigate('/login');
        }
      }
    };
  
    fetchData();
  
    return () => {
      if (objectUrl) {
        URL.revokeObjectURL(objectUrl);
      }
    };
  }, [product.id, navigate]);

  
  const handleWishlist = async (e) => {
    e.preventDefault();
    try {
      const token = localStorage.getItem('token');
      const userId = localStorage.getItem('userId');
  
      if (!token || !userId) {
        navigate('/login');
        return;
      }
  
      const endpoint = isWishlisted 
        ? `${BASE_URL}/api/wishlist/${userId}/items/${product.id}`  // Endpoint for removing item
        : `${BASE_URL}/api/wishlist/${userId}/add/${product.id}`;   // Endpoint for adding item
      
      const response = await fetch(endpoint, {
        method: isWishlisted ? 'DELETE' : 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });
  
      if (response.ok) {
        setIsWishlisted(!isWishlisted);
        onToggleWishlist(product.id);
      } else if (response.status === 401) {
        navigate('/login');
      } else {
        throw new Error(`Failed to ${isWishlisted ? 'remove from' : 'add to'} wishlist`);
      }
    } catch (error) {
      console.error('Error updating wishlist:', error);
      if (error.response?.status === 401) {
        navigate('/login');
      } else {
        alert('Failed to update wishlist. Please try again.');
      }
    }
  };
  

  const checkWishlistStatus = async (productId) => {
    try {
      const token = localStorage.getItem('token');
      const userId = localStorage.getItem('userId');
  
      if (!token || !userId) {
        return false;
      }
  
      const response = await fetch(`${BASE_URL}/api/wishlist/${userId}`, {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
  
      if (response.ok) {
        const wishlistData = await response.json();
        // Check if the product exists in the wishlist by matching listing.id
        return wishlistData.wishlistItems?.some(item => item.listing.id === productId) || false;
      }
      return false;
    } catch (error) {
      console.error('Error checking wishlist status:', error);
      return false;
    }
  };

  const handleCardClick = (e) => {
    // Don't navigate if clicking cart or wishlist buttons
    if (
      e.target.closest('.cart-button') ||
      e.target.closest('.wishlist-button')
    ) {
      return;
    }
    navigate(`/listing/${product.id}`);
  };

  const handleAddToCart = async () => {
    if (isAddingToCart) return;
  
    try {
      setIsAddingToCart(true);
      const token = localStorage.getItem('token');
      const userId = localStorage.getItem('userId');
  
      if (!token) {
        navigate('/login');
        return;
      }
  
      if (!userId) {
        console.warn('User ID not found. Unable to add item to cart.');
        alert('Please login again to add items to cart.');
        navigate('/login');
        return;
      }
  
      const response = await fetch(`${BASE_URL}/api/cart/${userId}/add/${product.id}?quantity=1`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });
  
      if (response.ok) {
        // Trigger multiple update mechanisms
        window.dispatchEvent(new Event('cartUpdate'));
        // Also trigger a storage event for cross-tab communication
        localStorage.setItem('cartLastUpdated', Date.now().toString());
        alert('Added to cart successfully!');
      } else if (response.status === 401) {
        navigate('/login');
      } else {
        throw new Error('Failed to add item to cart');
      }
    } catch (error) {
      console.error('Error adding to cart:', error);
      alert('Failed to add item to cart. Please try again.');
    } finally {
      setIsAddingToCart(false);
    }
  };
  
  return (
    <div className="product-card" onClick={handleCardClick}>
      <button onClick={handleWishlist} className="wishlist-button">
        <Heart className={`heart-icon ${isWishlisted ? "wishlist-active" : ""}`} />
      </button>

      <div className="product-image-container">
        <img
          src={imageUrl || "/api/placeholder/200/160"}
          alt={product.title}
          className="product-image"
        />
      </div>

      <div className="product-info">
        <h3 className="product-title multi-line-description-1">{product.title}</h3>
        <p className="product-description multi-line-description-2">{product.description}</p>
        <div className="product-price-row">
          <span className="product-price">${product.price}</span>
          <button 
            className={`cart-button ${isAddingToCart ? 'disabled' : ''}`}
            onClick={handleAddToCart}
            disabled={isAddingToCart}
          >
            {isAddingToCart ? 'Adding...' : 'Add to Cart'}
          </button>
        </div>
      </div>
    </div>
  );
};

const CategoryDropdown = ({ categories, selectedCategory, onSelectCategory }) => {
  const [isOpen, setIsOpen] = useState(false);

  return (
    <div className="category-dropdown">
      <button className="dropdown-button" onClick={() => setIsOpen(!isOpen)}>
        {selectedCategory || "All Categories"}
        <ChevronDown className="dropdown-icon" />
      </button>
      {isOpen && (
        <div className="dropdown-content">
          {categories.map((category) => (
            <button
              key={category}
              onClick={() => {
                onSelectCategory(category);
                setIsOpen(false);
              }}
              className="dropdown-item"
            >
              {category}
            </button>
          ))}
        </div>
      )}
    </div>
  );
};

const Pagination = ({ currentPage, totalPages, onPageChange }) => (
  <div className="pagination">
    {[...Array(totalPages)].map((_, index) => (
      <button
        key={index}
        onClick={() => onPageChange(index + 1)}
        className={`page-button ${currentPage === index + 1 ? "active" : ""}`}
      >
        {index + 1}
      </button>
    ))}
  </div>
);

const ProductGrid = ({ isDarkMode, searchQuery }) => { // ✅ Accept searchQuery
  const [selectedCategory, setSelectedCategory] = useState("All");
  const [currentPage, setCurrentPage] = useState(1);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();
  const itemsPerPage = 10;

  useEffect(() => {
    const fetchProducts = async () => {
      try {
        const token = localStorage.getItem("token");
        if (!token) {
          navigate("/login");
          return;
        }

        const searchParam = searchQuery ? `?keyword=${encodeURIComponent(searchQuery)}` : "";
        const response = await fetch(`${BASE_URL}/api/listings${searchParam}`, { // ✅ Pass keyword in API call
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        });

        if (!response.ok) {
          if (response.status === 401) {
            navigate("/login");
            return;
          }
          throw new Error("Failed to fetch listings");
        }

        const data = await response.json();
        setProducts(data);
      } catch (error) {
        console.error("Error fetching products:", error);
        if (error.response?.status === 401) {
          navigate("/login");
        }
      } finally {
        setLoading(false);
      }
    };

    fetchProducts();
  }, [navigate, searchQuery]); // ✅ Re-fetch when searchQuery changes

  const categories = [
    "All",
    "Electronics",
    "Furniture",
    "Clothing",
    "Books",
    "Sports",
    "Toys",
    "Health & Beauty",
    "Automotive",
    "Real Estate",
    "Others",
  ];

  // ✅ Updated filtering to include searchQuery
  const filteredProducts = products.filter((product) => {
    const categoryMatch =
      selectedCategory === "All" || product.categoryId === categories.indexOf(selectedCategory);
    const searchMatch =
      !searchQuery || product.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
      product.description.toLowerCase().includes(searchQuery.toLowerCase());

    return categoryMatch && searchMatch; // ✅ Must match both category & search
  });

  const totalPages = Math.ceil(filteredProducts.length / itemsPerPage);
  const currentProducts = filteredProducts.slice(
    (currentPage - 1) * itemsPerPage,
    currentPage * itemsPerPage
  );

  const handleToggleWishlist = async (productId) => {
    console.log(`Toggled wishlist for product ${productId}`);
  };

  if (loading) {
    return <div>Loading...</div>;
  }

  return (
    <div className="products-section">
      <div className="products-header">
        <CategoryDropdown
          categories={categories}
          selectedCategory={selectedCategory}
          onSelectCategory={setSelectedCategory}
        />
        <div className="best-deals">
          <DollarSign className="dollar-icon" />
          <span>Best Deals</span>
        </div>
      </div>

      <div className="product-grid">
        {currentProducts.length > 0 ? (
          currentProducts.map((product) => (
            <ProductCard key={product.id} product={product} onToggleWishlist={handleToggleWishlist} />
          ))
        ) : (
          <p>No products found</p> // ✅ Show message if no products match search
        )}
      </div>

      {totalPages > 1 && (
        <Pagination currentPage={currentPage} totalPages={totalPages} onPageChange={setCurrentPage} />
      )}
    </div>
  );
};

const BuyingPage = () => {
  const navigate = useNavigate();
  const location = useLocation(); // ✅ To get search query from URL
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [searchQuery, setSearchQuery] = useState(new URLSearchParams(location.search).get("keyword") || ""); // ✅ Get search term from URL

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (!token) {
      navigate('/login');
      return;
    }

    const prefersDark = window.matchMedia("(prefers-color-scheme: dark)").matches;
    setIsDarkMode(prefersDark);
  }, [navigate]);

  useEffect(() => {
    const appContainer = document.querySelector(".app-container");
    if (isDarkMode) {
      appContainer.classList.add("dark");
    } else {
      appContainer.classList.remove("dark");
    }
  }, [isDarkMode]);

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    navigate('/login');
  };

  // ✅ NEW: Handle search input and reload page
  const handleSearchChange = (e) => {
    setSearchQuery(e.target.value);
  };

  const handleSearchSubmit = (e) => {
    if (e.key === "Enter") {
      navigate(`/buying?keyword=${encodeURIComponent(searchQuery)}`); // ✅ Reloads with search query
    }
  };

  return (
    <div className="app-container">
      <div className="sidebar">
        <img src={DalLogo} alt="Logo" className="logo" onClick={() => navigate('/buying')} />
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
            {/* ✅ Now uses searchQuery state */}
            <input
              type="text"
              placeholder="Search Here"
              className="search-input"
              value={searchQuery}
              onChange={handleSearchChange}
              onKeyDown={handleSearchSubmit} // ✅ NEW: Reloads page on "Enter"
            />
            <Search className="search-icon" />
          </div>
          <div className="top-bar-icons">
            <CartCounter onClick={() => navigate("/cart")} />
            <IconButton Icon={Bell} onClick={() => navigate("/notifications")} />
            <IconButton
              Icon={isDarkMode ? Sun : Moon}
              onClick={() => setIsDarkMode(!isDarkMode)}
              darkModeIcon={true}
            />
            <img src={smillingWoman} alt="Profile" className="profile-image" />
          </div>
        </div>

        <div className="content-wrapper">
          {/* ✅ Now passes searchQuery to ProductGrid */}
          <ProductGrid isDarkMode={isDarkMode} searchQuery={searchQuery} />
        </div>
      </div>
    </div>
  );
};

export default BuyingPage;
