package com.dalhousie.dalhousie_marketplace_backend.controller;
import com.dalhousie.dalhousie_marketplace_backend.DTO.ChangePasswordRequest;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import com.dalhousie.dalhousie_marketplace_backend.service.AuthService;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.dalhousie.dalhousie_marketplace_backend.util.JwtUtil;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Optional;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil;



    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody User user) {
        if (user == null || user.getEmail() == null || user.getEmail().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid user data. Email cannot be empty.");
        }

        try {
            String response = userService.registerUser(user);

            switch (response) {
                case "User registered successfully":
                    userService.generateAndSendOtp(user);
                    return ResponseEntity.status(HttpStatus.CREATED)
                            .body("User registered successfully. Please verify your email using the OTP sent to your email.");
                case "Email is already in use":
                    return ResponseEntity.status(HttpStatus.CONFLICT).body("Email is already in use");
                case "Banner ID is already in use":
                    return ResponseEntity.status(HttpStatus.CONFLICT).body("Banner ID is already in use");
                default:
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("An error occurred during registration: " + response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred during registration: " + e.getMessage());
        }


    }


    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginUser(@RequestBody User user) {
        Optional<User> authenticatedUser = userService.authenticate(user.getEmail(), user.getPasswordHash());

        Map<String, String> response = new HashMap<>();

        if (authenticatedUser.isEmpty()) {
            response.put("message", "Invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        User loggedInUser = authenticatedUser.get();

        if (!loggedInUser.getIsVerified()) {
            response.put("message", "User verification is pending. Please try again.");
            return ResponseEntity.status(HttpStatus.OK).body(response);
        }
        String token = jwtUtil.generateToken(loggedInUser.getEmail());
        Long userID =  loggedInUser.getUserId();
        response.put("message", "Login successful");
        response.put("token", token);
        response.put("userId", String.valueOf(userID));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody Map<String, String> requestData) {
        String email = requestData.get("email");
        String otp = requestData.get("otp");

        if (email == null || email.isEmpty() || otp == null || otp.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email and OTP are required.");
        }
        try {
            User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

            if (user.getOtp() == null || user.getOtpExpiry().isBefore(LocalDateTime.now())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("OTP expired. Please request a new one.");
            }

            if (!user.getOtp().equals(otp)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid OTP. Please try again.");
            }

            user.setIsVerified(true);
            user.setOtp(null);
            user.setOtpExpiry(null);
            user.setVerificationStatus("verified");
            userRepository.save(user);

            return ResponseEntity.status(HttpStatus.OK).body("Email verified successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred during OTP verification: " + e.getMessage());
        }


    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email) {
        userService.sendResetPasswordLink(email);
        return ResponseEntity.ok("Reset password link sent to email.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestParam("token") String token,
                                                @RequestParam("newPassword") String newPassword) {
        try {
            userService.resetPassword(token, newPassword);
            return ResponseEntity.ok("Password reset successful.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while resetting password.");
        }
    }

    @PutMapping("/delete-account")
    public ResponseEntity<String> softDeleteUser(@RequestHeader("Authorization") String authorizationHeader) {
        try {
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token.");
            }

            String jwtToken = authorizationHeader.substring(7);
            String loggedInEmail = jwtUtil.extractUsername(jwtToken);
            if (!jwtUtil.validateToken(jwtToken, loggedInEmail)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid or expired token.");
            }
            Optional<User> userOptional = userRepository.findByEmail(loggedInEmail);
            if (userOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("User with email " + loggedInEmail + " not found.");
            }

            User user = userOptional.get();
            user.setIsDeleted(true);
            userRepository.save(user);


            return ResponseEntity.ok("User deleted.");

        } catch (JwtException | IllegalArgumentException e) {
            // Handling JWT parsing or validation exceptions
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Error processing JWT token: " + e.getMessage());
        } catch (Exception e) {
            // Catch any other exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }
    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request) {
        try {
            boolean isUpdated = userService.changePassword(request.getUserId(), request.getOldPassword(), request.getNewPassword());
            if (isUpdated) {
                return ResponseEntity.ok("Password updated successfully");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Old password is incorrect");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error occurred while changing password");
        }
    }
}




