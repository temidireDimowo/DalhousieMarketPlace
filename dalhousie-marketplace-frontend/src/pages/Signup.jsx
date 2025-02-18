import React, { useState } from "react";
import axios from "axios";
import "../css/signup.css";
import "../css/otp.css";
import { Link, useNavigate } from "react-router-dom";
import { BASE_URL } from "../constant_url";

const Signup = () => {
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [bannerID, setBannerID] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [errors, setErrors] = useState("");
  const [showOTPModal, setShowOTPModal] = useState(false);
  const [otp, setOtp] = useState("");
  const navigate = useNavigate();

  const validateInputs = () => {
    const newErrors = {}; 
    console.log(BASE_URL)
    if (!fullName.trim()) {
      newErrors.fullName = "Full Name is required.";
    }

    const bannerIDRegex = /^[A-Za-z]\d{8}$/;
    if (!bannerIDRegex.test(bannerID)) {
      newErrors.bannerID = "Banner ID must start with a letter followed by 8 digits (e.g., B12345678).";
    }

    if (!email.endsWith("@dal.ca")) {
      newErrors.email = "Please enter a valid NetID address (@dal.ca).";
    }

    const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[@])[A-Za-z\d@]{8,}$/;
    if (!passwordRegex.test(password)) {
      newErrors.password = "Password must be at least 8 characters long, include at least one letter, one number, and one special character (@).";
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSignup = async (e) => {
    e.preventDefault();
    if (!validateInputs()) return;

    const signupData = {
      email,
      passwordHash: password,
      username: fullName,
      bannerId: bannerID,
    };

    try {
      const response = await axios.post(
        BASE_URL+"/api/auth/register",
        signupData,
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      if (response.status === 201 && response.data.includes("User registered successfully")) {
        setShowOTPModal(true);
        alert("Signup successful, awaiting OTP verification.");
      } else if (response.status === 409) {
        setErrors({ email: "This email is already registered. Please use a different email." });
      } else {
        setErrors({ form: "An unexpected error occurred during signup." });
      }
    } catch (error) {
      if (error.response) {
        setErrors({ form: error.response.data || "An error occurred during signup." });
      } else {
        setErrors({ form: "Connection error. Please try again later." });
      }
    }
  };

  const handleVerifyOTP = async (e) => {
    e.preventDefault();

    if (!otp.trim()) {
      alert("Please enter the OTP.");
      return;
    }

    try {
      const response = await axios.post(BASE_URL+"/api/auth/verify-otp", {
        email,
        otp,
      });

      if (response.status === 200) {
        alert("OTP Verified Successfully. Signup complete!");
        setShowOTPModal(false);
        navigate("/login");
      }
    } catch (error) {
      if (error.response?.status === 400) {
        alert(error.response.data || "Invalid OTP. Please try again.");
      } else if (error.response?.status === 404) {
        alert("User or OTP not found. Please re-check.");
      } else {
        alert("Error during OTP verification. Please try again.");
        console.error("OTP Verification Error:", error);
      }
    }
  };

  return (
    <div className="signup-App">
      <h1 className="signup-title">Welcome to Dalhousie Marketplace</h1>
      <div className="signup-container">
        <div className="signup-box">
          <h3>Sign Up</h3>
          <form className="signup-form" onSubmit={handleSignup}>
            <div className="inputGroup">
              <label htmlFor="fullName">Full Name: </label>
              <input
                type="text"
                id="fullName"
                autoComplete="off"
                placeholder="Enter your Full Name"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
              />
              {errors.fullName && <div className="signup-error-message">{errors.fullName}</div>}

              <label htmlFor="bannerID">Banner ID: </label>
              <input
                type="text"
                id="bannerID"
                autoComplete="off"
                placeholder="Enter your Banner ID"
                value={bannerID}
                onChange={(e) => setBannerID(e.target.value)}
              />
              {errors.bannerID && <div className="signup-error-message">{errors.bannerID}</div>}

              <label htmlFor="email">NetID: </label>
              <input
                type="email"
                id="email"
                autoComplete="off"
                placeholder="Enter your NetID"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
              {errors.email && <div className="signup-error-message">{errors.email}</div>}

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
                  aria-label={showPassword ? "Hide password" : "Show password"}
                  onClick={() => setShowPassword(!showPassword)}
                >
                  {showPassword ? "Hide" : "Show"}
                </button>
              </div>
              {errors.password && <div className="signup-error-message">{errors.password}</div>}

              {errors.form && <div className="signup-error-message">{errors.form}</div>}

              <button type="submit" className="btn btn-warning">
                Sign Up
              </button>
            </div>
          </form>

          <div className="signup-login-link">
            <p>Already have an account?</p>
            <Link to="/login" className="btn btn-primary">
              Login
            </Link>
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
              <button type="submit" className="btn btn-success">
                Verify
              </button>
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
