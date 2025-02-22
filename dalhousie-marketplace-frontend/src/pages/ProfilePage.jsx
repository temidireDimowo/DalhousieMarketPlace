import React, { useState, useEffect } from "react";
import "../css/Profile.css";

const UserProfile = () => {
    const [user, setUser] = useState({
        name: "",
        email: "",
        phone: "",
        address: "",
    });

    const [showDeletePopup, setShowDeletePopup] = useState(false);

    useEffect(() => {
        const storedUser = JSON.parse(localStorage.getItem("user"));
        if (storedUser) {
            fetch(`http://localhost:8080/api/user/${storedUser.email}`)
                .then((res) => res.json())
                .then((data) => setUser(data));
        }
    }, []);

    const handleChange = (e) => {
        setUser({ ...user, [e.target.name]: e.target.value });
    };

    const handleUpdate = async () => {
        const response = await fetch("http://localhost:8080/api/user/update", {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(user),
        });

        if (response.ok) {
            alert("Profile updated successfully!");
        } else {
            alert("Failed to update profile");
        }
    };

    const handleDelete = async () => {
        const response = await fetch("http://localhost:8080/api/user/delete", {
            method: "DELETE",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email: user.email }),
        });

        if (response.ok) {
            alert("Account deleted successfully.");
            localStorage.removeItem("user");
            window.location.href = "/";
        } else {
            alert("Failed to delete account.");
        }
    };

    return (
        <div className="user-profile-container">
            <h2>User Profile</h2>
            <form className="user-profile-form">
                <input type="text" name="name" value={user.name} onChange={handleChange} placeholder="Full Name" required />
                <input type="email" name="email" value={user.email} onChange={handleChange} placeholder="NetID" required />
                <input type="text" name="phone" value={user.phone} onChange={handleChange} placeholder="Phone Number" required />
                <input type="text" name="address" value={user.address} onChange={handleChange} placeholder="Address" required />
                <button type="button" className="user-update-btn" onClick={handleUpdate}>Update Profile</button>
            </form>
            <button onClick={() => setShowDeletePopup(true)} className="user-delete-btn">
                Delete Account
            </button>
            {showDeletePopup && (
                <div className="user-popup">
                    <div className="user-popup-content">
                        <h3>Are you sure you want to delete your account?</h3>
                        <p>This action cannot be undone.</p>
                        <button onClick={handleDelete} className="user-delete-confirm">Yes, Delete</button>
                        <button onClick={() => setShowDeletePopup(false)} className="user-delete-cancel">Cancel</button>
                    </div>
                </div>
            )}
        </div>
    );
};

export default UserProfile;
