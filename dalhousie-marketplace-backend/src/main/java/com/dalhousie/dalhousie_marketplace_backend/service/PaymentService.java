package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.*;
import com.dalhousie.dalhousie_marketplace_backend.repository.PaymentRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.BidRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Optional;

@Service
public class PaymentService {
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${app.base-url}")
    private String appBaseUrl;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private NotificationService notificationService;

    /**
     * Creates a checkout session for an order using Stripe.
     *
     * @param order The order to create a checkout session for
     * @return The URL of the checkout session
     * @throws StripeException If there's an error creating the session
     */
    public String createCheckoutSession(Order order) throws StripeException {
        try {
            logger.info("Creating checkout session for order ID: {} with total price: {}",
                    order.getOrderId(), order.getTotalPrice());

            if (stripeApiKey == null || stripeApiKey.isEmpty()) {
                throw new RuntimeException("Stripe API key is not configured");
            }

            Stripe.apiKey = stripeApiKey;

            long amountInCents = order.getTotalPrice().multiply(new BigDecimal("100")).longValue();

            // Create the checkout session with properly configured PaymentIntentData
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl(appBaseUrl+"/payment/success?session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl(appBaseUrl+"/payment/cancel")
                    .setClientReferenceId(order.getOrderId().toString())  // Add order ID as client reference
                    .setPaymentIntentData(
                            SessionCreateParams.PaymentIntentData.builder()
                                    .setDescription("Order #" + order.getOrderId())  // Add order ID in description
                                    .putMetadata("orderId", order.getOrderId().toString())  // Add order ID in metadata
                                    .setSetupFutureUsage(SessionCreateParams.PaymentIntentData.SetupFutureUsage.OFF_SESSION)
                                    .build()
                    )
                    .addLineItem(SessionCreateParams.LineItem.builder()
                            .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                    .setCurrency("cad")
                                    .setUnitAmount(amountInCents)
                                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                            .setName("Order #" + order.getOrderId())
                                            .build())
                                    .build())
                            .setQuantity(1L)
                            .build())
                    .build();

            Session session = Session.create(params);

            // Use the payment intent that gets created with the session
            String paymentIntentId = session.getPaymentIntent();
            if (paymentIntentId != null) {
                try {
                    // Retrieve the payment intent to get its details
                    PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);

                    // Create or update payment record
                    createOrUpdatePaymentFromIntent(paymentIntent, order.getOrderId());
                    logger.info("Payment record created/updated for order {} and payment intent {}",
                            order.getOrderId(), paymentIntentId);
                } catch (Exception e) {
                    logger.error("Error creating/updating payment record: {}", e.getMessage(), e);
                    // We'll still continue since the session was created and the payment record
                    // might be created through the webhook
                }
            } else {
                logger.warn("No payment intent ID returned from session creation");
            }

