package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.DTO.BidRequest;
import com.dalhousie.dalhousie_marketplace_backend.DTO.BidStatusUpdateRequest;
import com.dalhousie.dalhousie_marketplace_backend.model.Bid;
import com.dalhousie.dalhousie_marketplace_backend.model.BidStatus;
import com.dalhousie.dalhousie_marketplace_backend.service.BidPaymentService;
import com.dalhousie.dalhousie_marketplace_backend.service.BidService;
import com.dalhousie.dalhousie_marketplace_backend.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for handling bid-related API endpoints.
 */
@RestController
@RequestMapping("/api/bids")
public class BidController {

    @Autowired
    private BidService bidService;

    @Autowired
    private BidPaymentService bidPaymentService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Creates a new bid on a listing.
     *
     * @param listingId The ID of the listing to bid on
     * @param bidRequest The bid details
     * @param authHeader Authorization header with JWT token
     * @return The created bid
     */
    @PostMapping("/{listingId}")
    public ResponseEntity<?> createBid(
            @PathVariable Long listingId,
            @Valid @RequestBody BidRequest bidRequest,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);

            // Create the bid
            Bid bid = bidService.createBid(
                    listingId,
                    userId,
                    bidRequest.getProposedPrice(),
                    bidRequest.getAdditionalTerms()
            );

