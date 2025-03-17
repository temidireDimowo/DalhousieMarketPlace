package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.DTO.ReviewRequest;
import com.dalhousie.dalhousie_marketplace_backend.DTO.ReviewResponse;
import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.model.OrderItem;
import com.dalhousie.dalhousie_marketplace_backend.model.Review;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.OrderItemRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.ReviewRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ListingService listingService;

    /**
     * Create a new review
     */
    @Transactional
    public ReviewResponse createReview(Long userId, ReviewRequest reviewRequest) {
        // Check if user has purchased the item
        OrderItem orderItem = orderItemRepository.findById(reviewRequest.getOrderItemId())
                .orElseThrow(() -> new EntityNotFoundException("Order item not found"));

        // Validate that the order item belongs to the listing
        if (!orderItem.getListing().getId().equals(reviewRequest.getListingId())) {
            throw new IllegalArgumentException("The order item does not match the listing");
        }

        // Validate that the order belongs to the user
        if (!orderItem.getOrder().getUserId().equals(userId)) {
            throw new IllegalArgumentException("You can only review items you have purchased");
        }

        // Check if user has already reviewed this order item
        if (reviewRepository.existsByUserIdAndOrderItemId(userId, reviewRequest.getOrderItemId())) {
            throw new IllegalArgumentException("You have already reviewed this purchase");
        }

        // Create and save the review
        Review review = new Review();
        review.setUserId(userId);
        review.setOrderItemId(reviewRequest.getOrderItemId());
        review.setListingId(reviewRequest.getListingId());
        review.setRating(reviewRequest.getRating());
        review.setReviewText(reviewRequest.getReviewText());

        Review savedReview = reviewRepository.save(review);

        // Update listing rating stats
        updateListingRatingStats(review.getListingId());

        // Fetch the user and listing for the response
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Listing listing = listingRepository.findById(reviewRequest.getListingId())
                .orElseThrow(() -> new EntityNotFoundException("Listing not found"));

        // Build and return response
        return buildReviewResponse(savedReview, user, listing);
    }

    /**
     * Update an existing review
     */
    @Transactional
    public ReviewResponse updateReview(Long userId, Long reviewId, ReviewRequest reviewRequest) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Review not found"));

        // Ensure the review belongs to the user
        if (!review.getUserId().equals(userId)) {
            throw new IllegalArgumentException("You can only update your own reviews");
        }

        // Update the review
        review.setRating(reviewRequest.getRating());
        review.setReviewText(reviewRequest.getReviewText());

        Review updatedReview = reviewRepository.save(review);

        // Update listing rating stats after review update
        updateListingRatingStats(review.getListingId());

        // Fetch the user and listing for the response
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Listing listing = listingRepository.findById(review.getListingId())
                .orElseThrow(() -> new EntityNotFoundException("Listing not found"));

        // Build and return response
        return buildReviewResponse(updatedReview, user, listing);
    }

    /**
     * Delete a review
     */
    @Transactional
    public void deleteReview(Long userId, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Review not found"));

        // Ensure the review belongs to the user
        if (!review.getUserId().equals(userId)) {
            throw new IllegalArgumentException("You can only delete your own reviews");
        }

        // Store listing ID before deletion
        Long listingId = review.getListingId();

        // Delete the review
        reviewRepository.delete(review);

        // Update listing rating stats after review deletion
        updateListingRatingStats(listingId);
    }

    /**
     * Get a review by ID
     */
    public ReviewResponse getReviewById(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Review not found"));

        User user = userRepository.findById(review.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Listing listing = listingRepository.findById(review.getListingId())
                .orElseThrow(() -> new EntityNotFoundException("Listing not found"));

        return buildReviewResponse(review, user, listing);
    }

    /**
     * Get all reviews for a listing
     */
    public List<ReviewResponse> getReviewsByListingId(Long listingId) {
        List<Review> reviews = reviewRepository.findByListingId(listingId);
        List<ReviewResponse> reviewResponses = new ArrayList<>();

        for (Review review : reviews) {
            User user = userRepository.findById(review.getUserId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));

            Listing listing = listingRepository.findById(review.getListingId())
                    .orElseThrow(() -> new EntityNotFoundException("Listing not found"));

            reviewResponses.add(buildReviewResponse(review, user, listing));
        }

        return reviewResponses;
    }

    /**
     * Get the average rating for a listing
     */
    public Double getAverageRatingForListing(Long listingId) {
        Double average = reviewRepository.getAverageRatingForListing(listingId);
        return average != null ? average : 0.0;
    }

    /**
     * Get the number of reviews for a listing
     */
    public Long getReviewCountForListing(Long listingId) {
        Long count = reviewRepository.getReviewCountForListing(listingId);
        return count != null ? count : 0L;
    }

    /**
     * Check if a user has already reviewed an order item
     */
    public boolean hasUserReviewedOrderItem(Long userId, Long orderItemId) {
        return reviewRepository.existsByUserIdAndOrderItemId(userId, orderItemId);
    }

    /**
     * Get all reviews by a user
     */
    public List<ReviewResponse> getReviewsByUserId(Long userId) {
        List<Review> reviews = reviewRepository.findByUserId(userId);
        List<ReviewResponse> reviewResponses = new ArrayList<>();

        for (Review review : reviews) {
            try {
                User user = userRepository.findById(review.getUserId())
                        .orElse(null);

                Listing listing = listingRepository.findById(review.getListingId())
                        .orElse(null);

                if (user != null && listing != null) {
                    reviewResponses.add(buildReviewResponse(review, user, listing));
                }
            } catch (Exception e) {
                // Log and skip problematic reviews
                System.err.println("Error processing review: " + review.getReviewId() + " - " + e.getMessage());
            }
        }

        return reviewResponses;
    }

    /**
     * Get order items that are eligible for review
     */
    public List<Long> getEligibleOrderItemsForReview(Long userId) {
        // Get all order items for the user
        List<OrderItem> userOrderItems = orderItemRepository.findByUserId(userId);

        return userOrderItems.stream()
                .filter(item -> item.getOrder().getOrderStatus() == com.dalhousie.dalhousie_marketplace_backend.model.OrderStatus.COMPLETED)
                .filter(item -> !reviewRepository.existsByUserIdAndOrderItemId(userId, item.getOrderItemId()))
                .map(OrderItem::getOrderItemId)
                .collect(Collectors.toList());
    }

    /**
     * Helper method to build a ReviewResponse from a Review entity
     */
    public ReviewResponse buildReviewResponse(Review review, User user, Listing listing) {
        ReviewResponse response = new ReviewResponse();
        response.setReviewId(review.getReviewId());
        response.setUserId(user.getUserId());

        // Set username based on your User model
        // If your User class has getUsername()
        response.setUsername(user.getUsername());
        // If your User class has getName() instead, use this:
        // response.setUsername(user.getName());

        response.setListingId(listing.getId());
        response.setListingTitle(listing.getTitle());
        response.setRating(review.getRating());
        response.setReviewText(review.getReviewText());
        response.setCreatedAt(review.getCreatedAt());
        response.setUpdatedAt(review.getUpdatedAt());
        return response;
    }

    /**
     * Update listing rating statistics
     */
    private void updateListingRatingStats(Long listingId) {
        // Calculate the new average rating
        Double averageRating = reviewRepository.getAverageRatingForListing(listingId);

        // Get the new review count
        Long reviewCount = reviewRepository.getReviewCountForListing(listingId);

        // Update the listing
        listingService.updateListingRatingStats(
                listingId,
                averageRating != null ? averageRating : 0.0,
                reviewCount != null ? reviewCount.intValue() : 0
        );
    }
}