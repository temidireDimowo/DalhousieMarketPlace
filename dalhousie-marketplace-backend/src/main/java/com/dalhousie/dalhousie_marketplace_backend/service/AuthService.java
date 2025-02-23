package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.dalhousie.dalhousie_marketplace_backend.util.JwtUtil;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Random;


@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JavaMailSender mailSender;


    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtUtil jwtUtil;

    public AuthService(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    // Register a new user
    public String registerUser(User user) {
        // Check if email already exists
        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());

        if (existingUser.isPresent()) {
            return "Email is already in use. Please use a different email or log in.";
        }

        Optional<User> existingBannerId = userRepository.findByBannerId(user.getbannerId());
        if (existingBannerId.isPresent()) {
            return "Banner ID is already in use.";
        }

        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        user.setIsVerified(false);
        user.setVerificationStatus("Pending");
        user.setAccountStatus("Active");
        user.setCreatedAt(LocalDateTime.now());

        userRepository.save(user);
        return "User registered successfully";
    }

    // Authenticate user
    public Optional<User> authenticate(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(user -> passwordEncoder.matches(password, user.getPasswordHash()));
    }

    public void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
    public void generateAndSendOtp(User user) {
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        userRepository.save(user);

        // Send OTP via email
        String subject = "Email Verification OTP";
        String message = "Your OTP for email verification is: " + otp;
        sendEmail(user.getEmail(), subject, message);
    }
    public Collection<? extends GrantedAuthority> getAuthorities(String username) {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    public void sendResetPasswordLink(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtil.generateResetToken(email);
        String resetLink = "http://localhost:3004/reset-password?token=" + token;

        sendEmail(user.getEmail(), "Reset Your Password",
                "Click the link to reset your password: " + resetLink);
    }

    public void resetPassword(String token, String newPassword) {
        String email = jwtUtil.validateResetToken(token);
        if (email == null) {
            throw new RuntimeException("Invalid or expired token");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        // Fetch the user by userId
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return false; // User not found
        }

        User user = userOpt.get();

        // Check if the old password matches the stored password
        if (passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            // Encrypt the new password and update the user
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return true; // Password updated
        } else {
            return false; // Old password does not match
        }
    }
}
