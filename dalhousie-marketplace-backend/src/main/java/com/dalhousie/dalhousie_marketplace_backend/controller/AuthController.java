package com.dalhousie.dalhousie_marketplace_backend.controller;
import com.dalhousie.dalhousie_marketplace_backend.DTO.ChangePasswordRequest;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import com.dalhousie.dalhousie_marketplace_backend.service.AuthService;
import exception.InvalidPasswordException;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.dalhousie.dalhousie_marketplace_backend.util.JwtUtil;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
import exception.UserNotFoundException;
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
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody User user) {
        if (user == null || user.getEmail() == null || user.getEmail().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid user data. Email cannot be empty.");
        }

        try {
            String response = userService.registerUser(user);

            return switch (response) {
                case "User registered successfully" -> {
                    userService.generateAndSendOtp(user);
                    yield ResponseEntity.status(HttpStatus.CREATED)
                            .body("User registered successfully. Please verify your email using the OTP sent to your email.");
                }
                case "Email is already in use" ->
                        ResponseEntity.status(HttpStatus.CONFLICT).body("Email is already in use");
                case "Banner ID is already in use" ->
                        ResponseEntity.status(HttpStatus.CONFLICT).body("Banner ID is already in use");
                default ->
                        ResponseEntity.status(HttpStatus.BAD_REQUEST).body("An error occurred during registration: " + response);
            };
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred during registration: " + e.getMessage());
        }


    }


    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginUser(@RequestBody User user) {
        Optional<User> authenticatedUser = userService.authenticate(user.getEmail());
        Map<String, String> response = new HashMap<>();
        if (authenticatedUser.isEmpty()) {
            response.put("message", "Account does not exist. Please sign up.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    User loggedInUser = authenticatedUser.get();
        if (!passwordEncoder.matches(user.getPasswordHash(), loggedInUser.getPasswordHash()))  {
            response.put("message", "Please enter valid credentials");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        if (!loggedInUser.isVerified()) {
            response.put("message", "User verification is pending. Please try again.");
            return ResponseEntity.status(HttpStatus.OK).body(response);
        }
        String token = jwtUtil.generateToken(loggedInUser);
        response.put("message", "Login successful");
        response.put("token", token);
        response.put("userId", String.valueOf(loggedInUser.getUserId()));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable Long userId,
                                         @RequestHeader("Authorization") String authorizationHeader) {
        try {
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Missing or invalid authorization token."));
            }

            String jwtToken = authorizationHeader.substring(7);
            String loggedInEmail = jwtUtil.extractUsername(jwtToken);
            if (!jwtUtil.validateToken(jwtToken, loggedInEmail)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Invalid or expired token."));
            }

            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "User not found."));
            }

            User user = userOptional.get();

            Map<String, Object> userData = new HashMap<>();
            userData.put("userId", user.getUserId());
            userData.put("fullName", user.getUsername());
            userData.put("email", user.getEmail());
            userData.put("bannerId", user.getbannerId());
            userData.put("verificationStatus", user.getVerificationStatus());

            return ResponseEntity.ok(userData);

        } catch (JwtException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Error processing JWT token: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "An unexpected error occurred: " + e.getMessage()));
        }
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

    @DeleteMapping("/delete-account")
    public ResponseEntity<String> deleteUserAccount(@RequestHeader("Authorization") String authorizationHeader) {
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

            userRepository.delete(userOptional.get());

            return ResponseEntity.ok("User deleted permanently. You can re-register anytime.");
        } catch (JwtException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Error processing JWT token: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }


    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request,
                                                 @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.extractUserId(token);  // ✅ FIXED: Use jwtUtil instead of jwtService

            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing token");
            }

            if (request.getOldPassword() == null || request.getNewPassword() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
            }

            boolean isUpdated = userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());

            if (isUpdated) {
                return ResponseEntity.ok("Password updated successfully");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Old password is incorrect");
            }
        } catch (UserNotFoundException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        } catch (InvalidPasswordException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid old password");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error occurred while changing password");
        }
    }


}





