import React, { useState, useEffect } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import {
  Heart,
  ChevronDown,
  DollarSign,
  Gavel
} from "lucide-react";
import "../css/BuyingPage.css";
import { BASE_URL } from "../constant_url";
import PriceFilter from "../component/PriceFilter";
import axios from "axios";

// CategoryDropdown component definition
const CategoryDropdown = ({
  categories,
  selectedCategory,
  onSelectCategory,
}) => {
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

// Pagination component definition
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

// Add a new BidFilter component
const BidFilter = ({ onBidFilterChange, biddableOnly }) => {
  return (
    <div className="bid-filter">
      <button 
        onClick={() => onBidFilterChange(!biddableOnly)}
        className={`bid-filter-button ${biddableOnly ? 'active' : ''}`}
      >
        <Gavel className="icon" />
        <span>{biddableOnly ? 'All Items' : 'Biddable Only'}</span>
      </button>
    </div>
  );
};

// ProductCard component definition
const ProductCard = ({ product, onToggleWishlist }) => {
  const [isWishlisted, setIsWishlisted] = useState(false);
  const [imageUrl, setImageUrl] = useState(null);
  const [isAddingToCart, setIsAddingToCart] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchImage = async () => {
      try {
        const token = localStorage.getItem("token");
        if (!token) {
          navigate("/login");
          return;
        }

        //fetch the image metadata
        const imagesResponse = await fetch(
          `${BASE_URL}/api/listings/${product.id}/images`,
          {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          }
        );

        if (imagesResponse.ok) {
          const imagesData = await imagesResponse.json();
          // Find the primary image or use the first image
          const primaryImage =
            imagesData.find((img) => img.isPrimary) || imagesData[0];

          if (primaryImage) {
            // Fetch the actual image using the URL from the metadata
            const imageResponse = await fetch(
              `${BASE_URL}${primaryImage.url}`,
              {
                headers: {
                  Authorization: `Bearer ${token}`,
                },
              }
            );

            if (imageResponse.ok) {
              const blob = await imageResponse.blob();
              const objectUrl = URL.createObjectURL(blob);
              setImageUrl(objectUrl);
            }
          }
        }

        // Check wishlist status
        const isInWishlist = await checkWishlistStatus(product.id);
        setIsWishlisted(isInWishlist);
      } catch (error) {
        console.error("Error fetching image:", error);
        if (error.response?.status === 401) {
          navigate("/login");
        }
      }
    };

    fetchImage();

    // Cleanup function
    return () => {
      if (imageUrl) {
        URL.revokeObjectURL(imageUrl);
      }
    };
  }, [product.id, navigate, imageUrl]);

  const checkWishlistStatus = async (productId) => {
    try {
      const token = localStorage.getItem("token");
      const userId = localStorage.getItem("userId");

      if (!token || !userId) {
        return false;
      }

      const response = await fetch(`${BASE_URL}/api/wishlist/${userId}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.ok) {
        const wishlistData = await response.json();
        return (
          wishlistData.wishlistItems?.some(
            (item) => item.listing.id === productId
          ) || false
        );
      }
      return false;
    } catch (error) {
      console.error("Error checking wishlist status:", error);
      return false;
    }
  };

  const handleWishlist = async (e) => {
    e.preventDefault();
    try {
      const token = localStorage.getItem("token");
      const userId = localStorage.getItem("userId");

      if (!token || !userId) {
        navigate("/login");
        return;
      }

      const endpoint = isWishlisted
        ? `${BASE_URL}/api/wishlist/${userId}/items/${product.id}`
        : `${BASE_URL}/api/wishlist/${userId}/add/${product.id}`;

      const response = await fetch(endpoint, {
        method: isWishlisted ? "DELETE" : "POST",
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "application/json",
        },
      });

      if (response.ok) {
        setIsWishlisted(!isWishlisted);
        onToggleWishlist(product.id);
      } else if (response.status === 401) {
        navigate("/login");
      } else {
        throw new Error(
          `Failed to ${isWishlisted ? "remove from" : "add to"} wishlist`
        );
      }
    } catch (error) {
      console.error("Error updating wishlist:", error);
      if (error.response?.status === 401) {
        navigate("/login");
      } else {
        alert("Failed to update wishlist. Please try again.");
      }
    }
  };

  const handleCardClick = (e) => {
    if (
      e.target.closest(".cart-button") ||
      e.target.closest(".wishlist-button")
    ) {
      return;
    }
    navigate(`/listing/${product.id}`);
  };

  const handleAddToCart = async () => {
    if (isAddingToCart) return;
    
    // If product is biddable, navigate to listing page
    if (product.biddingAllowed) {
      navigate(`/listing/${product.id}`);
      return;
    }

    try {
      setIsAddingToCart(true);
      const token = localStorage.getItem("token");
      const userId = localStorage.getItem("userId");

      if (!token) {
        navigate("/login");
        return;
      }

      if (!userId) {
        console.warn("User ID not found. Unable to add item to cart.");
        alert("Please login again to add items to cart.");
        navigate("/login");
        return;
      }

      const response = await fetch(
        `${BASE_URL}/api/cart/${userId}/add/${product.id}?quantity=1`,
        {
          method: "POST",
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        }
      );

      if (response.ok) {
        window.dispatchEvent(new Event("cartUpdate"));
        localStorage.setItem("cartLastUpdated", Date.now().toString());
        alert("Added to cart successfully!");
      } else if (response.status === 401) {
        navigate("/login");
      } else {
        throw new Error("Failed to add item to cart");
      }
    } catch (error) {
      console.error("Error adding to cart:", error);
      alert("Failed to add item to cart. Please try again.");
    } finally {
      setIsAddingToCart(false);
    }
  };

  return (
    <div className="product-card-buying" onClick={handleCardClick}>
      <button onClick={handleWishlist} className="wishlist-button">
        <Heart
          className={`heart-icon ${isWishlisted ? "wishlist-active" : ""}`}
        />
      </button>

      {product.biddingAllowed && (
        <div className="biddable-badge">
          <Gavel className="gavel-icon" />
          Biddable
        </div>
      )}

      <div className="product-image-container">
        <img
          src={imageUrl || "/api/placeholder/200/160"}
          alt={product.title}
          className="product-image"
        />
      </div>

      <div className="product-info">
        <h3 className="product-title multi-line-description-1">
          {product.title}
        </h3>
        <p className="product-description multi-line-description-2">
          {product.description}
        </p>
        <div className="product-price-row">
          {product.biddingAllowed ? (
            <span className="product-price">From ${product.startingBid}</span>
          ) : (
            <span className="product-price">${product.price}</span>
          )}
          
          <button
            className={`cart-button ${isAddingToCart ? "disabled" : ""}`}
            onClick={handleAddToCart}
            disabled={isAddingToCart}
          >
            {product.biddingAllowed ? (
              <>
                <Gavel className="w-4 h-4" />
                Bid Now
              </>
            ) : (
              <>
                {isAddingToCart ? "Adding..." : "Add to Cart"}
              </>
            )}
          </button>
        </div>
      </div>
    </div>
  );
};

// ProductGrid component
const ProductGrid = ({ searchQuery }) => {
  const [selectedCategory, setSelectedCategory] = useState("All");
  const [currentPage, setCurrentPage] = useState(1);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [priceRange, setPriceRange] = useState({ min: 0, max: Infinity });
  const [biddableOnly, setBiddableOnly] = useState(false); // New state for bid filter
  const navigate = useNavigate();
  const itemsPerPage = 10;
  const [categories, setCategories] = useState([]);

  useEffect(() => {
    const fetchProducts = async () => {
      try {
        const token = localStorage.getItem("token");
        if (!token) {
          navigate("/login");
          return;
        }

        // Use different endpoint if biddable only is selected
        const endpoint = biddableOnly 
          ? `${BASE_URL}/api/listings/biddable` 
          : `${BASE_URL}/api/listings`;
          
        const searchParam = searchQuery
          ? `?keyword=${encodeURIComponent(searchQuery)}`
          : "";
          
        const response = await fetch(`${endpoint}${searchParam}`, {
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
  }, [navigate, searchQuery, biddableOnly]); // Added biddableOnly to dependencies

  // Fetching categories
  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const response = await axios.get(`${BASE_URL}/api/categories`);
        if (response.data && Array.isArray(response.data)) {
          // Add "All" to the beginning of the categories array
          setCategories([
            "All",
            ...response.data.map((category) => category.name),
          ]);
        } else {
          console.error(
            "Error: Categories data is missing or not an array",
            response.data
          );
        }
      } catch (error) {
        console.error("Error fetching categories:", error);
      }
    };

    fetchCategories();
  }, []);

  const handlePriceChange = (newPriceRange) => {
    setPriceRange(newPriceRange);
    setCurrentPage(1); // Reset to first page when filter changes
  };

  const handleBidFilterChange = (newValue) => {
    setBiddableOnly(newValue);
    setCurrentPage(1); // Reset to first page when filter changes
  };

  const filteredProducts = products.filter((product) => {
    const categoryMatch =
      selectedCategory === "All" ||
      product.categoryId === categories.indexOf(selectedCategory);
    const searchMatch =
      !searchQuery ||
      product.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
      product.description.toLowerCase().includes(searchQuery.toLowerCase());
    const priceMatch =
      product.price >= priceRange.min &&
      (priceRange.max === Infinity || product.price <= priceRange.max);

    return categoryMatch && searchMatch && priceMatch;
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
      <div
        className="products-header"
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          padding: "0 20px",
        }}
      >
        <div className="filter-container">
          <CategoryDropdown
            categories={categories}
            selectedCategory={selectedCategory}
            onSelectCategory={setSelectedCategory}
          />
          <PriceFilter onPriceChange={handlePriceChange} />
          <BidFilter 
            onBidFilterChange={handleBidFilterChange}
            biddableOnly={biddableOnly}
          />
        </div>
        <div className="best-deals">
          <DollarSign className="dollar-icon" />
          <span>Best Deals</span>
        </div>
      </div>

      <div className="product-grid">
        {filteredProducts.length > 0 ? (
          currentProducts.map((product) => (
            <ProductCard
              key={product.id}
              product={product}
              onToggleWishlist={handleToggleWishlist}
            />
          ))
        ) : (
          <div className="no-products-message">
            <p>No products found matching your criteria</p>
          </div>
        )}
      </div>

      {totalPages > 1 && (
        <Pagination
          currentPage={currentPage}
          totalPages={totalPages}
          onPageChange={setCurrentPage}
        />
      )}
    </div>
  );
};

const BuyingPage = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const [searchQuery, setSearchQuery] = useState(
    new URLSearchParams(location.search).get("keyword") || ""
  );

  useEffect(() => {
    const token = localStorage.getItem("token");
    if (!token) {
      navigate("/login");
      return;
    }
  }, [navigate]);

  useEffect(() => {
    const params = new URLSearchParams(location.search);
    setSearchQuery(params.get("keyword") || "");
  }, [location.search]);

  return (
    <div className="content-wrapper">
      <ProductGrid searchQuery={searchQuery} />
    </div>
  );
};

export default BuyingPage;