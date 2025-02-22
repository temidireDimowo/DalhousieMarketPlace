package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import com.dalhousie.dalhousie_marketplace_backend.model.Category;
import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.model.ListingImage;
import com.dalhousie.dalhousie_marketplace_backend.repository.CategoryRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingImageRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    @Autowired
    private ListingImageRepository listingImageRepository;

    @Transactional(readOnly = true)
    public List<Listing> getAllListings() {
        return listingRepository.findAll();
    }

    @Transactional
    public Listing createListing(Listing listing, Long sellerId, MultipartFile image) throws IOException {
        if (listing.getCategoryId() == null || listing.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Category ID is required and must be valid.");
        }
        Optional<Category> category = categoryRepository.findById(listing.getCategoryId());
        if (!category.isPresent()) {
            throw new RuntimeException("Category with ID " + listing.getCategoryId() + " does not exist.");
        }

        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("User with id " + sellerId + " not found"));

        listing.setSeller(seller);
        Listing savedListing = listingRepository.save(listing);

        if (image != null && !image.isEmpty()) {
            listingImageService.saveImage(savedListing.getId(), image, sellerId, true);
        }

        return savedListing;
    }

    @Transactional(readOnly = true)
    public Listing getListingById(Long id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found with id: " + id));

        // Increment view count
        listing.setViews(listing.getViews() + 1);
        listingRepository.save(listing);

        return listing;
    }
}