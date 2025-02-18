import React, { useState } from "react";
import "../css/Wishlist.css";
import { FaTrash } from "react-icons/fa"; 
import logo from "../assets/DalMarketPlace logo.png"; 
import { Link } from "react-router-dom";

const Wishlist = () => {
  // Sample items for wishlist
  const sampleItems = [
    { id: 1, name: "iPhone 13 Pro", price: "$800", image: "https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/refurb-iphone-13-pro-max-gold-2023?wid=1144&hei=1144&fmt=jpeg&qlt=90&.v=1679072988850" },
    { id: 2, name: "MacBook Air M1", price: "$950", image: "https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/mba13-midnight-config-202402?wid=820&hei=498&fmt=jpeg&qlt=90&.v=1708371033110" },
    { id: 3, name: "Gaming PC", price: "$1200", image: "https://m.media-amazon.com/images/I/71XnPsbbLPL.__AC_SY300_SX300_QL70_ML2_.jpg" },
    { id: 3, name: "Gaming PC", price: "$1200", image: "https://m.media-amazon.com/images/I/71XnPsbbLPL.__AC_SY300_SX300_QL70_ML2_.jpg" },
    { id: 2, name: "MacBook Air M1", price: "$950", image: "https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/mba13-midnight-config-202402?wid=820&hei=498&fmt=jpeg&qlt=90&.v=1708371033110" },
    
  ];

  const [wishlist, setWishlist] = useState(sampleItems);

  // Remove an item from the wishlist
  const removeFromWishlist = (id) => {
    setWishlist(wishlist.filter((item) => item.id !== id));
  };

  return (
    <div className="wishlist-container">
      <h2>❤️ My Wishlist</h2>
      {wishlist.length === 0 ? (
        <p className="empty-message">No items in wishlist</p>
      ) : (
        <div className="wishlist-grid">
          {wishlist.map((item) => (
            <div key={item.id} className="wishlist-card">
              <div className="wishlist-image-container">
                <img src={item.image} alt={item.name} />
              </div>
              <div className="wishlist-info">
                <h4>{item.name}</h4>
                <p className="price">{item.price}</p>
                <button className="remove-btn" onClick={() => removeFromWishlist(item.id)}>
                  <FaTrash /> Remove
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default Wishlist;
