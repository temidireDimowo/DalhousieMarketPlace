// ListingService.java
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

    public Listing createListing(Listing listing, Long sellerId, MultipartFile image) throws IOException {
        // Validate category
        if (listing.getCategoryId() == null || listing.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Category ID is required and must be valid.");
        }
        Optional<Category> category = categoryRepository.findById(listing.getCategoryId());
        if (!category.isPresent()) {
            throw new RuntimeException("Category with ID " + listing.getCategoryId() + " does not exist.");
        }

        // Fetch seller
        User seller = userRepository.findById(sellerId)
            .orElseThrow(() -> new RuntimeException("User with id " + sellerId + " not found"));

        // Associate seller with listing
        listing.setSeller(seller);
        Listing savedListing = listingRepository.save(listing);

        // Delegate image saving to ListingImageService
        if (image != null && !image.isEmpty()) {
            listingImageService.saveImage(savedListing.getId(), image, sellerId, true);
        }

        return savedListing;
    }


}