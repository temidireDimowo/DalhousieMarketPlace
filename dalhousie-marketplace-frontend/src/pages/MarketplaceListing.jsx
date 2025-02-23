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
  Twitter,
  Send,
  Link,
  Share,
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
      return wishlistData.wishlistItems?.some(item => item.listing.id === productId) || false;
    }
    return false;
  } catch (error) {
    console.error('Error checking wishlist status:', error);
    return false;
  }
};

const SharePopup = ({ onShare, listing }) => {
  const [isOpen, setIsOpen] = useState(false);

  const [nativeShareAvailable, setNativeShareAvailable] = useState(false);

  useEffect(() => {
    setNativeShareAvailable(!!navigator.share);
  }, []);

  const handleShare = async (platform) => {
    const shareUrl = window.location.href;
    const shareTitle = listing
      ? `Check out ${listing.title} on Dalhousie Marketplace`
      : "";
    const shareDescription = listing ? listing.description : "";

    try {
      switch (platform) {
        case "instagram":
          // Deep link to Instagram Stories
          const instagramUrl = `instagram://story-camera`;
          window.location.href = instagramUrl;
          // Fallback to Instagram website if app isn't installed
          setTimeout(() => {
            window.location.href = "https://instagram.com";
          }, 500);
          break;

        case "snapchat":
          // Deep link to Snapchat sharing
          const snapchatUrl = `snapchat://share?text=${encodeURIComponent(
            shareTitle
          )}&url=${encodeURIComponent(shareUrl)}`;
          window.location.href = snapchatUrl;
          // Fallback to Snapchat website if app isn't installed
          setTimeout(() => {
            window.location.href = "https://snapchat.com";
          }, 500);
          break;

        case "twitter":
          window.open(
            `https://twitter.com/intent/tweet?text=${encodeURIComponent(
              shareTitle
            )}&url=${encodeURIComponent(shareUrl)}`,
            "_blank",
            "width=550,height=420"
          );
          break;
        case "whatsapp":
          const whatsappMessage = `${shareTitle}\n\n${shareDescription}\n\n${shareUrl}`;
          window.open(
            `https://wa.me/?text=${encodeURIComponent(whatsappMessage)}`,
            "_blank"
          );
          break;
        case "copy":
          await navigator.clipboard.writeText(shareUrl);
          alert("Link copied to clipboard!");
          break;
        default:
          if (navigator.share) {
            await navigator.share({
              title: shareTitle,
              text: shareDescription,
              url: shareUrl,
            });
          }
      }
      setIsOpen(false);
    } catch (error) {
      console.error("Error sharing:", error);
      alert("Failed to share. Please try again.");
    }
  };

  return (
    <div className="share-container">
      <button
        onClick={() => setIsOpen(!isOpen)}
        className="share-button"
        aria-label="Share"
      >
        <Share2 className="w-5 h-5" />
      </button>

      {isOpen && (
        <div className="share-popup">
          <div className="share-popup-content">
            <button className="close-popup" onClick={() => setIsOpen(false)}>
              <X className="w-4 h-4" />
            </button>
            <h3>Share this listing</h3>
            <div className="share-options">
              {nativeShareAvailable && (
                <button
                  onClick={() => handleShare("native")}
                  className="share-option native"
                  aria-label="Share using device options"
                >
                  <Share className="w-5 h-5" />
                  <span>Share to...</span>
                </button>
              )}
              <button
                onClick={() => handleShare("twitter")}
                className="share-option twitter"
                aria-label="Share on Twitter"
              >
                <Twitter className="w-5 h-5" />
                <span>Twitter</span>
              </button>
              <button
                onClick={() => handleShare("whatsapp")}
                className="share-option whatsapp"
                aria-label="Share on WhatsApp"
              >
                <Send className="w-5 h-5" />
                <span>WhatsApp</span>
              </button>
              <button
                onClick={() => handleShare("copy")}
                className="share-option copy"
                aria-label="Copy link"
              >
                <Link className="w-5 h-5" />
                <span>Copy Link</span>
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

// Add this meta information in your HTML head
const MetaTags = ({ listing }) => {
  if (!listing) return null;

  return (
    <>
      <meta property="og:url" content={window.location.href} />
      <meta property="og:type" content="website" />
      <meta
        property="og:title"
        content={`${listing.title} - Dalhousie Marketplace`}
      />
      <meta property="og:description" content={listing.description} />
      <meta
        property="og:image"
        content={listing.images?.[0]?.url || "/api/placeholder/400/320"}
      />
    </>
  );
};

// Export the MetaTags component to be used in your main app
export { MetaTags };

// -------------------------------------------------------------//
const MarketplaceListing = ({product, onToggleWishlist}) => {
  const navigate = useNavigate();
  const { id } = useParams();
  const [message, setMessage] = useState("");
  const [currentImageIndex, setCurrentImageIndex] = useState(0);
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [listing, setListing] = useState(null);
  const [images, setImages] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [isWishlisted, setIsWishlisted] = useState(false);
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [showLoginPrompt, setShowLoginPrompt] = useState(false);

  useEffect(() => {
    const token = localStorage.getItem("token");
    setIsAuthenticated(!!token);
    const prefersDark = window.matchMedia(
      "(prefers-color-scheme: dark)"
    ).matches;
    setIsDarkMode(prefersDark);
  }, []);

  
  useEffect(() => {
    const checkInitialWishlistStatus = async () => {
      if (listing) {
        const isInWishlist = await checkWishlistStatus(listing.id);
        setIsWishlisted(isInWishlist);
      }
    };
  
    checkInitialWishlistStatus();
  }, [listing]);
  
  

  const handleShare = async (platform) => {
    const shareUrl = window.location.href;
    const shareTitle = listing
      ? `Check out ${listing.title} on Dalhousie Marketplace`
      : "";
    const shareDescription = listing ? listing.description : "";

    try {
      switch (platform) {
        case "native":
          await navigator.share({
            title: shareTitle,
            text: shareDescription,
            url: shareUrl,
          });
          break;

        case "facebook":
          const fbShareUrl = `https://www.facebook.com/sharer/sharer.php?u=${encodeURIComponent(
            shareUrl
          )}&quote=${encodeURIComponent(shareTitle)}`;
          window.open(
            fbShareUrl,
            "facebook-share-dialog",
            "width=626,height=436"
          );
          break;
        case "twitter":
          window.open(
            `https://twitter.com/intent/tweet?text=${encodeURIComponent(
              shareTitle
            )}&url=${encodeURIComponent(shareUrl)}`,
            "_blank",
            "width=550,height=420"
          );
          break;
        case "whatsapp":
          const whatsappMessage = `${shareTitle}\n\n${shareDescription}\n\n${shareUrl}`;
          window.open(
            `https://wa.me/?text=${encodeURIComponent(whatsappMessage)}`,
            "_blank"
          );
          break;
        case "copy":
          await navigator.clipboard.writeText(shareUrl);
          alert("Link copied to clipboard!");
          break;
        default:
          if (navigator.share) {
            await navigator.share({
              title: shareTitle,
              text: shareDescription,
              url: shareUrl,
            });
          } else {
            await navigator.clipboard.writeText(shareUrl);
            alert("Link copied to clipboard!");
          }
      }
    } catch (error) {
      console.error("Error sharing:", error);
    }
  };

  const handleLoginPrompt = () => {
    if (!isAuthenticated) {
      setShowLoginPrompt(true);
      setTimeout(() => {
        navigate("/login");
      }, 1500);
    }
  };

  const handleWishlist = async () => {
    if (!isAuthenticated) {
      handleLoginPrompt();
      return;
    }
  
    try {
      const token = localStorage.getItem('token');
      const userId = localStorage.getItem('userId');
  
      if (!token || !userId) {
        navigate('/login');
        return;
      }
  
      const endpoint = isWishlisted 
        ? `${BASE_URL}/api/wishlist/${userId}/items/${listing.id}`  // Endpoint for removing item
        : `${BASE_URL}/api/wishlist/${userId}/add/${listing.id}`;   // Endpoint for adding item
      
      const response = await fetch(endpoint, {
        method: isWishlisted ? 'DELETE' : 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });
  
      if (response.ok) {
        setIsWishlisted(!isWishlisted);
        if (onToggleWishlist) {
          onToggleWishlist(listing.id);
        }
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

  const handleSendMessage = async () => {
    if (!isAuthenticated) {
      handleLoginPrompt();
      return;
    }

    if (!message.trim()) {
      alert("Please enter a message");
      return;
    }

    try {
      const token = localStorage.getItem("token");
      const response = await fetch(`${BASE_URL}/api/messages/send`, {
        method: "POST",
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          listingId: id,
          message: message.trim(),
        }),
      });

      if (response.ok) {
        alert("Message sent successfully!");
        setMessage("");
      }
    } catch (error) {
      console.error("Error sending message:", error);
      alert("Failed to send message. Please try again.");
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

    return () => {
      images.forEach((image) => {
        if (image.url.startsWith("blob:")) {
          URL.revokeObjectURL(image.url);
        }
      });
    };
  }, [id, navigate, images]);

  const handleAddToCart = async () => {
    if (!isAuthenticated) {
      handleLoginPrompt();
      return;
    }

    try {
      const token = localStorage.getItem("token");
      const userId = localStorage.getItem("userId");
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
      }
    } catch (error) {
      console.error("Error adding to cart:", error);
      alert("Failed to add item to cart. Please try again.");
    }
  };

  const nextImage = () => {
    setCurrentImageIndex((prev) => (prev + 1) % images.length);
  };

  const previousImage = () => {
    setCurrentImageIndex((prev) => (prev - 1 + images.length) % images.length);
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    setIsAuthenticated(false);
    navigate("/login");
  };

  if (loading) return <div className="loading">Loading...</div>;
  if (error) return <div className="error">Error: {error}</div>;
  if (!listing) return <div className="error">Listing not found</div>;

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
              onClick={() => navigate("/notifications")}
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
                  <div className="product-title">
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
                    <SharePopup onShare={handleShare} listing={listing} />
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
                  <div className="description">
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
                    {isAuthenticated ? (
                      <>
                        <textarea
                          placeholder="Hi, is this available?"
                          value={message}
                          onChange={(e) => setMessage(e.target.value)}
                        />
                        <button
                          className="send-button"
                          onClick={handleSendMessage}
                          disabled={!message.trim()}
                        >
                          Send
                        </button>
                      </>
                    ) : (
                      <div className="login-prompt">
                        Please log in to send messages to the seller
                      </div>
                    )}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {showLoginPrompt && (
        <div className="login-prompt-overlay">
          <div className="login-prompt-modal">
            Please log in to interact with this listing
          </div>
        </div>
      )}
    </div>
  );
};

export default MarketplaceListing;
