package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.*;
import com.dalhousie.dalhousie_marketplace_backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class BidService {

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Creates a new bid on a listing.
     */
    @Transactional
    public Bid createBid(Long listingId, Long buyerId, Double proposedPrice, String additionalTerms) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        if (!listing.getBiddingAllowed()) {
            throw new RuntimeException("This listing does not allow bidding");
        }

        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (buyer.getUserId().equals(listing.getSeller().getUserId())) {
            throw new RuntimeException("You cannot bid on your own listing");
        }

        Double startingBid = listing.getStartingBid();
        if (startingBid != null && proposedPrice < startingBid) {
            String errorMsg = "Bid must be at least the starting price of $" + startingBid;
            throw new IllegalArgumentException(errorMsg);
        }

        Bid bid = new Bid();
        bid.setListing(listing);
        bid.setBuyer(buyer);
        bid.setProposedPrice(proposedPrice);
        bid.setAdditionalTerms(additionalTerms);
        bid.setStatus(BidStatus.PENDING);

        Bid savedBid = bidRepository.save(bid);

        String bidNotification = "New bid of $" + proposedPrice + " received for your listing: "
                + listing.getTitle();
        notificationService.sendNotification(listing.getSeller(), NotificationType.BID, bidNotification);

        String topic = "/topic/bids/" + listingId;
        messagingTemplate.convertAndSend(topic, savedBid);

        return savedBid;
    }

    /**
     * Updates the status of a bid (accept, reject, etc.).
     */
    @Transactional
    public Bid updateBidStatus(Long bidId, Long userId, BidStatus newStatus) {
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new RuntimeException("Bid not found"));

        if (!bid.getListing().getSeller().getUserId().equals(userId)) {
            throw new RuntimeException("Only the seller can update bid status");
        }

        bid.setStatus(newStatus);
        Bid updatedBid = bidRepository.save(bid);

        String message = switch (newStatus) {
            case ACCEPTED -> "Your bid of $" + bid.getProposedPrice() + " for " + bid.getListing().getTitle() + " was accepted!";
            case REJECTED -> "Your bid of $" + bid.getProposedPrice() + " for " + bid.getListing().getTitle() + " was rejected.";
            default -> "The status of your bid for " + bid.getListing().getTitle() + " has been updated to " + newStatus;
        };

        notificationService.sendNotification(bid.getBuyer(), NotificationType.BID, message);
        messagingTemplate.convertAndSend("/topic/bids/" + bid.getListing().getId(), updatedBid);

        return updatedBid;
    }

    /**
     * Accepts a single bid and automatically rejects all other bids for the same listing.
     * Also creates an order for the accepted bid.
     */
    @Transactional
    public Bid acceptSingleBid(Long bidId, Long sellerId) {
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new RuntimeException("Bid not found"));

        if (!bid.getListing().getSeller().getUserId().equals(sellerId)) {
            throw new RuntimeException("Only the seller can accept bids");
        }

        if (bid.getStatus() != BidStatus.PENDING && bid.getStatus() != BidStatus.COUNTERED) {
            throw new RuntimeException("Only pending or countered bids can be accepted");
        }

        Long listingId = bid.getListing().getId();
        bid.setStatus(BidStatus.ACCEPTED);
        Bid acceptedBid = bidRepository.save(bid);

        List<Bid> otherBids = new ArrayList<>();
        otherBids.addAll(bidRepository.findByListingIdAndStatus(listingId, BidStatus.PENDING));
        otherBids.addAll(bidRepository.findByListingIdAndStatus(listingId, BidStatus.COUNTERED));
        otherBids.removeIf(b -> b.getId().equals(bidId));

        String listingTitle = bid.getListing().getTitle();
        for (Bid other : otherBids) {
            other.setStatus(BidStatus.REJECTED);
            bidRepository.save(other);

            String rejectionMsg = "Your bid of $" + other.getProposedPrice()
                    + " for " + listingTitle + " was not selected.";
            notificationService.sendNotification(other.getBuyer(), NotificationType.BID, rejectionMsg);

            String topic = "/topic/bids/" + listingId;
            messagingTemplate.convertAndSend(topic, other);
        }

        Listing listing = bid.getListing();
        listing.setStatus(Listing.ListingStatus.INACTIVE);
        listingRepository.save(listing);

        Order order = new Order();
        order.setUserId(bid.getBuyer().getUserId());
        order.setTotalPrice(BigDecimal.valueOf(bid.getProposedPrice()));
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());
        Order savedOrder = orderRepository.save(order);

        OrderItem item = new OrderItem();
        item.setOrder(savedOrder);
        item.setListing(listing);
        item.setQuantity(1);
        item.setPrice(BigDecimal.valueOf(bid.getProposedPrice()));
        orderItemRepository.save(item);

        savedOrder.setItems(List.of(item));
        orderRepository.save(savedOrder);

        acceptedBid.setOrderId(savedOrder.getOrderId());
        bidRepository.save(acceptedBid);

        String buyerMsg = "Your bid has been accepted for " + listingTitle + ". Please proceed to payment.";
        String sellerMsg = "You've accepted a bid of $" + bid.getProposedPrice()
                + " for your listing: " + listingTitle;

        notificationService.sendNotification(bid.getBuyer(), NotificationType.BID, buyerMsg);
        notificationService.sendNotification(listing.getSeller(), NotificationType.BID, sellerMsg);

        String acceptTopic = "/topic/bids/" + listingId;
        messagingTemplate.convertAndSend(acceptTopic, acceptedBid);

        return acceptedBid;
    }

    /**
     * Gets all bids for a specific listing.
     */
    public List<Bid> getBidsByListing(Long listingId) {
        return bidRepository.findByListingId(listingId);
    }

    /**
     * Gets all bids made by a specific user.
     */
    public List<Bid> getBidsByUser(Long userId) {
        return bidRepository.findByBuyerId(userId);
    }

    /**
     * Gets bids for a listing with a specific status.
     */
    public List<Bid> getBidsByListingAndStatus(Long listingId, BidStatus status) {
        return bidRepository.findByListingIdAndStatus(listingId, status);
    }

    /**
     * Creates a counter offer to an existing bid.
     */
    @Transactional
    public Bid counterBid(Long originalBidId, Long sellerId, Double counterPrice, String counterTerms) {
        Bid originalBid = bidRepository.findById(originalBidId)
                .orElseThrow(() -> new RuntimeException("Original bid not found"));

        if (!originalBid.getListing().getSeller().getUserId().equals(sellerId)) {
            throw new RuntimeException("Only the seller can create counter offers");
        }

        originalBid.setStatus(BidStatus.COUNTERED);
        bidRepository.save(originalBid);

        Bid counterBid = new Bid();
        counterBid.setListing(originalBid.getListing());
        counterBid.setBuyer(originalBid.getBuyer());
        counterBid.setProposedPrice(counterPrice);
        counterBid.setAdditionalTerms(counterTerms);
        counterBid.setStatus(BidStatus.COUNTERED);

        Bid savedCounterBid = bidRepository.save(counterBid);

        String sellerUsername = originalBid.getListing().getSeller().getUsername();
        String listingTitle = originalBid.getListing().getTitle();
        String notificationMessage = sellerUsername + " has countered your bid with $" + counterPrice + " for " + listingTitle;

        notificationService.sendNotification(
                originalBid.getBuyer(),
                NotificationType.BID,
                notificationMessage
        );

        String topic = "/topic/bids/" + originalBid.getListing().getId();
        messagingTemplate.convertAndSend(topic, savedCounterBid);

        return savedCounterBid;
    }


    /**
     * Gets the count of active bids for a listing.
     */
    public int getActiveBidCount(Long listingId) {
        List<BidStatus> activeStatuses = Arrays.asList(BidStatus.PENDING, BidStatus.COUNTERED);
        return bidRepository.countByListingIdAndStatusIn(listingId, activeStatuses);
    }

    /**
     * Gets a bid by its ID.
     */
    public Bid getBidById(Long bidId) {
        return bidRepository.findById(bidId).orElse(null);
    }

    /**
     * Finalizes bidding on a listing by selecting the highest bid as the winner
     * and automatically creating an order for the winning bid.
     */
    @Transactional
    public Bid finalizeBidding(Long listingId, Long sellerId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        if (!listing.getSeller().getUserId().equals(sellerId)) {
            throw new RuntimeException("Only the seller can finalize bidding");
        }

        List<Bid> pendingBids = bidRepository
                .findByListingIdAndStatusOrderByProposedPriceDesc(listingId, BidStatus.PENDING);

        if (pendingBids.isEmpty()) {
            throw new RuntimeException("No pending bids to finalize");
        }

        Bid winningBid = pendingBids.get(0);
        winningBid.setStatus(BidStatus.ACCEPTED);
        bidRepository.save(winningBid);

        for (int i = 1; i < pendingBids.size(); i++) {
            Bid other = pendingBids.get(i);
            other.setStatus(BidStatus.REJECTED);
            bidRepository.save(other);

            String price = "$" + other.getProposedPrice();
            String listingTitle = listing.getTitle();
            String rejectionMsg = "Your bid of " + price + " for " + listingTitle
                    + " was not selected as the winning bid.";

            notificationService.sendNotification(
                    other.getBuyer(),
                    NotificationType.BID,
                    rejectionMsg
            );
        }

        listing.setStatus(Listing.ListingStatus.INACTIVE);
        listingRepository.save(listing);

        Order order = new Order();
        order.setUserId(winningBid.getBuyer().getUserId());
        order.setTotalPrice(BigDecimal.valueOf(winningBid.getProposedPrice()));
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());
        order = orderRepository.save(order);

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setListing(listing);
        item.setQuantity(1);
        item.setPrice(BigDecimal.valueOf(winningBid.getProposedPrice()));
        orderItemRepository.save(item);

        order.setItems(List.of(item));
        orderRepository.save(order);

        winningBid.setOrderId(order.getOrderId());
        bidRepository.save(winningBid);

        String listingTitle = listing.getTitle();
        String acceptedMsg = "Your bid has been accepted as the winner for "
                + listingTitle + ". Please proceed to payment.";

        notificationService.sendNotification(
                winningBid.getBuyer(),
                NotificationType.BID,
                acceptedMsg
        );

        return winningBid;
    }

}
