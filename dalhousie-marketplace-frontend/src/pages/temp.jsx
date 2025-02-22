import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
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
import { BASE_URL } from '../constant_url';
import CartCounter from "../component/CartCounter";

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
  const { id } = useParams();
  const [message, setMessage] = useState('');
  const [currentImageIndex, setCurrentImageIndex] = useState(0);
  const [isWishlisted, setIsWishlisted] = useState(false);
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [listing, setListing] = useState(null);
  const [images, setImages] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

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

  useEffect(() => {
    const fetchListingDetails = async () => {
      try {
        const token = localStorage.getItem('token');
        if (!token) {
          navigate('/login');
          return;
        }

        // Fetch listing details
        const listingResponse = await fetch(`${BASE_URL}/api/listings/${id}`, {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });

        if (!listingResponse.ok) {
          throw new Error('Failed to fetch listing details');
        }

        const listingData = await listingResponse.json();
        setListing(listingData);

        // Check if item is in wishlist
        const wishlistResponse = await fetch(`${BASE_URL}/api/wishlist/check/${id}`, {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });

        if (wishlistResponse.ok) {
          const wishlistData = await wishlistResponse.json();
          setIsWishlisted(wishlistData.isWishlisted);
        }

        // Fetch listing images
        const imagesResponse = await fetch(`${BASE_URL}/api/listings/${id}/images`, {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });

        if (!imagesResponse.ok) {
          throw new Error('Failed to fetch listing images');
        }

        const imagesData = await imagesResponse.json();
        // For each image, fetch the actual image data
        const imagePromises = imagesData.map(async (imageMetadata) => {
          const imageResponse = await fetch(imageMetadata.url, {
            headers: {
              'Authorization': `Bearer ${token}`
            }
          });
          const imageBlob = await imageResponse.blob();
          return {
            ...imageMetadata,
            url: URL.createObjectURL(imageBlob)
          };
        });

        const resolvedImages = await Promise.all(imagePromises);
        setImages(resolvedImages);
        setLoading(false);
      } catch (error) {
        console.error('Error fetching listing:', error);
        setError(error.message);
        setLoading(false);
      }
    };

    if (id) {
      fetchListingDetails();
    }

    // Cleanup function to revoke object URLs
    return () => {
      images.forEach(image => {
        if (image.url.startsWith('blob:')) {
          URL.revokeObjectURL(image.url);
        }
      });
    };
  }, [id, navigate]);

  const nextImage = () => {
    if (images.length > 1) {
      setCurrentImageIndex((prev) => (prev + 1) % images.length);
    }
  };

  const previousImage = () => {
    if (images.length > 1) {
      setCurrentImageIndex((prev) => (prev - 1 + images.length) % images.length);
    }
  };

  const handleWishlist = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }

      const response = await fetch(`${BASE_URL}/api/wishlist/${id}`, {
        method: isWishlisted ? 'DELETE' : 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });

      if (response.ok) {
        setIsWishlisted(!isWishlisted);
        alert(isWishlisted ? 'Removed from wishlist' : 'Added to wishlist');
      }
    } catch (error) {
      console.error('Error updating wishlist:', error);
      alert('Failed to update wishlist. Please try again.');
    }
  };

  const handleShare = async () => {
    try {
      if (navigator.share) {
        await navigator.share({
          title: listing.title,
          text: `Check out ${listing.title} on Dalhousie Marketplace`,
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

  const handleAddToCart = async () => {
    try {
      const token = localStorage.getItem('token');
      const userId = localStorage.getItem('userId');

      if (!token || !userId) {
        navigate('/login');
        return;
      }

      const response = await fetch(`${BASE_URL}/api/cart/${userId}/add/${id}?quantity=1`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });

      if (response.ok) {
        window.dispatchEvent(new Event('cartUpdate'));
        localStorage.setItem('cartLastUpdated', Date.now().toString());
        alert('Added to cart successfully!');
        navigate('/cart');
      } else {
        throw new Error('Failed to add to cart');
      }
    } catch (error) {
      console.error('Error adding to cart:', error);
      alert('Failed to add item to cart. Please try again.');
    }
  };

  const handleSendMessage = async () => {
    if (!message.trim()) {
      alert('Please enter a message');
      return;
    }

    try {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }

      const response = await fetch(`${BASE_URL}/api/messages/send`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          listingId: id,
          message: message.trim()
        })
      });

      if (response.ok) {
        alert('Message sent successfully!');
        setMessage('');
      } else {
        throw new Error('Failed to send message');
      }
    } catch (error) {
      console.error('Error sending message:', error);
      alert('Failed to send message. Please try again.');
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    navigate('/login');
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="loading-spinner"></div>
        <p>Loading listing details...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="error-container">
        <h2>Error Loading Listing</h2>
        <p>{error}</p>
        <button onClick={() => navigate('/buying')} className="return-button">
          Return to Listings
        </button>
      </div>
    );
  }

  if (!listing) {
    return (
      <div className="error-container">
        <h2>Listing Not Found</h2>
        <p>The requested listing could not be found.</p>
        <button onClick={() => navigate('/buying')} className="return-button">
          Return to Listings
        </button>
      </div>
    );
  }

  return (
    <div className={`app-container ${isDarkMode ? 'dark' : ''}`}>
      <div className="sidebar">
        <img 
          src={DalLogo} 
          alt="Dalhousie Logo" 
          className="logo" 
          onClick={() => navigate('/buying')} 
        />
        <div className="sidebar-icons">
          <IconButton Icon={LayoutGrid} onClick={() => navigate('/')} />
          <IconButton Icon={FileText} onClick={() => navigate('/listings')} />
          <IconButton Icon={Heart} onClick={() => navigate('/wishlist')} />
          <IconButton Icon={Star} onClick={() => navigate('/favorites')} />
          <IconButton Icon={User} onClick={() => navigate('/profile')} />
          <IconButton Icon={Settings} onClick={() => navigate('/settings')} />
          <IconButton className="LogOut-Icon" Icon={LogOut} onClick={handleLogout} />
        </div>
      </div>

      <div className="main-content">
        <div className="top-bar">
          <div className="search-container-mpListing">
            <input type="text" placeholder="Search Here" className="search-input" />
            <Search className="search-icon" />
          </div>
          <div className="top-bar-icons">
            <CartCounter 
              onClick={() => navigate("/cart")} 
              onCartUpdate={(count) => console.log('Cart updated:', count)}
            />
            <IconButton Icon={Bell} onClick={() => navigate('/notifications')} />
            <IconButton 
              Icon={isDarkMode ? Sun : Moon} 
              onClick={() => setIsDarkMode(!isDarkMode)} 
              darkModeIcon={true}
            />
            <img 
              src="/api/placeholder/40/40" 
              alt="Profile" 
              className="profile-image"
              onClick={() => navigate('/profile')}
            />
          </div>
        </div>

        <div className="content-area">
          <div className="product-card">
            <button 
              className="close-button" 
              onClick={() => navigate('/buying')}
              aria-label="Close listing"
            >
              <X className="w-5 h-5" />
            </button>

            <div className="image-container">
              {images.length > 0 ? (
                <>
                  <img
                    src={images[currentImageIndex].url}
                    alt={`${listing.title} - Image ${currentImageIndex + 1}`}
                    className="product-image"
                  />
                  {images.length > 1 && (
                    <>
                      <button 
                        onClick={previousImage} 
                        className="nav-button left"
                        aria-label="Previous image"
                      >
                        <ArrowLeft className="w-5 h-5" />
                      </button>
                      <button 
                        onClick={nextImage} 
                        className="nav-button right"
                        aria-label="Next image"
                      >
                        <ArrowRight className="w-5 h-5" />
                      </button>
                      <div className="image-counter">
                        {currentImageIndex + 1} / {images.length}
                      </div>
                    </>
                  )}
                </>
              ) : (
                <img
                  src="/api/placeholder/400/320"
                  alt="Product placeholder"
                  className="product-image"
                />
              )}
            </div>

            <div className="product-info">
              <div className="product-header">
                <div className="product-title">
                  <h2><b>{listing.title}</b></h2>
                  <p className="price">${listing.price.toFixed(2)}</p>
                  <p className="listing-date">
                    Listed {new Date(listing.createdAt).toLocaleDateString()}
                  </p>
                </div>
                <div className="action-buttons">
                  <button 
                    onClick={handleShare} 
                    className="action-button"
                    aria-label="Share listing"
                  >
                    <Share2 className="w-5 h-5" />
                  </button>
                  <button 
                    onClick={handleWishlist} 
                    className="action-button"
                    aria-label={isWishlisted ? 'Remove from wishlist' : 'Add to wishlist'}
                  >
                    <Heart className={`w-5 h-5 ${isWishlisted ? 'liked' : ''}`} />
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
                  <span className="label">Condition: </span>
                  <span className="value">{listing.condition || 'Not specified'}</span>
                </p>
                <div className="description">
                  <h2>Description</h2>
                  <p>{listing.description}</p>
                </div>
              </div>

              <div className="message-form">
                <div className="seller-info">
                  <img 
                    src={listing.seller?.avatarUrl || `/api/placeholder/48/48`} 
                    alt={`${listing.seller?.username || 'Anonymous'}'s avatar`} 
                    className="seller-image" 
                  />
                  <div>
                    <h3>{listing.seller?.username || 'Anonymous'}</h3>
                    <div className="rating">
                      <div className="stars">
                        {Array.from({ length: 5 }).map((_, index) => (
                          <span 
                            key={index} 
                            className={`star ${index < (listing.seller?.rating || 3) ? 'filled' : ''}`}
                          >
                            ★
                          </span>
                        ))}
                      </div>
                      <span className="rating-count">
                        ({listing.seller?.reviewCount || 0} reviews)
                      </span>
                    </div>
                  </div>
                </div>

                <div className="message-section">
                  <span>Send seller a message</span>
                  <textarea
                    placeholder="Hi, is this still available?"
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                    rows="4"
                    className="message-textarea"
                  />
                  <button 
                    className="send-button"
                    onClick={handleSendMessage}
                    disabled={!message.trim()}
                  >
                    Send Message
                  </button>
                </div>

                {listing.seller?.badges && listing.seller.badges.length > 0 && (
                  <div className="seller-badges">
                    <h4>Seller Badges</h4>
                    <div className="badges-container">
                      {listing.seller.badges.map((badge, index) => (
                        <span key={index} className="seller-badge">
                          {badge}
                        </span>
                      ))}
                    </div>
                  </div>
                )}

                {listing.seller?.joinDate && (
                  <p className="seller-join-date">
                    Member since {new Date(listing.seller.joinDate).toLocaleDateString()}
                  </p>
                )}
              </div>

              {listing.tags && listing.tags.length > 0 && (
                <div className="product-tags">
                  <h3>Tags</h3>
                  <div className="tags-container">
                    {listing.tags.map((tag, index) => (
                      <span key={index} className="product-tag">
                        {tag}
                      </span>
                    ))}
                  </div>
                </div>
              )}

              {listing.similarItems && listing.similarItems.length > 0 && (
                <div className="similar-items">
                  <h3>Similar Items</h3>
                  <div className="similar-items-grid">
                    {listing.similarItems.map((item) => (
                      <div 
                        key={item.id} 
                        className="similar-item-card"
                        onClick={() => navigate(`/listing/${item.id}`)}
                      >
                        <img 
                          src={item.imageUrl || "/api/placeholder/100/100"} 
                          alt={item.title}
                          className="similar-item-image" 
                        />
                        <div className="similar-item-info">
                          <h4>{item.title}</h4>
                          <p className="similar-item-price">${item.price.toFixed(2)}</p>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default MarketplaceListing;