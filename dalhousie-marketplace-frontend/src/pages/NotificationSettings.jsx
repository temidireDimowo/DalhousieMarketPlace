import React, { useState, useEffect } from "react";
import { BASE_URL } from "../constant_url";
import "../css/NotificationSettings.css";
import { useDarkMode } from "../pages/DarkModeContext";

const NotificationSettings = () => {
    const userId = localStorage.getItem("userId");
    const { isDarkMode } = useDarkMode();
    const [preferences, setPreferences] = useState({
        receiveMessages: true,
        receiveItems: true,
        receiveBids: true,
    });

    // Fetch User Preferences
    useEffect(() => {
        fetch(`${BASE_URL}/api/user/preferences/${userId}`)
            .then((res) => res.json())
            .then((data) => setPreferences(data));
    }, [userId]);

    // Handle Checkbox Change
    const updatePreferences = (e) => {
        const { name, checked } = e.target;
        setPreferences({ ...preferences, [name]: checked });

        fetch(`${BASE_URL}/api/user/preferences/${userId}`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ ...preferences, [name]: checked }),
        });
    };

    return (
      <div className={`notification-settings ${isDarkMode ? "dark" : ""}`}>
          <h2>Notification Settings</h2>
          <p>Manage which notifications you want to receive.</p>
          
          <div className="settings-container">
              <div className="settings-item">
                  <span>Receive Messages</span>
                  <label className="switch">
                      <input 
                          type="checkbox" 
                          name="receiveMessages" 
                          checked={preferences.receiveMessages} 
                          onChange={updatePreferences} 
                      />
                      <span className="slider round"></span>
                  </label>
              </div>

              <div className="settings-item">
                  <span>Receive New Items</span>
                  <label className="switch">
                      <input 
                          type="checkbox" 
                          name="receiveItems" 
                          checked={preferences.receiveItems} 
                          onChange={updatePreferences} 
                      />
                      <span className="slider round"></span>
                  </label>
              </div>

              <div className="settings-item">
                  <span>Receive Bids</span>
                  <label className="switch">
                      <input 
                          type="checkbox" 
                          name="receiveBids" 
                          checked={preferences.receiveBids} 
                          onChange={updatePreferences} 
                      />
                      <span className="slider round"></span>
                  </label>
              </div>
          </div>
      </div>
  );
};

export default NotificationSettings;