            logger.info("Successfully created checkout session for order: {}", order.getOrderId());
            return session.getUrl();

        } catch (Exception e) {
            logger.error("Error creating payment session: ", e);
            throw new RuntimeException("Error creating payment session: " + e.getMessage());
        }
    }

    /**
     * Handles updates to a charge.
     *
     * @param charge The Stripe charge to process
     */
    @Transactional
    public void handleChargeUpdate(Charge charge) {
        try {
            logger.info("Processing charge update with ID: {}", charge.getId());

            // Find payment by payment intent ID
            String paymentIntentId = charge.getPaymentIntent();
            if (paymentIntentId == null) {
                logger.warn("Charge has no associated payment intent ID: {}", charge.getId());
                return;
            }

            Optional<Payment> paymentOpt = paymentRepository.findByStripePaymentIntentId(paymentIntentId);

            if (paymentOpt.isPresent()) {
                Payment payment = paymentOpt.get();
                boolean updated = false;

                // Update receipt URL if it exists in the charge
                String receiptUrl = charge.getReceiptUrl();
                if (receiptUrl != null && (payment.getReceiptUrl() == null || !payment.getReceiptUrl().equals(receiptUrl))) {
                    logger.info("Updating receipt URL for payment: {}", payment.getId());
                    payment.setReceiptUrl(receiptUrl);
                    updated = true;
                }

                // Update transaction ID if not already set
                if (payment.getTransactionId() == null && charge.getId() != null) {
                    payment.setTransactionId(charge.getId());
                    updated = true;
                }

                // Update payment status based on charge status
                if ("succeeded".equals(charge.getStatus()) && payment.getPaymentStatus() != Payment.PaymentStatus.COMPLETED) {
                    payment.setPaymentStatus(Payment.PaymentStatus.COMPLETED);
                    payment.setUpdatedAt(LocalDateTime.now());

                    Order order = orderService.getOrderById(payment.getOrderId());
                    order.setOrderStatus(OrderStatus.COMPLETED);
                    orderService.updateOrder(order);

                    // Update inventory
                    updateListingInventory(order);

                    // Check if this is a bid payment and update accordingly
                    bidRepository.findByOrderId(payment.getOrderId())
                            .ifPresent(bid -> {
                                handleBidPaymentCompletion(payment.getOrderId());
                            });

                    logger.info("Updated payment status to COMPLETED for payment: {}", payment.getId());
                    updated = true;
                }

                if (updated) {
                    paymentRepository.save(payment);
                    logger.info("Saved updated payment: {}", payment.getId());
                }
            } else {
                logger.warn("No payment found for payment intent: {}", paymentIntentId);
            }
        } catch (Exception e) {
            logger.error("Error processing charge update: {}", e.getMessage(), e);
            throw new RuntimeException("Error processing charge update: " + e.getMessage());
        }
    }

    /**
     * Handles a successful payment.
     * Updates payment status, order status, and inventory.
     *
     * @param paymentIntent The Stripe payment intent
     */
    @Transactional
    public void handleSuccessfulPayment(PaymentIntent paymentIntent) {
        try {
            logger.info("Processing successful payment with intent ID: {}", paymentIntent.getId());

            Optional<Payment> paymentOpt = paymentRepository.findByStripePaymentIntentId(paymentIntent.getId());

            if (paymentOpt.isPresent()) {
                Payment payment = paymentOpt.get();
                logger.info("Found payment record for order: {}", payment.getOrderId());

                // Only update if not already completed
                if (payment.getPaymentStatus() != Payment.PaymentStatus.COMPLETED) {
                    payment.setPaymentStatus(Payment.PaymentStatus.COMPLETED);
                    payment.setUpdatedAt(LocalDateTime.now());

                    String chargeId = paymentIntent.getLatestCharge();
                    if (chargeId != null) {
                        payment.setTransactionId(chargeId);
                        logger.info("Updated transaction ID: {}", chargeId);

                        // Retrieve the charge to get the receipt URL
                        try {
                            Stripe.apiKey = stripeApiKey;
                            Charge charge = Charge.retrieve(chargeId);
                            if (charge.getReceiptUrl() != null) {
                                payment.setReceiptUrl(charge.getReceiptUrl());
                                logger.info("Updated receipt URL: {}", charge.getReceiptUrl());
                            }
                        } catch (Exception e) {
                            logger.warn("Could not retrieve charge for receipt URL: {}", e.getMessage());
                        }
                    }

                    paymentRepository.save(payment);
                    logger.info("Saved updated payment status: {}", payment.getPaymentStatus());

                    Order order = orderService.getOrderById(payment.getOrderId());
                    order.setOrderStatus(OrderStatus.COMPLETED);
                    orderService.updateOrder(order);

                    // Update the listing inventory
                    updateListingInventory(order);

                    // Check if this is a bid payment and update bid and listing statuses
                    bidRepository.findByOrderId(payment.getOrderId())
                            .ifPresent(bid -> {
                                handleBidPaymentCompletion(payment.getOrderId());
                            });

                    logger.info("Updated order status to COMPLETED for order: {}", order.getOrderId());
                } else {
                    logger.info("Payment already marked as completed. Skipping update.");
                }
            } else {
                logger.error("Payment not found for PaymentIntent: {}", paymentIntent.getId());

                // Extract order ID from description
                String description = paymentIntent.getDescription();
                Long orderId = null;

                if (description != null && description.startsWith("Order #")) {
                    try {
                        orderId = Long.parseLong(description.substring("Order #".length()));
                        logger.info("Extracted order ID from description: {}", orderId);
                    } catch (NumberFormatException e) {
                        logger.error("Failed to parse order ID from description: {}", description);
                    }
                }

                // If we couldn't extract an order ID, we can't create a payment record
                if (orderId == null) {
                    logger.error("Cannot create fallback payment: Unable to determine order ID from description: {}", description);
                    return; // Exit early since we can't proceed without an order ID
                }

                logger.info("Creating fallback payment for intent ID: {} with order ID: {}", paymentIntent.getId(), orderId);

                // Create a final copy of orderId for use in lambda
                final Long finalOrderId = orderId;

                Payment fallbackPayment = new Payment();
                fallbackPayment.setStripePaymentIntentId(paymentIntent.getId());
                fallbackPayment.setPaymentStatus(Payment.PaymentStatus.COMPLETED);
                fallbackPayment.setOrderId(finalOrderId); // Using the final copy
                fallbackPayment.setPaymentMethod(Payment.PaymentMethod.STRIPE);
                fallbackPayment.setCurrency("CAD");
                fallbackPayment.setAmount(BigDecimal.valueOf(paymentIntent.getAmount()).divide(BigDecimal.valueOf(100)));
                fallbackPayment.setCreatedAt(LocalDateTime.now());
                fallbackPayment.setUpdatedAt(LocalDateTime.now());

                // Try to get receipt URL from the charge
                if (paymentIntent.getLatestCharge() != null) {
                    fallbackPayment.setTransactionId(paymentIntent.getLatestCharge());

                    try {
                        Stripe.apiKey = stripeApiKey;
                        Charge charge = Charge.retrieve(paymentIntent.getLatestCharge());
                        if (charge.getReceiptUrl() != null) {
                            fallbackPayment.setReceiptUrl(charge.getReceiptUrl());
                            logger.info("Set receipt URL for fallback payment: {}", charge.getReceiptUrl());
                        }
                    } catch (Exception e) {
                        logger.warn("Could not retrieve charge for receipt URL: {}", e.getMessage());
                    }
                }

                paymentRepository.save(fallbackPayment);

                // Update order status if we have an order ID
                try {
                    Order order = orderService.getOrderById(finalOrderId);
                    order.setOrderStatus(OrderStatus.COMPLETED);
                    orderService.updateOrder(order);

                    // Update the listing inventory
                    updateListingInventory(order);

                    // Check if this is a bid payment and update accordingly
                    bidRepository.findByOrderId(finalOrderId)
                            .ifPresent(bid -> {
                                handleBidPaymentCompletion(finalOrderId);
                            });

                    logger.info("Updated order status to COMPLETED for order: {}", finalOrderId);
                } catch (Exception e) {
                    logger.error("Error updating order status: {}", e.getMessage(), e);
                }

                logger.info("Created fallback payment record");
            }
        } catch (Exception e) {
            logger.error("Error processing successful payment: {}", e.getMessage(), e);
            throw new RuntimeException("Error processing payment: " + e.getMessage());
        }
    }

    /**
     * Handles a failed payment.
     * Updates payment status and order status.
     *
     * @param paymentIntent The Stripe payment intent
     */
    @Transactional
    public void handleFailedPayment(PaymentIntent paymentIntent) {
        try {
            logger.info("Processing failed payment with intent ID: {}", paymentIntent.getId());

            Optional<Payment> paymentOpt = paymentRepository.findByStripePaymentIntentId(paymentIntent.getId());

            if (paymentOpt.isPresent()) {
                Payment payment = paymentOpt.get();

                // Only update if not already marked as failed
                if (payment.getPaymentStatus() != Payment.PaymentStatus.FAILED) {
                    payment.setPaymentStatus(Payment.PaymentStatus.FAILED);
                    payment.setUpdatedAt(LocalDateTime.now());
                    payment.setFailureReason(paymentIntent.getLastPaymentError() != null ?
                            paymentIntent.getLastPaymentError().getMessage() : "Unknown error");

                    paymentRepository.save(payment);

                    Order order = orderService.getOrderById(payment.getOrderId());
                    order.setOrderStatus(OrderStatus.CANCELLED);
                    orderService.updateOrder(order);

                    // For failed bid payments, we need to revert the listing status
                    bidRepository.findByOrderId(payment.getOrderId())
                            .ifPresent(bid -> {
                                handleBidPaymentFailure(payment.getOrderId());
                            });

                    logger.info("Processed failed payment for order: {}", payment.getOrderId());
                } else {
                    logger.info("Payment already marked as failed. Skipping update.");
                }
            } else {
                logger.error("Payment not found for PaymentIntent: {}", paymentIntent.getId());

                // Extract order ID from description
                String description = paymentIntent.getDescription();
                Long orderId = null;

                if (description != null && description.startsWith("Order #")) {
                    try {
                        orderId = Long.parseLong(description.substring("Order #".length()));
                        logger.info("Extracted order ID from description: {}", orderId);
                    } catch (NumberFormatException e) {
                        logger.error("Failed to parse order ID from description: {}", description);
                    }
                }

                // If we couldn't extract an order ID, we can't create a payment record
                if (orderId == null) {
                    logger.error("Cannot create failed payment record: Unable to determine order ID from description: {}", description);
                    return; // Exit early since we can't proceed without an order ID
                }

                // Create a final copy of orderId for use in lambda
                final Long finalOrderId = orderId;

                // Create a new payment record with failed status
                Payment newPayment = new Payment();
                newPayment.setStripePaymentIntentId(paymentIntent.getId());
                newPayment.setPaymentStatus(Payment.PaymentStatus.FAILED);
                newPayment.setOrderId(finalOrderId); // Using the final copy
                newPayment.setPaymentMethod(Payment.PaymentMethod.STRIPE);
                newPayment.setCurrency("CAD");
                newPayment.setAmount(BigDecimal.valueOf(paymentIntent.getAmount()).divide(BigDecimal.valueOf(100)));
                newPayment.setCreatedAt(LocalDateTime.now());
                newPayment.setUpdatedAt(LocalDateTime.now());
                newPayment.setFailureReason(paymentIntent.getLastPaymentError() != null ?
                        paymentIntent.getLastPaymentError().getMessage() : "Unknown error");

                paymentRepository.save(newPayment);

                // Update order status
                try {
                    Order order = orderService.getOrderById(finalOrderId);
                    order.setOrderStatus(OrderStatus.CANCELLED);
                    orderService.updateOrder(order);

                    // For failed bid payments, we need to revert the listing status
                    bidRepository.findByOrderId(finalOrderId)
                            .ifPresent(bid -> {
                                handleBidPaymentFailure(finalOrderId);
                            });

                    logger.info("Updated order status to CANCELLED for order: {}", finalOrderId);
                } catch (Exception e) {
                    logger.error("Error updating order status: {}", e.getMessage(), e);
                }

                logger.info("Created new payment record with failed status for order ID: {}", finalOrderId);
            }
        } catch (Exception e) {
            logger.error("Error processing failed payment: ", e);
            throw new RuntimeException("Error processing failed payment: " + e.getMessage());
        }
    }

    /**
     * Creates or updates a payment record based on the payment intent.
     * This can be called from the webhook to ensure the payment record exists.
     *
     * @param paymentIntent The Stripe payment intent
     * @param orderId The order ID
     * @return The created or updated payment
     */
    @Transactional
    public Payment createOrUpdatePaymentFromIntent(PaymentIntent paymentIntent, Long orderId) {
        try {
            logger.info("Creating or updating payment record for payment intent ID: {}", paymentIntent.getId());

            // First check if there's already a record for this payment intent
            Optional<Payment> existingByIntentId = paymentRepository.findByStripePaymentIntentId(paymentIntent.getId());

            // Then check if there's a record for this order
            Optional<Payment> existingByOrderId = paymentRepository.findByOrderId(orderId);

            if (existingByIntentId.isPresent()) {
                // If we found a record by the payment intent ID, make sure it has the order ID
                Payment payment = existingByIntentId.get();
                boolean updated = false;

                if (payment.getOrderId() == null) {
                    payment.setOrderId(orderId);
                    updated = true;
                    logger.info("Updated order ID for existing payment record with payment intent ID: {}",
                            paymentIntent.getId());
                }

                // If there's a charge, try to update the receipt URL
                if (paymentIntent.getLatestCharge() != null && (payment.getReceiptUrl() == null || payment.getReceiptUrl().isEmpty())) {
                    try {
                        Stripe.apiKey = stripeApiKey;
                        Charge charge = Charge.retrieve(paymentIntent.getLatestCharge());
                        if (charge.getReceiptUrl() != null) {
                            payment.setReceiptUrl(charge.getReceiptUrl());
                            updated = true;
                            logger.info("Updated receipt URL from charge: {}", charge.getReceiptUrl());
                        }
                    } catch (Exception e) {
                        logger.warn("Could not retrieve charge for receipt URL: {}", e.getMessage());
                    }
                }

                payment.setUpdatedAt(LocalDateTime.now());
                return paymentRepository.save(payment);
            } else if (existingByOrderId.isPresent()) {
                // If we found a record by order ID but with a different payment intent ID,
                // update it to use the new payment intent ID
                Payment payment = existingByOrderId.get();
                logger.info("Updating payment record for order ID: {} from intent ID: {} to: {}",
                        orderId, payment.getStripePaymentIntentId(), paymentIntent.getId());
                payment.setStripePaymentIntentId(paymentIntent.getId());

                // If there's a charge, try to update the receipt URL
                if (paymentIntent.getLatestCharge() != null && (payment.getReceiptUrl() == null || payment.getReceiptUrl().isEmpty())) {
                    try {
                        Stripe.apiKey = stripeApiKey;
                        Charge charge = Charge.retrieve(paymentIntent.getLatestCharge());
                        if (charge.getReceiptUrl() != null) {
                            payment.setReceiptUrl(charge.getReceiptUrl());
                            logger.info("Updated receipt URL from charge: {}", charge.getReceiptUrl());
                        }
                    } catch (Exception e) {
                        logger.warn("Could not retrieve charge for receipt URL: {}", e.getMessage());
                    }
                }

                payment.setUpdatedAt(LocalDateTime.now());
                return paymentRepository.save(payment);
            } else {
                // If no record exists, create a new one
                Payment newPayment = new Payment();
                newPayment.setStripePaymentIntentId(paymentIntent.getId());
                newPayment.setPaymentStatus(Payment.PaymentStatus.PENDING);
                newPayment.setOrderId(orderId);
                newPayment.setPaymentMethod(Payment.PaymentMethod.STRIPE);
                newPayment.setCurrency("CAD");
                newPayment.setAmount(BigDecimal.valueOf(paymentIntent.getAmount()).divide(BigDecimal.valueOf(100)));
                newPayment.setCreatedAt(LocalDateTime.now());
                newPayment.setUpdatedAt(LocalDateTime.now());

                // If there's a charge, try to get the receipt URL
                if (paymentIntent.getLatestCharge() != null) {
                    try {
                        Stripe.apiKey = stripeApiKey;
                        Charge charge = Charge.retrieve(paymentIntent.getLatestCharge());
                        if (charge.getReceiptUrl() != null) {
                            newPayment.setReceiptUrl(charge.getReceiptUrl());
                            logger.info("Set receipt URL for new payment: {}", charge.getReceiptUrl());
                        }
                    } catch (Exception e) {
                        logger.warn("Could not retrieve charge for receipt URL: {}", e.getMessage());
                    }
                }

                logger.info("Created new payment record for order ID: {} with payment intent ID: {}",
                        orderId, paymentIntent.getId());
                return paymentRepository.save(newPayment);
            }
        } catch (Exception e) {
            logger.error("Error creating/updating payment record: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating/updating payment record: " + e.getMessage());
        }
    }

    /**
     * Updates the listing inventory after a successful payment.
     * Reduces the stock quantity and marks listings as SOLD when stock reaches zero.
     *
     * @param order The order containing items to update inventory for
     */
    private void updateListingInventory(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            logger.info("No items to update inventory for order ID: {}", order.getOrderId());
            return;
        }

        logger.info("Updating inventory for order ID: {}", order.getOrderId());

        for (OrderItem orderItem : order.getItems()) {
            Listing listing = orderItem.getListing();
            if (listing != null) {
                // Check if this is a bid-related purchase
                Optional<Bid> bidOpt = bidRepository.findByOrderId(order.getOrderId());
                if (bidOpt.isPresent()) {
                    // For bid items, the listing status is updated in handleBidPaymentCompletion
                    continue;
                }

                // Calculate new stock quantity
                int newQuantity = listing.getQuantity() - orderItem.getQuantity();
                listing.setQuantity(Math.max(newQuantity, 0)); // Ensure we don't go below 0

                // If no more stock, mark the listing as sold
                if (listing.getQuantity() <= 0) {
                    listing.setStatus(Listing.ListingStatus.SOLD);
                    logger.info("Listing ID: {} is now SOLD (out of stock)", listing.getId());
                }

                // Save the updated listing
                listingRepository.save(listing);
                logger.info("Updated inventory for listing ID: {}, new quantity: {}",
                        listing.getId(), listing.getQuantity());
            }
        }
    }

    /**
     * Handles the completion of a successful bid payment.
     * Updates the bid status to PAID and listing status to SOLD.
     *
     * @param orderId The ID of the order associated with the paid bid
     */
    @Transactional
    public void handleBidPaymentCompletion(Long orderId) {
        try {
            // Get the order
            Order order = orderService.getOrderById(orderId);

            // Find the bid associated with this order
            Optional<Bid> bidOpt = bidRepository.findByOrderId(orderId);

            if (bidOpt.isPresent()) {
                Bid bid = bidOpt.get();
                Listing listing = bid.getListing();

                // Update bid status to PAID
                bid.setStatus(BidStatus.PAID);
                bidRepository.save(bid);

                // Now we can mark the listing as SOLD
                listing.setStatus(Listing.ListingStatus.SOLD);
                listingRepository.save(listing);

                // Notify both the buyer and seller
                notificationService.sendNotification(
                        bid.getBuyer(),
                        NotificationType.BID,
                        "Your payment for " + listing.getTitle() + " has been completed."
                );

                notificationService.sendNotification(
                        listing.getSeller(),
                        NotificationType.BID,
                        "Payment received for your listing: " + listing.getTitle()
                );

                logger.info("Bid payment completed: Bid ID: {}, Order ID: {}, Listing ID: {}",
                        bid.getId(), orderId, listing.getId());
            }
        } catch (Exception e) {
            logger.error("Error handling bid payment completion: ", e);
            throw new RuntimeException("Failed to process bid payment: " + e.getMessage());
        }
    }

    /**
     * Handles the failure of a bid payment.
     * Reverts the listing status to ACTIVE so other bids can be accepted.
     *
     * @param orderId The ID of the order associated with the failed bid payment
     */
    @Transactional
    public void handleBidPaymentFailure(Long orderId) {
        try {
            // Find the bid associated with this order
            Optional<Bid> bidOpt = bidRepository.findByOrderId(orderId);

            if (bidOpt.isPresent()) {
                Bid bid = bidOpt.get();
                Listing listing = bid.getListing();

                // Keep bid status as ACCEPTED but revert listing to ACTIVE
                listing.setStatus(Listing.ListingStatus.ACTIVE);
                listingRepository.save(listing);

                // Notify both the buyer and seller
                notificationService.sendNotification(
                        bid.getBuyer(),
                        NotificationType.BID,
                        "Your payment for " + listing.getTitle() + " has failed. Please try again."
                );

                notificationService.sendNotification(
                        listing.getSeller(),
                        NotificationType.BID,
                        "Payment failed for your listing: " + listing.getTitle() + ". The item is now available again."
                );

                logger.info("Bid payment failed: Bid ID: {}, Order ID: {}, Listing ID: {}",
                        bid.getId(), orderId, listing.getId());
            }
        } catch (Exception e) {
            logger.error("Error handling bid payment failure: ", e);
            throw new RuntimeException("Failed to process bid payment failure: " + e.getMessage());
        }
    }
}