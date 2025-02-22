package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.model.ListingImage;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingImageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class ListingImageService {

    @Autowired
    private ListingImageRepository listingImageRepository;

    @Autowired
    private ListingRepository listingRepository;

    public ListingImage saveImage(Long listingId, MultipartFile imageFile, Long sellerId, boolean isPrimary) throws IOException {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));
    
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
