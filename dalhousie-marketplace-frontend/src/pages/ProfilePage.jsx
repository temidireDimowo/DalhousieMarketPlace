import React, { useState, useEffect } from "react";
import "../css/Profile.css";

const UserProfile = () => {
    const [user, setUser] = useState({
        fullName: "John Doe",
        netId: "jdoe@example.com",
        bannerId: "B123456",
    });

    const [showDeletePopup, setShowDeletePopup] = useState(false);
    const [showPasswordPopup, setShowPasswordPopup] = useState(false);
    const [passwords, setPasswords] = useState({
        oldPassword: "",
        newPassword: "",
        confirmPassword: "",
    });

    useEffect(() => {
        setTimeout(() => {
            setUser({
                fullName: "Jane Smith",
                netId: "janesmith@example.com",
                bannerId: "B987654",
            });
        }, 1000);
    }, []);

    const handleChangePassword = async () => {
        if (passwords.newPassword !== passwords.confirmPassword) {
            alert("New passwords do not match.");
            return;
        }

        setTimeout(() => {
            alert("Password changed successfully!");
            setShowPasswordPopup(false);
            setPasswords({ oldPassword: "", newPassword: "", confirmPassword: "" });
        }, 1000);
    };

    const handleDelete = async () => {
        setTimeout(() => {
            alert("Account deleted successfully.");
            setShowDeletePopup(false);
        }, 1000);
    };

    return (
        <div className="user-profile-container">
            <h2>User Profile</h2>
            <form className="user-profile-form">
                <input type="text" name="fullName" value={user.fullName} placeholder="Full Name" readOnly />
                <input type="email" name="netId" value={user.netId} placeholder="NetID" readOnly />
                <input type="text" name="bannerId" value={user.bannerId} placeholder="Banner ID" readOnly />
            </form>

            <div className="user-buttons">
                <button onClick={() => setShowPasswordPopup(true)} className="user-change-password-btn">Change Password</button>
                <button onClick={() => setShowDeletePopup(true)} className="user-delete-btn">Delete Account</button>
            </div>

            {showPasswordPopup && (
                <div className="user-popup">
                    <div className="user-popup-content">
                        <h3>Change Password</h3>
                        <form className="user-password-form">
                            <input type="password" name="oldPassword" value={passwords.oldPassword} onChange={(e) => setPasswords({ ...passwords, oldPassword: e.target.value })} placeholder="Old Password" required />
                            <input type="password" name="newPassword" value={passwords.newPassword} onChange={(e) => setPasswords({ ...passwords, newPassword: e.target.value })} placeholder="New Password" required />
                            <input type="password" name="confirmPassword" value={passwords.confirmPassword} onChange={(e) => setPasswords({ ...passwords, confirmPassword: e.target.value })} placeholder="Confirm New Password" required />
                        </form>
                        <div className="user-popup-buttons">
                            <button onClick={handleChangePassword} className="user-password-confirm">Change Password</button>
                            <button onClick={() => setShowPasswordPopup(false)} className="user-password-cancel">Cancel</button>
                        </div>
                    </div>
                </div>
            )}

            {showDeletePopup && (
                <div className="user-popup">
                    <div className="user-popup-content">
                        <h3>Are you sure you want to delete your account?</h3>
                        <p>This action cannot be undone.</p>
                        <div className="user-popup-buttons">
                            <button onClick={handleDelete} className="user-delete-confirm">Yes, Delete</button>
                            <button onClick={() => setShowDeletePopup(false)} className="user-delete-cancel">Cancel</button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default UserProfile;
