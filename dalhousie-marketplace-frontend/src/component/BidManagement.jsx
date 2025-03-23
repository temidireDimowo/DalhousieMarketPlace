import React, { useState, useEffect, useCallback } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { 
  ArrowLeft, 
  AlertCircle, 
  CheckCircle, 
  XCircle, 
  Clock, 
  DollarSign,
  Tag,
  CornerDownRight,
  RefreshCw
} from "lucide-react";
import { BASE_URL } from "../constant_url";
import "../css/BidManagement.css";
import { useDarkMode } from "../pages/DarkModeContext";

const BidStatusBadge = ({ status }) => {
  const getBadgeStyle = () => {
    switch (status) {
      case "PENDING":
        return "dalmp-bid-status-pending";
      case "ACCEPTED":
        return "dalmp-bid-status-accepted";
      case "REJECTED":
        return "dalmp-bid-status-rejected";
      case "COUNTERED":
        return "dalmp-bid-status-countered";
      case "WITHDRAWN":
        return "dalmp-bid-status-withdrawn";
      case "EXPIRED":
        return "dalmp-bid-status-expired";
      case "WINNER":
        return "dalmp-bid-status-winner";
      default:
        return "dalmp-bid-status-pending";
    }
  };

  const getStatusIcon = () => {
    switch (status) {
      case "PENDING":
        return <Clock size={16} />;
      case "ACCEPTED":
        return <CheckCircle size={16} />;
      case "REJECTED":
        return <XCircle size={16} />;
      case "COUNTERED":
        return <CornerDownRight size={16} />;
      case "WITHDRAWN":
        return <XCircle size={16} />;
      case "EXPIRED":
        return <AlertCircle size={16} />;
      case "WINNER":
        return <CheckCircle size={16} />;
      default:
        return <Clock size={16} />;
    }
  };

  return (
    <div className={`dalmp-bid-status-badge ${getBadgeStyle()}`}>
      {getStatusIcon()}
      <span>{status}</span>
    </div>
  );
};

