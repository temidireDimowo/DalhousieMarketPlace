package com.dalhousie.dalhousie_marketplace_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Getter
@Setter
@Table(name = "listing_images")
public class ListingImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "listing_id", referencedColumnName = "id", nullable = false)  // Links to the Listing table
    private Listing listing;  

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Lob
    @Column(name = "image_data", nullable = false)
    private byte[] imageData;

    @Column(name = "image_type", nullable = false)
    private String imageType;

    @Column(name = "image_size", nullable = false)
    private Long imageSize;

    @Column(name = "created_at", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = "updated_at", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary;

    @PrePersist
    protected void onCreate() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = new Date();
    }

    /**
     * Gets the image ID
     * @return Long ID of the image
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the image ID
     * @param id Long value to set as image ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the associated listing
     * @return Listing object associated with this image
     */
    public Listing getListing() {
        return listing;
    }

    /**
     * Sets the associated listing
     * @param listing Listing object to associate with this image
     */
    public void setListing(Listing listing) {
        this.listing = listing;
    }

    /**
     * Gets the seller ID
     * @return Long ID of the seller
     */
    public Long getSellerId() {
        return sellerId;
    }

    /**
     * Sets the seller ID
     * @param sellerId Long value to set as seller ID
     */
    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    /**
     * Gets the image data
     * @return byte[] array containing the image data
     */
    public byte[] getImageData() {
        return imageData;
    }

    /**
     * Sets the image data
     * @param imageData byte[] array containing the image data to set
     */
    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }

    /**
     * Gets the image type
     * @return String representing the image type
     */
    public String getImageType() {
        return imageType;
    }

    /**
     * Sets the image type
     * @param imageType String value to set as image type
     */
    public void setImageType(String imageType) {
        this.imageType = imageType;
    }

    /**
     * Gets the image size
     * @return Long value representing the image size
     */
    public Long getImageSize() {
        return imageSize;
    }

    /**
     * Sets the image size
     * @param imageSize Long value to set as image size
     */
    public void setImageSize(Long imageSize) {
        this.imageSize = imageSize;
    }

    /**
     * Gets the creation timestamp
     * @return Date when the image was created
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp
     * @param createdAt Date to set as creation timestamp
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets the last update timestamp
     * @return Date when the image was last updated
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the last update timestamp
     * @param updatedAt Date to set as last update timestamp
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Gets whether this is the primary image
     * @return Boolean indicating if this is the primary image
     */
    public Boolean getIsPrimary() {
        return isPrimary;
    }

    /**
     * Sets whether this is the primary image
     * @param isPrimary Boolean value to set primary image status
     */
    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
}
