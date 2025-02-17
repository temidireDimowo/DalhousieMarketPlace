import React, { useState, useEffect } from "react";

const Profile = () => {
    const [user, setUser] = useState({
        name: "",
        email: "",
        phone: "",
        address: "",
    });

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

    return (
        <div>
            <h2>User Profile</h2>
            <form>
                <input type="text" name="name" value={user.name} onChange={handleChange} placeholder="Full Name" required />
                <input type="email" name="email" value={user.email} readOnly />
                <input type="text" name="phone" value={user.phone} onChange={handleChange} placeholder="Phone Number" required />
                <input type="text" name="address" value={user.address} onChange={handleChange} placeholder="Address" required />
                <button type="button" onClick={handleUpdate}>Update Profile</button>
            </form>
        </div>
    );
};

export default Profile;