            return ResponseEntity.ok(bid);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error creating bid: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating bid: " + e.getMessage());
        }
    }

    /**
     * Updates the status of a bid (accept, reject, etc.).
     *
     * @param bidId The ID of the bid to update
     * @param request The status update details
     * @param authHeader Authorization header with JWT token
     * @return The updated bid
     */
    @PutMapping("/{bidId}/status")
    public ResponseEntity<?> updateBidStatus(
            @PathVariable Long bidId,
            @Valid @RequestBody BidStatusUpdateRequest request,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);

            // Update bid status
            Bid updatedBid = bidService.updateBidStatus(
                    bidId,
                    userId,
                    request.getStatus()
            );

            return ResponseEntity.ok(updatedBid);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating bid status: " + e.getMessage());
        }
    }

    /**
     * Gets all bids for a specific listing.
     *
     * @param listingId The ID of the listing
     * @param authHeader Authorization header with JWT token
     * @return List of bids for the listing
     */
    @GetMapping("/listing/{listingId}")
    public ResponseEntity<?> getBidsByListing(
            @PathVariable Long listingId,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            List<Bid> bids = bidService.getBidsByListing(listingId);
            return ResponseEntity.ok(bids);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving bids: " + e.getMessage());
        }
    }

    /**
     * Gets all bids made by the authenticated user.
     *
     * @param authHeader Authorization header with JWT token
     * @return List of bids made by the user
     */
    @GetMapping("/user")
    public ResponseEntity<?> getUserBids(
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);

            List<Bid> bids = bidService.getBidsByUser(userId);
            return ResponseEntity.ok(bids);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving user bids: " + e.getMessage());
        }
    }

    /**
     * Gets a specific bid by ID.
     *
     * @param bidId The ID of the bid
     * @param authHeader Authorization header with JWT token
     * @return The bid with the specified ID
     */
    @GetMapping("/{bidId}")
    public ResponseEntity<?> getBidById(
            @PathVariable Long bidId,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            Bid bid = bidService.getBidById(bidId);
            if (bid == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Bid not found with ID: " + bidId);
            }

            return ResponseEntity.ok(bid);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving bid: " + e.getMessage());
        }
    }

    /**
     * Gets bids for a listing with a specific status.
     *
     * @param listingId The ID of the listing
     * @param status The status to filter by
     * @param authHeader Authorization header with JWT token
     * @return List of bids matching criteria
     */
    @GetMapping("/listing/{listingId}/status/{status}")
    public ResponseEntity<?> getBidsByStatus(
            @PathVariable Long listingId,
            @PathVariable String status,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            BidStatus bidStatus = BidStatus.valueOf(status.toUpperCase());
            List<Bid> bids = bidService.getBidsByListingAndStatus(listingId, bidStatus);
            return ResponseEntity.ok(bids);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid bid status: " + status);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving bids: " + e.getMessage());
        }
    }

    /**
     * Creates a counter offer to an existing bid.
     *
     * @param bidId The ID of the original bid
     * @param counterRequest The counter offer details
     * @param authHeader Authorization header with JWT token
     * @return The new counter bid
     */
    @PostMapping("/{bidId}/counter")
    public ResponseEntity<?> counterBid(
            @PathVariable Long bidId,
            @Valid @RequestBody BidRequest counterRequest,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);

            Bid counterBid = bidService.counterBid(
                    bidId,
                    userId,
                    counterRequest.getProposedPrice(),
                    counterRequest.getAdditionalTerms()
            );

            return ResponseEntity.ok(counterBid);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating counter offer: " + e.getMessage());
        }
    }

    /**
     * Finalizes bidding on a listing by selecting the highest bid as the winner.
     *
     * @param listingId The ID of the listing
     * @param authHeader Authorization header with JWT token
     * @return The winning bid
     */
    @PostMapping("/listing/{listingId}/finalize")
    public ResponseEntity<?> finalizeBidding(
            @PathVariable Long listingId,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);

            Bid winningBid = bidService.finalizeBidding(listingId, userId);
            return ResponseEntity.ok(winningBid);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error finalizing bidding: " + e.getMessage());
        }
    }

    /**
     * Gets the count of active bids for a listing.
     *
     * @param listingId The ID of the listing
     * @return The count of active bids
     */
    @GetMapping("/listing/{listingId}/count")
    public ResponseEntity<?> getActiveBidCount(@PathVariable Long listingId) {
        try {
            int count = bidService.getActiveBidCount(listingId);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error getting bid count: " + e.getMessage());
        }
    }

    /**
     * Initiates payment for an accepted bid.
     * Creates an order for the bid if one doesn't exist and redirects to Stripe checkout.
     *
     * @param bidId The ID of the accepted bid
     * @param authHeader Authorization header with JWT token
     * @return Checkout URL for payment
     */
    @PostMapping("/{bidId}/pay")
    public ResponseEntity<?> payForAcceptedBid(
            @PathVariable Long bidId,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);

            // Use the BidPaymentService to handle payment
            String checkoutUrl = bidPaymentService.createBidCheckoutSession(bidId, userId);

            Map<String, String> response = new HashMap<>();
            response.put("checkoutUrl", checkoutUrl);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing payment: " + e.getMessage());
        }
    }

    /**
     * Rejects a single bid.
     * Only the seller of the listing can reject a bid.
     *
     * @param bidId The ID of the bid to reject
     * @param authHeader Authorization header with JWT token
     * @return Response with status message
     */
    @PostMapping("/{bidId}/reject")
    public ResponseEntity<?> rejectSingleBid(
            @PathVariable Long bidId,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);

            // Use the existing update status functionality but force REJECTED status
            Bid rejectedBid = bidService.updateBidStatus(
                    bidId,
                    userId,
                    BidStatus.REJECTED
            );

            return ResponseEntity.ok(Map.of(
                    "message", "Bid successfully rejected",
                    "bid", rejectedBid
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error rejecting bid: " + e.getMessage());
        }
    }

    /**
     * Accepts a single bid and automatically rejects all other bids for the same listing.
     *
     * @param bidId The ID of the bid to accept
     * @param authHeader Authorization header with JWT token
     * @return Response with status message
     */
    @PostMapping("/{bidId}/accept")
    public ResponseEntity<?> acceptSingleBid(
            @PathVariable Long bidId,
            @RequestHeader("Authorization") String authHeader) {

        try {
            // Validate authorization
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Missing or invalid authorization token");
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);

            // Use a new service method to handle the acceptance of a single bid
            // and automatic rejection of others
            Bid acceptedBid = bidService.acceptSingleBid(
                    bidId,
                    userId
            );

            return ResponseEntity.ok(Map.of(
                    "message", "Bid successfully accepted. All other bids for this listing were rejected.",
                    "bid", acceptedBid
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error accepting bid: " + e.getMessage());
        }
    }
}