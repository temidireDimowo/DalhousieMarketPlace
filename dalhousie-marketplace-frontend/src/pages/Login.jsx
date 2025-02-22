<<<<<<< HEAD
import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import axios from "axios";
=======
import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import axios from 'axios';
import '../css/login.css';
>>>>>>> origin/Developer
import { BASE_URL } from "../constant_url";
import "../css/login.css";

const Login = () => {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [showForgotPasswordPopup, setShowForgotPasswordPopup] = useState(false);
<<<<<<< HEAD
  const [resetEmail, setResetEmail] = useState("");
  const [resetMessage, setResetMessage] = useState("");

  const navigate = useNavigate(); //  Redirect users after login

  const handleSubmit = async (e) => {
    e.preventDefault();
    console.log(BASE_URL);

    if (!email.endsWith("@dal.ca")) {
      setError("Please use a valid Dalhousie NetID ending with @dal.ca.");
=======
  const [resetEmail, setResetEmail] = useState('');
  const [resetMessage, setResetMessage] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();    
    // Form validation
    console.log(BASE_URL)
    if (!email.endsWith('@dal.ca')) {
      setError('Please use a valid Dalhousie NetID ending with @dal.ca.');
>>>>>>> origin/Developer
      return;
    }

    if (password.length < 8) {
      setError("Password must be at least 8 characters long.");
      return;
    }

    setError("");

    try {
      const response = await axios.post(
        `${BASE_URL}/api/auth/login`,
<<<<<<< HEAD
=======

>>>>>>> origin/Developer
        {
          email: email,
          passwordHash: password,
        },
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

<<<<<<< HEAD
      if (response.data.token) {
        localStorage.setItem("token", response.data.token); //  Store JWT token
        localStorage.setItem("isAuthenticated", "true"); //  Track user login

        alert("Login successful!");
        navigate("/sellItems"); //  Redirect user to the Sell Item page
      } else {
        setError("Login failed. Please try again.");
=======
      // Check for token in response
      if (response.data && response.data.token) {
        // Store auth data
        localStorage.setItem('token', response.data.token);
        localStorage.setItem('userEmail', email);
        localStorage.setItem('isLoggedIn', 'true');
        localStorage.setItem('userId', response.data.userId);
        
        // Navigate to BuyingPage
        navigate('/buying');
      } else {
        setError('Login failed: Authentication error');
>>>>>>> origin/Developer
      }
    } catch (error) {
      console.error('Login error:', error);
      if (error.response) {
        // Handle specific error responses
        switch (error.response.status) {
          case 401:
            setError('Invalid email or password');
            break;
          case 404:
            setError('User not found');
            break;
          case 500:
            setError('Server error. Please try again later');
            break;
          default:
            setError(error.response.data.message || 'Login failed. Please try again');
        }
      } else {
<<<<<<< HEAD
        setError("Network or server error. Please check your connection.");
=======
        setError('Network error. Please check your connection');
>>>>>>> origin/Developer
      }
    }
  };

  const handleForgotPassword = async () => {
    if (!resetEmail.endsWith("@dal.ca")) {
      setResetMessage("Please enter a valid Dalhousie NetID.");
      return;
    }

    try {
<<<<<<< HEAD
      setResetMessage("A reset link has been sent to your email.");
    } catch (error) {
      setResetMessage("Error sending reset link. Please try again.");
=======
      const response = await axios.post(
        `${BASE_URL}/api/auth/reset-password-request`,
        { email: resetEmail },
        {
          headers: {
            'Content-Type': 'application/json',
          },
        }
      );

      if (response.data && response.data.success) {
        setResetMessage('Password reset link has been sent to your email.');
      } else {
        setResetMessage('Error sending reset link. Please try again.');
      }
    } catch (error) {
      setResetMessage('Failed to send reset link. Please try again later.');
>>>>>>> origin/Developer
    }
  };

  return (
    <div className="App">
      {/* Forgot Password Popup */}
      {showForgotPasswordPopup && (
        <div className="forgot-password-popup">
          <div className="popup-content">
            <h4>Reset Your Password</h4>
            <input
              type="email"
              placeholder="Enter your NetID"
              value={resetEmail}
              onChange={(e) => setResetEmail(e.target.value)}
            />
            <div className="popup-buttons">
              <button onClick={handleForgotPassword} className="send-reset-btn">
                Send Reset Link
              </button>
              <button
                className="close-btn"
                onClick={() => setShowForgotPasswordPopup(false)}
              >
                Close
              </button>
            </div>
            {resetMessage && <div className="reset-message">{resetMessage}</div>}
          </div>
        </div>
      )}

      {/* Main Login Form */}
      <div className="login-container">
        <h1 className="welcome-header">Welcome to Dalhousie Marketplace</h1>
        <div className="addUser">
          <h3>Log In</h3>
          <form className="addUserForm" onSubmit={handleSubmit}>
            <div className="inputGroup">
              <label htmlFor="email">NetID: </label>
              <input
                type="email"
                id="email"
                autoComplete="off"
                placeholder="Enter your NetID"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />

              <label htmlFor="password">Password: </label>
              <div className="password-container">
                <input
                  type={showPassword ? "text" : "password"}
                  id="password"
                  autoComplete="off"
                  placeholder="Enter your Password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
                <button
                  type="button"
                  className="password-toggle-btn"
                  onClick={() => setShowPassword(!showPassword)}
                >
                  {showPassword ? "Hide" : "Show"}
                </button>
              </div>
              
              <Link
                onClick={() => setShowForgotPasswordPopup(true)}
                className="forgot-password-link"
              >
                Forgot Password?
              </Link>

              {error && <div className="error-message">{error}</div>}

              <button type="submit" className="btn btn-warning">Log In</button>
            </div>
          </form>

          <div className="signup-link">
            <p>Don't have an account yet?</p>
            <Link to="/signup" className="btn btn-primary">Create Account</Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Login;