package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.service.ListingService;
import com.dalhousie.dalhousie_marketplace_backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    @Autowired
    private ListingService listingService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/create")
public ResponseEntity<String> createListing(
        @RequestParam("images") MultipartFile[] images,  // Accept multiple images
        @ModelAttribute Listing listing,
        @RequestHeader(value = "Authorization", required = false) String token) throws IOException {

    // Check if token is present
    if (token == null || !token.startsWith("Bearer ")) {
        return ResponseEntity.status(401).body("Unauthorized: Missing or invalid token.");
    }

    // Extract user email from token
    String jwtToken = token.substring(7);
    String userEmail = jwtUtil.extractUsername(jwtToken);

    if (userEmail == null || userEmail.isEmpty()) {
        return ResponseEntity.status(401).body("Unauthorized: Invalid token.");
    }

    // Create listing
    Listing createdListing = listingService.createListing(listing, userEmail, images);

    return ResponseEntity.ok("Listing created successfully with ID: " + createdListing.getId());
}
}
