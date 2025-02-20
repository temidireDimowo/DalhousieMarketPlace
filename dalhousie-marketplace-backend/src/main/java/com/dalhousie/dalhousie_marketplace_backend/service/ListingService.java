package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import com.dalhousie.dalhousie_marketplace_backend.model.Category;
import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.model.ListingImage;
import com.dalhousie.dalhousie_marketplace_backend.repository.CategoryRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;

import java.io.IOException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ListingService {

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ListingImageService listingImageService;

    public Listing createListing(Listing listing, String sellerEmail, MultipartFile[] images) throws IOException {
        // Validate category
        if (listing.getCategoryId() == null || listing.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Category ID is required and must be valid.");
        }
        Optional<Category> category = categoryRepository.findById(listing.getCategoryId());
        if (!category.isPresent()) {
            throw new RuntimeException("Category with ID " + listing.getCategoryId() + " does not exist.");
        }
    
        // Fetch seller by email
        User seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() -> new RuntimeException("User with email " + sellerEmail + " not found"));
    
        // Ensure only verified users can post items
        if (!seller.getIsVerified()) {
            throw new RuntimeException("User is not verified. Please verify your email before posting.");
        }
    
        // Associate seller with listing
        listing.setSeller(seller);
        Listing savedListing = listingRepository.save(listing);
    
        // Save multiple images
        if (images != null && images.length > 0) {
            boolean isFirstImage = true;
            for (MultipartFile image : images) {
                if (!image.isEmpty()) {
                    listingImageService.saveImage(savedListing.getId(), image, seller.getUserId(), isFirstImage);
                    isFirstImage = false;  // Set the first image as primary, rest as secondary
                }
            }
        }
    
        return savedListing;
    }
    
}
