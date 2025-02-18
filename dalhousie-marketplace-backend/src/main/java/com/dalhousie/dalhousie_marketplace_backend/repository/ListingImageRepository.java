package com.dalhousie.dalhousie_marketplace_backend.repository;

import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.model.ListingImage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ListingImageRepository extends JpaRepository<ListingImage, Long> {
    Optional<ListingImage> findByListingAndIsPrimary(Listing listing, Boolean isPrimary);
}
