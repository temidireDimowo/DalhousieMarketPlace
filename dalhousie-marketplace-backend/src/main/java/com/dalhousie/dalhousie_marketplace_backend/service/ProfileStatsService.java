package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.*;
import com.dalhousie.dalhousie_marketplace_backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for retrieving profile statistics.
 */
@Service
public class ProfileStatsService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BidRepository bidRepository;

    /**
     * Get comprehensive profile statistics for a user.
     *
     * @param userId The user ID
     * @return Map containing all statistics
     */
    public Map<String, Object> getProfileStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // Add buyer statistics
        stats.putAll(getBuyerStats(userId));

        // Add seller statistics
        stats.putAll(getSellerStats(userId));

        return stats;
    }

    /**
     * Get statistics related to the user's buying activities.
     *
     * @param userId The user ID
     * @return Map of buyer statistics
     */
    public Map<String, Object> getBuyerStats(Long userId) {
        Map<String, Object> buyerStats = new HashMap<>();

        // Get all orders made by the user
        List<Order> userOrders = orderRepository.findByUserId(userId);

        // Calculate total orders and total spent
        int totalOrders = userOrders.size();
        BigDecimal totalSpent = userOrders.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Count orders by status
        long pendingOrders = userOrders.stream()
                .filter(order -> order.getOrderStatus() == OrderStatus.PENDING)
                .count();

        long completedOrders = userOrders.stream()
                .filter(order -> order.getOrderStatus() == OrderStatus.COMPLETED)
                .count();

        long cancelledOrders = userOrders.stream()
                .filter(order -> order.getOrderStatus() == OrderStatus.CANCELLED)
                .count();

        // Count bids made by user
        List<Bid> userBids = bidRepository.findByBuyerId(userId);
        int totalBids = userBids.size();

        // Count active bids (PENDING or COUNTERED)
        long activeBids = userBids.stream()
                .filter(bid -> bid.getStatus() == BidStatus.PENDING || bid.getStatus() == BidStatus.COUNTERED)
                .count();

        // Count accepted bids
        long acceptedBids = userBids.stream()
                .filter(bid -> bid.getStatus() == BidStatus.ACCEPTED)
                .count();

        // Count successful bids (PAID)
        long successfulBids = userBids.stream()
                .filter(bid -> bid.getStatus() == BidStatus.PAID)
                .count();

        // Create the buyer stats object
        Map<String, Object> buyingActivity = new HashMap<>();
        buyingActivity.put("totalOrders", totalOrders);
        buyingActivity.put("totalSpent", totalSpent);
        buyingActivity.put("pendingOrders", pendingOrders);
        buyingActivity.put("completedOrders", completedOrders);
        buyingActivity.put("cancelledOrders", cancelledOrders);

        Map<String, Object> biddingActivity = new HashMap<>();
        biddingActivity.put("totalBids", totalBids);
        biddingActivity.put("activeBids", activeBids);
        biddingActivity.put("acceptedBids", acceptedBids);
        biddingActivity.put("successfulBids", successfulBids);

        // Add to main buyer stats
        buyerStats.put("buyingActivity", buyingActivity);
        buyerStats.put("biddingActivity", biddingActivity);

        return buyerStats;
    }

    /**
     * Get statistics related to the user's selling activities.
     *
     * @param userId The user ID
     * @return Map of seller statistics
     */
    public Map<String, Object> getSellerStats(Long userId) {
        Map<String, Object> sellerStats = new HashMap<>();

        // Get all listings by the seller
        List<Listing> sellerListings = listingRepository.findBySellerId(userId);

        // Calculate total listings
        int totalListings = sellerListings.size();

        // Count listings by status
        long activeListings = sellerListings.stream()
                .filter(listing -> listing.getStatus() == Listing.ListingStatus.ACTIVE)
                .count();

        long inactiveListings = sellerListings.stream()
                .filter(listing -> listing.getStatus() == Listing.ListingStatus.INACTIVE)
                .count();

        long soldListings = sellerListings.stream()
                .filter(listing -> listing.getStatus() == Listing.ListingStatus.SOLD)
                .count();

        // Calculate total sales (all sold listings)
        BigDecimal totalSales = BigDecimal.ZERO;

        // Get all listing IDs for this seller
        List<Long> listingIds = sellerListings.stream()
                .map(Listing::getId)
                .toList();

        // Get all order items for these listings
        List<OrderItem> soldItems = orderItemRepository.findByListingIdIn(listingIds);

        // Calculate total sales from regular purchases
        BigDecimal regularSales = soldItems.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate sales from bids
        List<Bid> acceptedAndPaidBids = bidRepository.findAcceptedAndPaidBidsBySellerId(userId);
        BigDecimal bidSales = acceptedAndPaidBids.stream()
                .map(bid -> BigDecimal.valueOf(bid.getProposedPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Combine regular sales and bid sales
        totalSales = regularSales.add(bidSales);

        // Count bids received on seller's listings
        List<Bid> receivedBids = bidRepository.findBySellerListings(listingIds);
        int totalBidsReceived = receivedBids.size();

        // Count active bids (PENDING or COUNTERED)
        long activeBidsReceived = receivedBids.stream()
                .filter(bid -> bid.getStatus() == BidStatus.PENDING || bid.getStatus() == BidStatus.COUNTERED)
                .count();

        // Create the seller stats object
        Map<String, Object> listingActivity = new HashMap<>();
        listingActivity.put("totalListings", totalListings);
        listingActivity.put("activeListings", activeListings);
        listingActivity.put("inactiveListings", inactiveListings);
        listingActivity.put("soldListings", soldListings);

        Map<String, Object> salesActivity = new HashMap<>();
        salesActivity.put("totalSales", totalSales);
        salesActivity.put("regularSales", regularSales);
        salesActivity.put("bidSales", bidSales);
        salesActivity.put("itemsSold", soldItems.size() + acceptedAndPaidBids.size());

        Map<String, Object> bidActivity = new HashMap<>();
        bidActivity.put("totalBidsReceived", totalBidsReceived);
        bidActivity.put("activeBidsReceived", activeBidsReceived);

        // Add to main seller stats
        sellerStats.put("listingActivity", listingActivity);
        sellerStats.put("salesActivity", salesActivity);
        sellerStats.put("bidActivity", bidActivity);

        return sellerStats;
    }
}