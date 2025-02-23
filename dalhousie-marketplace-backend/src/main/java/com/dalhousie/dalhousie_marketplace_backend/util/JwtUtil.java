package com.dalhousie.dalhousie_marketplace_backend.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import org.springframework.beans.factory.annotation.Autowired;


import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
    @Autowired
    private UserRepository userRepository;

    private String secretKey = "CBBAFF36D1B6EAD227C9E573495B12FBFAEF93F7C4FD825BCD3A7B4FBCC58680";

    // Method to generate a JWT token
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10))  // 10 hours expiration time
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    // Method to validate the JWT token
    public boolean validateToken(String token, String username) {
        String usernameFromToken = extractUsername(token);
        return (usernameFromToken.equals(username) && !isTokenExpired(token));
    }

    // Method to extract the username (subject) from the token
    public String extractUsername(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // Method to check if the token is expired
    private boolean isTokenExpired(String token) {
        Date expiration = extractExpiration(token);
        return expiration.before(new Date());
    }

    // Method to extract expiration date from the token
    private Date extractExpiration(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
    }

    public String generateResetToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setExpiration(new Date(System.currentTimeMillis() + 10 * 60 * 1000)) // 10 min expiry
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    public String validateResetToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (Exception e) {
            return null;
        }
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public Long getUserIdFromUsername(String username) {
        return userRepository.findByEmail(username)
                .map(User::getUserId)  // Get the ID from the user if found
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
    }

    public String getEmailFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();  // The email is stored in the 'sub' claim
        } catch (JwtException | IllegalArgumentException e) {
            throw new RuntimeException("Unable to extract email from the token", e);
        }
    }
}
