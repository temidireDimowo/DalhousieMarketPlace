import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import axios from 'axios';
import '../css/login.css';
import { FaEye, FaEyeSlash } from "react-icons/fa";  

const Login = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [emailError, setEmailError] = useState('');
  const [passwordError, setPasswordError] = useState('');
  const [showForgotPasswordPopup, setShowForgotPasswordPopup] = useState(false);
  const [resetEmail, setResetEmail] = useState('');
  const [resetMessage, setResetMessage] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();    
    // Form validation
    console.log(BASE_URL)
    e.preventDefault();

    setEmailError('');
    setPasswordError('');

    if (!email.endsWith('@dal.ca')) {
      setEmailError('NetId is required');
      return;
    }

    if (password.length < 8) {
      setPasswordError('Invalid Credentials');
      return;
    }

    try {
      const response = await axios.post(
        `${BASE_URL}/api/auth/login`,

        {
          email: email,
          passwordHash: password,
        },
        {
          headers: {
            'Content-Type': 'application/json',
          },
        }
      );

      if (response.data.message) {
        alert(response.data.message);
      }
      if (response.data.token) {
        localStorage.setItem('token', response.data.token); 
        window.location.href = '/dashboard'; 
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
            setPasswordError(error.response.data.message || 'Login failed. Please try again');
        }
      } else {
        setPasswordError('Network error. Please check your connection');
      }
    }
  };

  const handleForgotPassword = async () => {
    if (!resetEmail.endsWith('@dal.ca')) {
      setResetMessage('Please enter a valid Dalhousie NetID.');
      return;
    }

    try {
      const response = await axios.post(
        `http://localhost:8080/api/auth/forgot-password?email=${resetEmail}`
      );

      if (response.status === 200) {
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
      } else {
        setResetMessage('Error sending reset link. Please try again.');
      }
    } catch (error) {
      setResetMessage('Failed to send reset link. Please try again later.');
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
              />
              {emailError && <div className="error-message">{emailError}</div>}

              <label htmlFor="password">Password: </label>
              <div className={`login-password-container ${showPassword ? 'expanded' : ''}`}>
                <input
                  type={showPassword ? 'text' : 'password'}
                  id="password"
                  autoComplete="off"
                  placeholder="Enter your Password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                />
                
                <FaEye
                    className={`login-password-icon ${showPassword ? "hide" : ""}`}
                    onClick={() => setShowPassword(!showPassword)}
                    aria-label={showPassword ? "Hide password" : "Show password"}
                  />
                  <FaEyeSlash
                    className={`login-password-icon ${!showPassword ? "hide" : ""}`}
                    onClick={() => setShowPassword(!showPassword)}
                    aria-label={showPassword ? "Hide password" : "Show password"}
                  />
              </div>
              {passwordError && <div className="error-message">{passwordError}</div>} 

              
              <Link
                onClick={() => setShowForgotPasswordPopup(true)}
                className="forgot-password-link"
              >
                Forgot Password?
              </Link>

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