import React, { useState, useEffect } from "react";
import { useNavigate, useParams } from "react-router-dom";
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
  X,
} from "lucide-react";
import "../css/MarketplaceListing.css";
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

const MarketplaceListing = () => {
  const navigate = useNavigate();
  const { id } = useParams(); // Get listing ID from URL
  const [message, setMessage] = useState("");
  const [currentImageIndex, setCurrentImageIndex] = useState(0);
  // const [isLiked, setIsLiked] = useState(false);
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [listing, setListing] = useState(null);
  const [images, setImages] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [isWishlisted, setIsWishlisted] = useState(false);

  useEffect(() => {
    const prefersDark = window.matchMedia(
      "(prefers-color-scheme: dark)"
    ).matches;
    setIsDarkMode(prefersDark);
  }, []);

  // useEffect(() => {
  //   const appContainer = document.querySelector('.app-container');
  //   if (isDarkMode) {
  //     appContainer.classList.add('dark');
  //   } else {
  //     appContainer.classList.remove('dark');
  //   }
  // }, [isDarkMode]);

  const handleWishlist = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }
  
      // const response = await fetch(`${BASE_URL}/api/wishlist/${id}`, {
      //   method: isWishlisted ? 'DELETE' : 'POST',
      //   headers: {
      //     'Authorization': `Bearer ${token}`,
      //     'Content-Type': 'application/json'
      //   }
      // });
  
      // if (True) {
        setIsWishlisted(!isWishlisted);
        // Add visual feedback
        const heartIcon = document.querySelector('.heart-icon');
        if (heartIcon) {
          heartIcon.classList.toggle('liked');
        }
      // }
    } catch (error) {
      console.error('Error updating wishlist:', error);
      alert('Failed to update wishlist. Please try again.');
    }
  };

  useEffect(() => {
    const fetchListingDetails = async () => {
      try {
        const token = localStorage.getItem("token");
        if (!token) {
          navigate("/login");
          return;
        }

        // Fetch listing details
        const listingResponse = await fetch(`${BASE_URL}/api/listings/${id}`, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        });

        if (!listingResponse.ok) {
          throw new Error("Failed to fetch listing details");
        }

        const listingData = await listingResponse.json();
        setListing(listingData);

        // Fetch listing images
        const imagesResponse = await fetch(
          `${BASE_URL}/api/listings/${id}/images`,
          {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          }
        );

        if (!imagesResponse.ok) {
          throw new Error("Failed to fetch listing images");
        }

        const imagesData = await imagesResponse.json();
        // For each image, fetch the actual image data
        const imagePromises = imagesData.map(async (imageMetadata) => {
          const imageResponse = await fetch(imageMetadata.url, {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          });
          const imageBlob = await imageResponse.blob();
          return {
            ...imageMetadata,
            url: URL.createObjectURL(imageBlob),
          };
        });

        const resolvedImages = await Promise.all(imagePromises);
        setImages(resolvedImages);
        setLoading(false);
      } catch (error) {
        console.error("Error fetching listing:", error);
        setError(error.message);
        setLoading(false);
      }
    };

    if (id) {
      fetchListingDetails();
    }

    // Cleanup function to revoke object URLs
    return () => {
      images.forEach((image) => {
        if (image.url.startsWith("blob:")) {
          URL.revokeObjectURL(image.url);
        }
      });
    };
  }, [id, images, navigate]);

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
          title: listing.title,
          text: `Check out ${listing.title} on Dalhousie Marketplace`,
          url: window.location.href,
        });
      } else {
        await navigator.clipboard.writeText(window.location.href);
        alert("Link copied to clipboard!");
      }
    } catch (error) {
      console.error("Error sharing:", error);
    }
  };

  const handleAddToCart = async () => {
    try {
      const token = localStorage.getItem("token");
      const userId = localStorage.getItem("userId");

      if (!token || !userId) {
        navigate("/login");
        return;
      }

      const response = await fetch(
        `${BASE_URL}/api/cart/${userId}/add/${id}?quantity=1`,
        {
          method: "POST",
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        }
      );

      if (response.ok) {
        alert("Added to cart successfully!");
        navigate("/cart");
      } else {
        throw new Error("Failed to add to cart");
      }
    } catch (error) {
      console.error("Error adding to cart:", error);
      alert("Failed to add item to cart. Please try again.");
    }
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    navigate("/login");
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  if (error) {
    return <div className="error">Error: {error}</div>;
  }

  if (!listing) {
    return <div className="error">Listing not found</div>;
  }

  return (
    <div className={`app-container ${isDarkMode ? "dark" : ""}`}>
      <div className="sidebar">
        <img
          src={DalLogo}
          alt="Logo"
          className="logo"
          onClick={() => navigate("/buying")}
        />
        <div className="sidebar-icons">
          <IconButton Icon={LayoutGrid} onClick={() => navigate("/")} />
          <IconButton Icon={FileText} onClick={() => navigate("/listings")} />
          <IconButton Icon={Heart} onClick={() => navigate("/wishlist")} />
          <IconButton Icon={Star} onClick={() => navigate("/favorites")} />
          <IconButton Icon={User} onClick={() => navigate("/profile")} />
          <IconButton Icon={Settings} onClick={() => navigate("/settings")} />
          <IconButton
            className="LogOut-Icon"
            Icon={LogOut}
            onClick={handleLogout}
          />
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
            <CartCounter
              onClick={() => navigate("/cart")}
              onCartUpdate={(count) => console.log("Cart updated:", count)}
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

        <div className="content-area">
          <div className="product-card">
            <button
              className="close-button"
              onClick={() => navigate("/buying")}
            >
              <X className="w-5 h-5" />
            </button>
            <div className="relative">
              <div className="image-container">
                {images.length > 0 && (
                  <img
                    src={images[currentImageIndex].url}
                    alt={listing.title}
                    className="product-image"
                  />
                )}
                {images.length > 1 && (
                  <>
                    <button onClick={previousImage} className="nav-button left">
                      <ArrowLeft className="w-5 h-5" />
                    </button>
                    <button onClick={nextImage} className="nav-button right">
                      <ArrowRight className="w-5 h-5" />
                    </button>
                  </>
                )}
              </div>

              <div className="product-info">
                <div className="product-header">
                  <div className="product-title multi-line-description-1">
                    <h2>
                      <b>{listing.title}</b>
                    </h2>
                    <p className="price">${listing.price}</p>
                    <p className="listing-date">
                      Listed -{" "}
                      {new Date(listing.createdAt).toLocaleDateString()}
                    </p>
                  </div>
                  <div className="action-buttons">
                    <button onClick={handleShare} className="action-button">
                      <Share2 className="w-5 h-5" />
                    </button>
                    <button
                      onClick={handleWishlist}
                      className="action-button"
                      aria-label={
                        isWishlisted
                          ? "Remove from wishlist"
                          : "Add to wishlist"
                      }
                    >
                      <Heart
                        className={`icon ${isWishlisted ? "liked" : ""}`}
                      />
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
                    <span className="value">
                      {listing.condition || "Not specified"}
                    </span>
                  </p>
                  <div className="description .multi-line-description-2">
                    <h2>Description</h2>
                    <p>{listing.description}</p>
                  </div>
                </div>

                <div className="message-form">
                  <div className="seller-info">
                    <img
                      src={smillingWoman}
                      alt="Seller"
                      className="seller-image"
                    />
                    <div>
                      <h3>{listing.sellerName || "Anonymous"}</h3>
                      <div className="rating">
                        <div className="stars">
                          {[1, 2, 3].map((n) => (
                            <span key={n} className="star filled">
                              ★
                            </span>
                          ))}
                          {[4, 5].map((n) => (
                            <span key={n} className="star">
                              ★
                            </span>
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
