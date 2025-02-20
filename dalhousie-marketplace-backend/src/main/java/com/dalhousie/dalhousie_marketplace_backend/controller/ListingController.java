package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.model.ListingImage;
import com.dalhousie.dalhousie_marketplace_backend.service.ListingService;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingImageRepository;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    @Autowired
    private ListingService listingService;

    @Autowired
    private ListingImageRepository listingImageRepository;

    @GetMapping
    public ResponseEntity<List<Listing>> getAllListings() {
        List<Listing> listings = listingService.getAllListings();
        return ResponseEntity.ok(listings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getListingById(@PathVariable Long id) {
        try {
            Listing listing = listingService.getListingById(id);
            return ResponseEntity.ok(listing);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/create")
    public ResponseEntity<String> createListing(
            @RequestParam("image") MultipartFile image,
            @ModelAttribute Listing listing,
            @RequestHeader(value = "Authorization", required = false) String token) throws IOException {
        Long sellerId = 1L; // Temporarily hardcoded seller ID
        Listing createdListing = listingService.createListing(listing, sellerId, image);
        return ResponseEntity.ok("Listing created successfully with ID: " + createdListing.getId());
    }

    @GetMapping("/{listingId}/images/{imageId}")
    public ResponseEntity<?> getListingImage(@PathVariable Long listingId, @PathVariable Long imageId) {
        try {
            ListingImage image = listingImageRepository.findById(imageId)
                    .orElseThrow(() -> new RuntimeException("Image not found"));

            // Verify the image belongs to the correct listing
            if (!image.getListing().getId().equals(listingId)) {
                return ResponseEntity.notFound().build();
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(image.getImageType()));
            headers.setContentLength(image.getImageSize());

            return new ResponseEntity<>(image.getImageData(), headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error fetching image: " + e.getMessage());
        }
    }

    @GetMapping("/{listingId}/images")
    public ResponseEntity<?> getListingImages(@PathVariable Long listingId) {
        try {
            List<ListingImage> images = listingImageRepository.findByListingId(listingId);
            if (images.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            // Create a list of image metadata without the binary data
            List<ImageMetadata> imageMetadata = images.stream()
                    .map(img -> new ImageMetadata(
                            img.getId(),
                            img.getImageType(),
                            img.getImageSize(),
                            img.getIsPrimary(),
                            "/api/listings/" + listingId + "/images/" + img.getId()
                    ))
                    .toList();

            return ResponseEntity.ok(imageMetadata);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error fetching images: " + e.getMessage());
        }
    }

    // Inner class for image metadata
    private static class ImageMetadata {
        private Long id;
        private String contentType;
        private Long size;
        private Boolean isPrimary;
        private String url;

        public ImageMetadata(Long id, String contentType, Long size, Boolean isPrimary, String url) {
            this.id = id;
            this.contentType = contentType;
            this.size = size;
            this.isPrimary = isPrimary;
            this.url = url;
        }

        // Getters
        public Long getId() { return id; }
        public String getContentType() { return contentType; }
        public Long getSize() { return size; }
        public Boolean getIsPrimary() { return isPrimary; }
        public String getUrl() { return url; }
    }
}