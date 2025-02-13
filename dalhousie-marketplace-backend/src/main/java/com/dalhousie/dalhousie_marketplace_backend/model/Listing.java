package com.dalhousie.dalhousie_marketplace_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "listings")
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column
    private String description;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Column(nullable = false)
    private Boolean biddingAllowed = false;

    @Column
    private Double startingBid;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @ManyToOne
    @JoinColumn(name = "seller_id", referencedColumnName = "user_id")
    private User seller;   

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ListingStatus status = ListingStatus.ACTIVE;

    @Column(nullable = false)
    private Integer views = 0;

    @Column(nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private java.util.Date createdAt;

    @Column(nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private java.util.Date updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = new java.util.Date();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = new java.util.Date();
    }

    // Enum to represent the status of the listing
    public enum ListingStatus {
        ACTIVE, INACTIVE, SOLD
    }

    public User getSeller() {
        return seller;
    }

    public void setSeller(User seller) {
        this.seller = seller;
    }


    /**
     * Gets the listing ID
     * @return Long id of the listing
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the listing ID
     * @param id Long value to set as listing ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the listing title
     * @return String title of the listing
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the listing title
     * @param title String value to set as listing title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets the listing description
     * @return String description of the listing
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the listing description
     * @param description String value to set as listing description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the listing price
     * @return Double price of the listing
     */
    public Double getPrice() {
        return price;
    }

    /**
     * Sets the listing price
     * @param price Double value to set as listing price
     */
    public void setPrice(Double price) {
        this.price = price;
    }

    /**
     * Gets the listing quantity
     * @return Integer quantity of the listing
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the listing quantity
     * @param quantity Integer value to set as listing quantity
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * Gets whether bidding is allowed for the listing
     * @return Boolean indicating if bidding is allowed
     */
    public Boolean getBiddingAllowed() {
        return biddingAllowed;
    }

    /**
     * Sets whether bidding is allowed for the listing
     * @param biddingAllowed Boolean value to set bidding permission
     */
    public void setBiddingAllowed(Boolean biddingAllowed) {
        this.biddingAllowed = biddingAllowed;
    }

    /**
     * Gets the starting bid amount
     * @return Double starting bid amount
     */
    public Double getStartingBid() {
        return startingBid;
    }

    /**
     * Sets the starting bid amount
     * @param startingBid Double value to set as starting bid
     */
    public void setStartingBid(Double startingBid) {
        this.startingBid = startingBid;
    }

    /**
     * Gets the category ID
     * @return Long category ID of the listing
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the category ID
     * @param categoryId Long value to set as category ID
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Gets the listing status
     * @return ListingStatus enum value of the current status
     */
    public ListingStatus getStatus() {
        return status;
    }

    /**
     * Sets the listing status
     * @param status ListingStatus enum value to set as current status
     */
    public void setStatus(ListingStatus status) {
        this.status = status;
    }

    /**
     * Gets the number of views
     * @return Integer number of views
     */
    public Integer getViews() {
        return views;
    }

    /**
     * Sets the number of views
     * @param views Integer value to set as number of views
     */
    public void setViews(Integer views) {
        this.views = views;
    }

    /**
     * Gets the creation timestamp
     * @return Date when the listing was created
     */
    public java.util.Date getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp
     * @param createdAt Date to set as creation timestamp
     */
    public void setCreatedAt(java.util.Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets the last update timestamp
     * @return Date when the listing was last updated
     */
    public java.util.Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the last update timestamp
     * @param updatedAt Date to set as last update timestamp
     */
    public void setUpdatedAt(java.util.Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
