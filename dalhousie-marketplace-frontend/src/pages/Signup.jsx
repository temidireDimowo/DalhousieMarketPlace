import React, { useState } from 'react';
import '../css/signup.css'; 
import '../css/otp.css'; 
import { Link, useNavigate } from 'react-router-dom';

const Signup = () => {
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [bannerID, setBannerID] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [showOTPModal, setShowOTPModal] = useState(false);
  const [otp, setOtp] = useState('');
  const navigate = useNavigate();

  const handleSubmit = (e) => {
    e.preventDefault();

    if (!fullName.trim()) {
      setError('Full Name is required.');
      return;
    }

    const bannerIDRegex = /^[A-Za-z]\d{8}$/;
    if (!bannerIDRegex.test(bannerID)) {
      setError('Banner ID must start with a letter followed by 8 digits (e.g., B12345678).');
      return;
    }

    if (!email.endsWith('@dal.ca')) {
      setError('Please enter a valid NetID address (@dal.ca)');
      return;
    }

    const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[@])[A-Za-z\d@]{8,}$/;
    if (!passwordRegex.test(password)) {
      setError('Password must be at least 8 characters long, include at least one letter, one number, and one special character (@).');
      return;
    }

    setError('');
    setShowOTPModal(true); 
  };

  const handleVerifyOTP = (e) => {
    e.preventDefault();

    if (otp === '123456') {
      alert('Signup successful!');
      setShowOTPModal(false);
      navigate('/login');
    } else {
      alert('Invalid OTP. Please try again.');
    }
  };

  return (
    <div className='App'>
      <div className="signup-container">
        <h1 className="welcome-header">Welcome to Dalhousie Marketplace</h1>
        <div className="addUser">
          <h3>Sign Up</h3>
          <form className="addUserForm" onSubmit={handleSubmit}>
            <div className="inputGroup">
              <label htmlFor="fullName">Full Name: </label>
              <input
                type="text"
                id="fullName"
                autoComplete='off'
                placeholder='Enter your Full Name'
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
              />

              <label htmlFor="bannerID">Banner ID: </label>
              <input
                type="text"
                id="bannerID"
                autoComplete='off'
                placeholder='Enter your Banner ID'
                value={bannerID}
                onChange={(e) => setBannerID(e.target.value)}
              />

              <label htmlFor="email">NetID: </label>
              <input
                type="email"
                id="email"
                autoComplete='off'
                placeholder='Enter your NetID'
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />

              <label htmlFor="password">Password: </label>
              <div className="password-container">
                <input
                  type={showPassword ? "text" : "password"}
                  id="password"
                  autoComplete='off'
                  placeholder='Enter your Password'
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

              {error && <div className="error-message">{error}</div>}

              <button type="submit" className="btn btn-warning">Sign Up</button>
            </div>
          </form>

          <div className="login">
            <p>Already have an account?</p>
            <Link to="/login" className="btn btn-primary">Login</Link>
          </div>
        </div>
      </div>

      {showOTPModal && (
        <div className="otp-modal">
          <div className="otp-box">
            <h2>Verify OTP</h2>
            <p>Enter the OTP sent to your email address.</p>
            <form onSubmit={handleVerifyOTP}>
              <input
                type="text"
                placeholder="Enter OTP"
                value={otp}
                onChange={(e) => setOtp(e.target.value)}
                maxLength={6}
              />
              <button type="submit" className="btn btn-success">Verify</button>
            </form>
            <button
              className="btn btn-secondary"
              onClick={() => setShowOTPModal(false)}
            >
              Cancel
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default Signup;
