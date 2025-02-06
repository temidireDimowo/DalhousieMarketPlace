import React, { useState } from 'react';
import '../css/login.css';
import { Link } from 'react-router-dom';

const Login = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [showForgotPasswordPopup, setShowForgotPasswordPopup] = useState(false);
  const [resetEmail, setResetEmail] = useState('');
  const [resetMessage, setResetMessage] = useState('');
  
  const handleSubmit = (e) => {
    e.preventDefault();

    if (!email.endsWith('@dal.ca')) {
      setError('Please use a valid Dalhousie email address ending with @dal.ca.');
      return;
    }

    if (password.length < 8) {
      setError('Password must be at least 8 characters long.');
      return;
    }

    setError('');
    alert('You have successfully logged in!');
  };

  const handleForgotPassword = async () => {
    if (!resetEmail.endsWith('@dal.ca')) {
      setResetMessage('Please enter a valid Dalhousie email address.');
      return;
    }

    try {
      
      setResetMessage('A reset link has been sent to your email.');
    } catch (error) {
      setResetMessage('Error sending reset link. Please try again.');
    }
  };

  return (
    <div className="App">
      {showForgotPasswordPopup && (
        <div className="forgot-password-popup">
          <div className="popup-content">
            <h4>Reset Your Password</h4>
            <input
              type="email"
              placeholder="Enter your Dalhousie email"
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

              <label htmlFor="password">Password: </label>
              <div className="password-container">
                <input
                  type={showPassword ? "text" : "password"}
                  id="password"
                  autoComplete="off"
                  placeholder="Enter your Password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                />
                <button
                  type="button"
                  className="password-toggle-btn"
                  onClick={() => setShowPassword(!showPassword)}
                >
                  {showPassword ? 'Hide' : 'Show'}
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
