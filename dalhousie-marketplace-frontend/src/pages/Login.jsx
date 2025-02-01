import React, { useState } from 'react';
import '../css/login.css';
import { Link } from 'react-router-dom';

const Login = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');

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

  return (
    <div className="App">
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
