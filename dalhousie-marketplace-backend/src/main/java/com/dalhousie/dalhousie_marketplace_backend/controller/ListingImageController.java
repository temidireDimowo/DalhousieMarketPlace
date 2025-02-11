package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.model.ListingImage;
import com.dalhousie.dalhousie_marketplace_backend.service.ListingImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/listings/{listingId}/images")
public class ListingImageController {

    @Autowired
    private ListingImageService listingImageService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadImage(@PathVariable Long listingId,
                                              @RequestParam("image") MultipartFile imageFile,
                                              @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            Long sellerId = token != null ? extractSellerIdFromToken(token) : 1L;
            listingImageService.saveImage(listingId, imageFile, sellerId, false);

            return ResponseEntity.ok("Image uploaded successfully");
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Error uploading image: " + e.getMessage());
        }
    }

    private Long extractSellerIdFromToken(String token) {
        return 1L;
    }
} 
