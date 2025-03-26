package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.*;
import com.dalhousie.dalhousie_marketplace_backend.repository.BidRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.OrderItemRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.OrderRepository;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for handling bid-related payment operations.
 */
@Service
public class BidPaymentService {

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private NotificationService notificationService;

    /**
     * Converts an accepted bid to an order and creates a Stripe checkout session.
     *
     * @param bidId The ID of the accepted bid
     * @param buyerId The ID of the buyer
     * @return The Stripe checkout URL
     * @throws Exception If there's an error processing the bid payment
     */
    @Transactional
    public String createBidCheckoutSession(Long bidId, Long buyerId) throws Exception {
        // Find the bid
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new RuntimeException("Bid not found"));

        // Verify it's an accepted bid and belongs to this user
        if (bid.getStatus() != BidStatus.ACCEPTED) {
            throw new RuntimeException("Only accepted bids can be processed for payment");
        }

        if (!bid.getBuyer().getUserId().equals(buyerId)) {
            throw new RuntimeException("You can only pay for your own bids");
        }

        // Check if this bid already has an order
        if (bid.getOrderId() != null) {
            // Get existing order
            Order existingOrder = orderRepository.findById(bid.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Associated order not found"));

            // If the order is already in COMPLETED status, don't allow re-payment
            if (existingOrder.getOrderStatus() == OrderStatus.COMPLETED) {
                throw new RuntimeException("This bid has already been paid for");
            }

            // Use the existing order to create checkout
            return paymentService.createCheckoutSession(existingOrder);
        }

        // Create a new order for this bid
        Order order = new Order();
        order.setUserId(buyerId);
        order.setTotalPrice(BigDecimal.valueOf(bid.getProposedPrice()));
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());
        Order savedOrder = orderRepository.save(order);

        // Create the order item
        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(savedOrder);
        orderItem.setListing(bid.getListing());
        orderItem.setQuantity(1);
        orderItem.setPrice(BigDecimal.valueOf(bid.getProposedPrice()));
        orderItemRepository.save(orderItem);

        // Link the order items to the order
        List<OrderItem> items = new ArrayList<>();
        items.add(orderItem);
        savedOrder.setItems(items);
        orderRepository.save(savedOrder);

        // Update the bid with the order ID
        bid.setOrderId(savedOrder.getOrderId());
        bidRepository.save(bid);

        // Notify the seller about payment initiation
        notificationService.sendNotification(
                bid.getListing().getSeller(),
                NotificationType.BID,
                "Payment initiated for your listing: " + bid.getListing().getTitle()
        );

        // Create and return Stripe checkout session
        try {
            return paymentService.createCheckoutSession(savedOrder);
        } catch (StripeException e) {
            throw new RuntimeException("Error creating payment session: " + e.getMessage());
        }
    }
}