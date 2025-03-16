import React from "react";
import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import Home from "./pages/Home";
import Signup from "./pages/Signup";
import Login from "./pages/Login";
// import Items from "./pages/Items";
import ResetPassword from './pages/ResetPassword';
import Dashboard from "./pages/Dashboard";
import SellingPage from "./pages/SellingPage";
import BuyingPage from "./pages/BuyingPage";
import ProfilePage from "./pages/ProfilePage";
import Messages from "./pages/Messages";
import Wishlist from "./pages/Wishlist";
import Notifications from "./pages/Notifications";
import MarketplaceListing from "./pages/MarketplaceListing";
import Cart from "./pages/Cart";
import Orders from "./pages/Orders"; // Add this import

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/login" element={<Login />} />
        {/* <Route path="/selling" element={<Items />} /> */}
        <Route path="/reset-password" element={<ResetPassword />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/selling" element={<SellingPage />} />
        <Route path="/buying" element={<BuyingPage />} />
        <Route path="/profilepage" element={<ProfilePage />} />
        <Route path="/messages" element={<Messages />} />
        <Route path="/wishlist" element={<Wishlist />} />
        <Route path="/notifications" element={<Notifications />} /> 
        <Route path="/listing/:id" element={<MarketplaceListing />} />
        <Route path="/cart" element={<Cart />} />
        <Route path="/orders" element={<Orders />} /> {/* Add this new route */}
      </Routes>
    </Router>
  );
}

export default App;