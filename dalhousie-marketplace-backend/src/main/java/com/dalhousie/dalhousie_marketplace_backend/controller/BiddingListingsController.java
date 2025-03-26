package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.service.ListingService;
import com.dalhousie.dalhousie_marketplace_backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class BiddingListingsController {

    @Autowired
    private ListingService listingService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Get all active listings available for bidding from a specific seller.
     *
     * @param sellerId ID of the seller
     * @return List of active bidding listings for the seller
     */
    @GetMapping("/bidding/seller/{sellerId}")
    public ResponseEntity<?> getBiddingListingsBySeller(@PathVariable Long sellerId) {
        try {
            List<Listing> biddingListings = listingService.getBiddingListingsBySeller(sellerId);
            return ResponseEntity.ok(biddingListings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving bidding listings: " + e.getMessage());
        }
    }

    /**
     * Get all active listings available for bidding from the authenticated seller.
     *
     * @param authHeader Authorization header with JWT token
     * @return List of active bidding listings for the authenticated seller
     */
    @GetMapping("/bidding/my-listings")
    public ResponseEntity<?> getMyBiddingListings(@RequestHeader("Authorization") String authHeader) {
        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            String token = authHeader.substring(7);
            Long sellerId = jwtUtil.extractUserId(token);

            List<Listing> biddingListings = listingService.getBiddingListingsBySeller(sellerId);
            return ResponseEntity.ok(biddingListings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving bidding listings: " + e.getMessage());
        }
    }
}