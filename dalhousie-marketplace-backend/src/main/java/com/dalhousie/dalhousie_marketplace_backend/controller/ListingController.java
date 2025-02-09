package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.service.ListingService;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    @Autowired
    private ListingService listingService;

    @PostMapping("/create")
    public ResponseEntity<String> createListing(@RequestParam("image") MultipartFile image, @ModelAttribute Listing listing, @RequestHeader(value = "Authorization", required = false) String token) throws IOException {
        Long sellerId = 1L; // Temporarily hardcoded seller ID

        Listing createdListing = listingService.createListing(listing, sellerId, image);

        return ResponseEntity.ok("Listing created successfully with ID: " + createdListing.getId());
    }
} 