import React, { useState } from 'react';
import '../css/signup.css';
import { Link } from 'react-router-dom';

const Signup = () => {
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = (e) => {
    e.preventDefault();

    if(!firstName.trim()){
      setError('First Name is required.');
      return;
    }

    if(!lastName.trim()){
      setError('Last Name is required.')
      return;
    }

    if (!email.endsWith('@dal.ca')) {
      setError('Please enter a valid Dalhousie email address (@dal.ca)');
      return;
    }

    const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[@])[A-Za-z\d@]{8,}$/;
    if (!passwordRegex.test(password)) {
      setError('Password must be at least 8 characters long, include at least one letter, one number, and one special character (@).');
      return;
    }

    setError('');
    alert('Sign up successful!');
  };

  return (
    <div className='App'>
    <div className="signup-container">
      <h1 className="welcome-header">Welcome to Dalhousie Marketplace</h1>
      <div className="addUser">
        <h3>Sign Up</h3>
        <form className="addUserForm" onSubmit={handleSubmit}>
          <div className="inputGroup">
            <label htmlFor="firstName">First Name: </label>
            <input
              type="text"
              id="firstName"
              autoComplete='off'
              placeholder='Enter your First Name'
              value={firstName}
              onChange={(e) => setFirstName(e.target.value)}
            />

            <label htmlFor="lastName">Last Name: </label>
            <input
              type="text"
              id="lastName"
              autoComplete='off'
              placeholder='Enter your Last Name'
              value={lastName}
              onChange={(e) => setLastName(e.target.value)}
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
    </div>
  );
};

export default Signup;
