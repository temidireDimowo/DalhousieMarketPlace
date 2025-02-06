import React from "react";
import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import Home from "./pages/Home";
import Signup from "./pages/Signup";
import Login from "./pages/Login";
import Items from "./pages/Items";
import ResetPassword from './pages/ResetPassword';
import Dashboard from "./component/Dashboard";
import SellingPage from "./component/SellingPage";
import BuyingPage from "./component/BuyingPage";
import ProfilePage from "./component/ProfilePage";
import Messages from "./component/Messages";
import Sidebar from "./component/Sidebar";


function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/login" element={<Login />} />
        <Route path="/sellItems" element={<Items />} />
        <Route path="/reset-password" element={<ResetPassword />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/selling" element={<SellingPage />} />
        <Route path="/buying" element={<BuyingPage />} />
        <Route path="/profile" element={<ProfilePage />} />
        <Route path="/messages" element={<Messages />} />
        <Route path="/sidebar" element={<Sidebar />} />
      </Routes>
    </Router>
  );
}

export default App;