const BidItem = ({ bid, isSellerView, onAction, onRefresh, listingOwnerId }) => {
  const [isLoading, setIsLoading] = useState(false);
  const [counterOfferAmount, setCounterOfferAmount] = useState("");
  const [showCounterOffer, setShowCounterOffer] = useState(false);
  const { isDarkMode } = useDarkMode();
  const loggedInUserId = localStorage.getItem("userId");
  const isBidOwner = bid.userId === Number(loggedInUserId);
  const isListingOwner = listingOwnerId === Number(loggedInUserId);

  const formatDate = (dateString) => {
    const options = { 
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    };
    return new Date(dateString).toLocaleDateString(undefined, options);
  };

  const handleAcceptBid = async () => {
    setIsLoading(true);
    try {
      await onAction(bid.id, "ACCEPTED");
      setTimeout(() => {
        onRefresh();
      }, 500);
    } catch (error) {
      console.error("Error accepting bid:", error);
      alert("Failed to accept bid");
    } finally {
      setIsLoading(false);
    }
  };

  const handleRejectBid = async () => {
    setIsLoading(true);
    try {
      await onAction(bid.id, "REJECTED");
      setTimeout(() => {
        onRefresh();
      }, 500);
    } catch (error) {
      console.error("Error rejecting bid:", error);
      alert("Failed to reject bid");
    } finally {
      setIsLoading(false);
    }
  };

  const handleCounterOffer = async () => {
    if (!counterOfferAmount || parseFloat(counterOfferAmount) <= 0) {
      alert("Please enter a valid counter offer amount");
      return;
    }

    setIsLoading(true);
    try {
      const token = localStorage.getItem("token");
      
      const response = await fetch(`${BASE_URL}/api/bids/${bid.id}/counter`, {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${token}`,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({ amount: parseFloat(counterOfferAmount) })
      });

      if (!response.ok) {
        throw new Error("Failed to submit counter offer");
      }

      setShowCounterOffer(false);
      setCounterOfferAmount("");
      setTimeout(() => {
        onRefresh();
      }, 500);
    } catch (error) {
      console.error("Error submitting counter offer:", error);
      alert("Failed to submit counter offer");
    } finally {
      setIsLoading(false);
    }
  };

  const handleWithdrawBid = async () => {
    if (!window.confirm("Are you sure you want to withdraw your bid?")) {
      return;
    }

    setIsLoading(true);
    try {
      await onAction(bid.id, "WITHDRAWN");
      setTimeout(() => {
        onRefresh();
      }, 500);
    } catch (error) {
      console.error("Error withdrawing bid:", error);
      alert("Failed to withdraw bid");
    } finally {
      setIsLoading(false);
    }
  };

  const handlePayment = async () => {
    setIsLoading(true);
    try {
      const token = localStorage.getItem("token");
      const response = await fetch(`${BASE_URL}/api/bids/${bid.id}/pay`, {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${token}`,
          "Content-Type": "application/json"
        }
      });

      if (!response.ok) {
        throw new Error("Failed to initiate payment");
      }

      const paymentData = await response.json();
      
      if (paymentData.checkoutUrl) {
        window.location.href = paymentData.checkoutUrl;
      } else {
        throw new Error("No checkout URL received");
      }
    } catch (error) {
      console.error("Error initiating payment:", error);
      alert("Failed to initiate payment");
    } finally {
      setIsLoading(false);
    }
  };
  
  return (
    <div className={`dalmp-bid-item ${isDarkMode ? "dalmp-dark" : ""}`}>
      <div className="dalmp-bid-header">
        <div className="dalmp-bid-info">
          <div className="dalmp-bid-user">
            <span className="dalmp-bid-username">{bid.username || "Anonymous"}</span>
            {isBidOwner && <span className="dalmp-bid-you-tag">(You)</span>}
          </div>
          <div className="dalmp-bid-amount">
            <DollarSign size={16} />
            <span>${bid.amount.toFixed(2)}</span>
          </div>
        </div>
        <BidStatusBadge status={bid.status || "PENDING"} />
      </div>
      
      <div className="dalmp-bid-details">
        <div className="dalmp-bid-timestamp">
          <Clock size={14} />
          <span>{formatDate(bid.createdAt)}</span>
        </div>
        
        {bid.message && (
          <div className="dalmp-bid-message">
            <p>"{bid.message}"</p>
          </div>
        )}
      </div>
      
      <div className="dalmp-bid-actions">
        {isSellerView && bid.status === "PENDING" && (
          <>
            <button 
              className="dalmp-bid-action-btn dalmp-accept" 
              onClick={handleAcceptBid}
              disabled={isLoading}
            >
              <CheckCircle size={16} />
              Accept
            </button>
            
            <button 
              className="dalmp-bid-action-btn dalmp-reject" 
              onClick={handleRejectBid}
              disabled={isLoading}
            >
              <XCircle size={16} />
              Reject
            </button>
            
            <button 
              className="dalmp-bid-action-btn dalmp-counter" 
              onClick={() => setShowCounterOffer(!showCounterOffer)}
              disabled={isLoading}
            >
              <CornerDownRight size={16} />
              Counter
            </button>
          </>
        )}
        
        {!isSellerView && isBidOwner && bid.status === "PENDING" && (
          <button 
            className="dalmp-bid-action-btn dalmp-withdraw" 
            onClick={handleWithdrawBid}
            disabled={isLoading}
          >
            <XCircle size={16} />
            Withdraw
          </button>
        )}
        
        {!isSellerView && isBidOwner && bid.status === "ACCEPTED" && (
          <button 
            className="dalmp-bid-action-btn dalmp-pay" 
            onClick={handlePayment}
            disabled={isLoading}
          >
            <DollarSign size={16} />
            Pay Now
          </button>
        )}
        
        {showCounterOffer && (
          <div className="dalmp-counter-offer-form">
            <input
              type="number"
              placeholder="Enter counter offer amount"
              value={counterOfferAmount}
              onChange={(e) => setCounterOfferAmount(e.target.value)}
              min="0.01"
              step="0.01"
            />
            <button 
              className="dalmp-counter-offer-btn" 
              onClick={handleCounterOffer}
              disabled={isLoading}
            >
              Submit
            </button>
            <button 
              className="dalmp-counter-offer-cancel" 
              onClick={() => setShowCounterOffer(false)}
              disabled={isLoading}
            >
              Cancel
            </button>
          </div>
        )}
      </div>
    </div>
  );
};

