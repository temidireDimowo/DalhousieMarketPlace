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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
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


        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        user.setIsVerified(false);
        user.setVerificationStatus("Pending");
        user.setAccountStatus("Active");
        user.setCreatedAt(LocalDateTime.now());

        if (existingUser.isPresent()) {
            if (existingUser.get().isVerified()) {
                return "Email is already in use. Please use a different email or log in.";
            }

            Optional<User> existingBannerId = userRepository.findByBannerId(user.getbannerId());
            if (existingBannerId.isPresent() && !existingBannerId.get().getEmail().equals(user.getEmail())) {
                return "Banner ID is already in use.";
            }

            User updateUser = existingUser.get();
            if (updateUser.getUserId() != null) {
                user.setUserId(updateUser.getUserId());
                updateUser.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
                updateUser.setVerificationStatus("Pending");
                updateUser.setAccountStatus("Active");
                updateUser.setCreatedAt(LocalDateTime.now());

                // Save the updated user (this will update the existing row)
                userRepository.save(updateUser); // This will update the existing user, not create a new row
                return "User registered successfully";
            }
        }
        Optional<User> existingBannerId = userRepository.findByBannerId(user.getbannerId());
        if (existingBannerId.isPresent()) {
            return "Banner ID is already in use.";
        }



        userRepository.save(user);
        return "User registered successfully";
    }

    // Authenticate user
    public Optional<User> authenticate(String email) {
        return userRepository.findByEmail(email);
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
        String message = "Your OTP for email verification is:\n" + otp + "\nThis OTP is valid for 5 minutes.";
        sendEmail(user.getEmail(), subject, message);
    }
    public Collection<? extends GrantedAuthority> getAuthorities(String username) {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    public void sendResetPasswordLink(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        String token = jwtUtil.generateResetToken(email);
        //String resetLink = baseUrl + "/reset-password?token=" + token;
        //String resetLink = "http://localhost:3001/reset-password?token=" + token;
        String resetLink = "http://172.17.1.57:3000/reset-password?token=" + token;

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

        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return false;
        }

        User user = userOpt.get();

        if (passwordEncoder.matches(oldPassword, user.getPasswordHash())) {

            user.setPasswordHash(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return true;
        } else {
            return false;
        }
    }
}
