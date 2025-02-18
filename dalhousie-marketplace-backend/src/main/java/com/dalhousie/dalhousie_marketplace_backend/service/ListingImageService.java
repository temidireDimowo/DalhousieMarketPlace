package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.model.ListingImage;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingImageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Service
public class ListingImageService {

    @Autowired
    private ListingImageRepository listingImageRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Transactional  // Ensures atomicity (all changes succeed or fail together)
    public ListingImage saveImage(Long listingId, MultipartFile imageFile, Long sellerId, boolean isPrimary) throws IOException {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        // Check if a primary image already exists for this listing
        if (isPrimary) {
            Optional<ListingImage> existingPrimary = listingImageRepository.findByListingAndIsPrimary(listing, true);
            if (existingPrimary.isPresent()) {
                throw new RuntimeException("A primary image already exists for this listing.");
            }
        }

        ListingImage listingImage = new ListingImage();
        listingImage.setListing(listing);
        listingImage.setSellerId(sellerId);
        listingImage.setImageData(imageFile.getBytes());
        listingImage.setImageType(imageFile.getContentType());
        listingImage.setImageSize(imageFile.getSize());
        listingImage.setIsPrimary(isPrimary);

        return listingImageRepository.save(listingImage);
    }
}