const BidManagement = () => {
  const { id: listingId } = useParams();
  const navigate = useNavigate();
  const { isDarkMode } = useDarkMode();
  const [bids, setBids] = useState([]);
  const [listing, setListing] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const loggedInUserId = localStorage.getItem("userId");
  const [filter, setFilter] = useState("ALL");
  
  const fetchBids = useCallback(async () => {
    try {
      const token = localStorage.getItem("token");
      if (!token) {
        navigate("/login");
        return;
      }

      // Fetch listing details first
      const listingResponse = await fetch(`${BASE_URL}/api/listings/${listingId}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (!listingResponse.ok) {
        throw new Error("Failed to fetch listing details");
      }

      const listingData = await listingResponse.json();
      setListing(listingData);

      // Fetch bids for this listing
      const bidsResponse = await fetch(`${BASE_URL}/api/bids/listing/${listingId}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (!bidsResponse.ok) {
        throw new Error("Failed to fetch bids");
      }

      const bidsData = await bidsResponse.json();
      setBids(bidsData);
      setLoading(false);
    } catch (error) {
      console.error("Error fetching bids:", error);
      setError(error.message || "Failed to load bids");
      setLoading(false);
    }
  }, [listingId, navigate]);

  useEffect(() => {
    fetchBids();
  }, [fetchBids]);

  const handleBidAction = async (bidId, status) => {
    try {
      const token = localStorage.getItem("token");
      if (!token) {
        navigate("/login");
        return;
      }

      const response = await fetch(`${BASE_URL}/api/bids/${bidId}/status`, {
        method: "PUT",
        headers: {
          "Authorization": `Bearer ${token}`,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({ status })
      });

      if (!response.ok) {
        throw new Error(`Failed to update bid status to ${status}`);
      }

      // Update the local state
      setBids(prevBids =>
        prevBids.map(bid =>
          bid.id === bidId ? { ...bid, status } : bid
        )
      );

      return true;
    } catch (error) {
      console.error(`Error updating bid status to ${status}:`, error);
      throw error;
    }
  };

  const finalizeBidding = async () => {
    if (!window.confirm("Are you sure you want to finalize bidding? This will end the auction and select a winner.")) {
      return;
    }

    setLoading(true);
    try {
      const token = localStorage.getItem("token");
      const response = await fetch(`${BASE_URL}/api/bids/listing/${listingId}/finalize`, {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${token}`,
          "Content-Type": "application/json"
        }
      });

      if (!response.ok) {
        throw new Error("Failed to finalize bidding");
      }

      // Refresh bids to show the winner
      await fetchBids();
      alert("Bidding has been finalized successfully!");
    } catch (error) {
      console.error("Error finalizing bidding:", error);
      alert("Failed to finalize bidding");
    } finally {
      setLoading(false);
    }
  };

  const filteredBids = filter === "ALL" 
    ? bids 
    : bids.filter(bid => bid.status === filter);

  const isSellerView = listing && Number(loggedInUserId) === listing.seller?.userId;

  if (loading) {
    return (
      <div className="dalmp-bid-management-loading">
        <div className="dalmp-loading-spinner"></div>
        <p>Loading bids...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="dalmp-bid-management-error">
        <AlertCircle size={24} />
        <p>Error: {error}</p>
        <button onClick={() => window.location.reload()} className="dalmp-refresh-button">
          <RefreshCw size={16} />
          Try Again
        </button>
      </div>
    );
  }

  if (!listing) {
    return (
      <div className="dalmp-bid-management-error">
        <AlertCircle size={24} />
        <p>Listing not found</p>
        <button onClick={() => navigate("/buying")} className="dalmp-back-button">
          <ArrowLeft size={16} />
          Back to Browse
        </button>
      </div>
    );
  }

  return (
    <div className={`dalmp-bid-management ${isDarkMode ? "dalmp-dark" : ""}`}>
      <div className="dalmp-bid-management-header">
        <button className="dalmp-back-button" onClick={() => navigate(`/listing/${listingId}`)}>
          <ArrowLeft size={16} />
          Back to Listing
        </button>
        
        <h1 className="dalmp-bid-management-title">
          {isSellerView ? "Manage Bids" : "View Bids"}
        </h1>
        
        <div className="dalmp-listing-info">
          <h2>{listing.title}</h2>
          <div className="dalmp-listing-details">
            <div className="dalmp-listing-price">
              <DollarSign size={16} />
              <span>Starting at ${listing.startingBid?.toFixed(2)}</span>
            </div>
            <div className="dalmp-listing-categories">
              <Tag size={16} />
              <span>{listing.category?.name || "Uncategorized"}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div className="dalmp-bid-management-content">
        <div className="dalmp-bid-filters">
          <button 
            className={`dalmp-filter-button ${filter === "ALL" ? "dalmp-active" : ""}`}
            onClick={() => setFilter("ALL")}
          >
            All Bids
          </button>
          <button 
            className={`dalmp-filter-button ${filter === "PENDING" ? "dalmp-active" : ""}`}
            onClick={() => setFilter("PENDING")}
          >
            Pending
          </button>
          <button 
            className={`dalmp-filter-button ${filter === "ACCEPTED" ? "dalmp-active" : ""}`}
            onClick={() => setFilter("ACCEPTED")}
          >
            Accepted
          </button>
          <button 
            className={`dalmp-filter-button ${filter === "REJECTED" ? "dalmp-active" : ""}`}
            onClick={() => setFilter("REJECTED")}
          >
            Rejected
          </button>
          <button 
            className={`dalmp-filter-button ${filter === "COUNTERED" ? "dalmp-active" : ""}`}
            onClick={() => setFilter("COUNTERED")}
          >
            Countered
          </button>
        </div>
        
        {isSellerView && (
          <div className="dalmp-seller-actions">
            <button 
              className="dalmp-finalize-button" 
              onClick={finalizeBidding}
              disabled={loading || bids.length === 0}
            >
              <CheckCircle size={16} />
              Finalize Bidding
            </button>
            <button 
              className="dalmp-refresh-button"
              onClick={fetchBids}
              disabled={loading}
            >
              <RefreshCw size={16} />
              Refresh
            </button>
          </div>
        )}
        
        <div className="dalmp-bids-container">
          {filteredBids.length > 0 ? (
            filteredBids.map(bid => (
              <BidItem 
                key={bid.id} 
                bid={bid} 
                isSellerView={isSellerView}
                onAction={handleBidAction}
                onRefresh={fetchBids}
                listingOwnerId={listing.seller?.userId}
              />
            ))
          ) : (
            <div className="dalmp-no-bids">
              <p>No bids found for this listing.</p>
              {isSellerView ? (
                <p>Wait for buyers to place bids on your listing.</p>
              ) : (
                <p>Be the first to place a bid!</p>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default BidManagement;