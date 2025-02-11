import { useState, useEffect } from "react";
import "../css/announcements.css";

const Announcements = () => {
  const messages = [
    "🔥 New Categories Added! Click for details.",
    "🚀 Get Featured Listings for Free! Limited time offer.",
    "🎉 Invite Friends & Earn Rewards! Click to learn more.",
  ];

  const [currentMessageIndex, setCurrentMessageIndex] = useState(0);
  const [showFullMessage, setShowFullMessage] = useState(false);

  useEffect(() => {
    const interval = setInterval(() => {
      setCurrentMessageIndex((prevIndex) => (prevIndex + 1) % messages.length);
    }, 3000);

    return () => clearInterval(interval);
  }, []);

  return (
    <div className="announcements">
      <h3>📢 Marketplace Announcements</h3>
      <div 
        className="announcement-message" 
        onClick={() => setShowFullMessage(!showFullMessage)}
      >
        {showFullMessage ? messages[currentMessageIndex] : messages[currentMessageIndex].split("!")[0] + "!"}
      </div>
    </div>
  );
};

export default Announcements;
