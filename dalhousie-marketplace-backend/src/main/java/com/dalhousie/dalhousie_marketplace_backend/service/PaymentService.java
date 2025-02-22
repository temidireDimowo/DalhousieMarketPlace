package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.Order;
import com.dalhousie.dalhousie_marketplace_backend.model.OrderStatus;
import com.dalhousie.dalhousie_marketplace_backend.model.Payment;
import com.dalhousie.dalhousie_marketplace_backend.repository.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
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

@Service
public class PaymentService {
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderService orderService;

    public String createCheckoutSession(Order order) throws StripeException {
        try {
            logger.info("Creating checkout session for order ID: {} with total price: {}",
                    order.getOrderId(), order.getTotalPrice());

            if (stripeApiKey == null || stripeApiKey.isEmpty()) {
                throw new RuntimeException("Stripe API key is not configured");
            }

            Stripe.apiKey = stripeApiKey;

            long amountInCents = order.getTotalPrice().multiply(new BigDecimal("100")).longValue();

            // Create a PaymentIntent first
            PaymentIntent paymentIntent = PaymentIntent.create(
                    new HashMap<String, Object>() {{
                        put("amount", amountInCents);
                        put("currency", "cad");
                        put("description", "Order #" + order.getOrderId());
                        put("automatic_payment_methods", new HashMap<String, Object>() {{
                            put("enabled", true);
                        }});
                    }}
            );

            // Now create the session with the PaymentIntent
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl("http://localhost:3000/payment/success?session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl("http://localhost:3000/payment/cancel")
                    .setPaymentIntentData(
                            SessionCreateParams.PaymentIntentData.builder()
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

            // Create and save payment record with the PaymentIntent ID
            Payment payment = new Payment();
            payment.setOrderId(order.getOrderId());
            payment.setAmount(order.getTotalPrice());
            payment.setCurrency("CAD");
            payment.setPaymentMethod(Payment.PaymentMethod.STRIPE);
            payment.setPaymentStatus(Payment.PaymentStatus.PENDING);
            payment.setStripePaymentIntentId(paymentIntent.getId());  // Use the PaymentIntent ID directly
            payment.setCreatedAt(LocalDateTime.now());

            logger.info("Saving payment record with payment intent ID: {}", paymentIntent.getId());
            paymentRepository.save(payment);

            return session.getUrl();

        } catch (Exception e) {
            logger.error("Error creating payment session: ", e);
            throw new RuntimeException("Error creating payment session: " + e.getMessage());
        }
    }

    @Transactional
    public void handleSuccessfulPayment(PaymentIntent paymentIntent) {
        try {
            logger.info("Processing successful payment with intent ID: {}", paymentIntent.getId());

            // Try to find the payment record
            Payment payment = PaymentRepository.findByStripePaymentIntentId(paymentIntent.getId())
                    .orElseThrow(() -> {
                        logger.error("Payment not found for PaymentIntent: {}", paymentIntent.getId());
                        return new RuntimeException("Payment not found for PaymentIntent: " + paymentIntent.getId());
                    });

            logger.info("Found payment record for order: {}", payment.getOrderId());

            // Update payment status
            payment.setPaymentStatus(Payment.PaymentStatus.COMPLETED);
            payment.setUpdatedAt(LocalDateTime.now());

            // Set transaction ID from charge
            if (paymentIntent.getLatestCharge() != null) {
                payment.setTransactionId(paymentIntent.getLatestCharge());
                logger.info("Updated transaction ID: {}", paymentIntent.getLatestCharge());
            }

            // Save the updated payment
            payment = paymentRepository.save(payment);
            logger.info("Saved updated payment status: {}", payment.getPaymentStatus());

            // Update order status
            Order order = orderService.getOrderById(payment.getOrderId());
            order.setOrderStatus(OrderStatus.COMPLETED);
            orderService.updateOrder(order);
            logger.info("Updated order status to COMPLETED for order: {}", order.getOrderId());

            logger.info("Successfully processed payment for order: {}", payment.getOrderId());
        } catch (Exception e) {
            logger.error("Error processing successful payment: {}", e.getMessage(), e);
            throw new RuntimeException("Error processing payment: " + e.getMessage());
        }
    }

    @Transactional
    public void handleFailedPayment(PaymentIntent paymentIntent) {
        try {
            logger.info("Processing failed payment with intent ID: {}", paymentIntent.getId());

            Payment payment = PaymentRepository.findByStripePaymentIntentId(paymentIntent.getId())
                    .orElseThrow(() -> {
                        logger.error("Payment not found for PaymentIntent: {}", paymentIntent.getId());
                        return new RuntimeException("Payment not found for PaymentIntent: " + paymentIntent.getId());
                    });

            payment.setPaymentStatus(Payment.PaymentStatus.FAILED);
            payment.setUpdatedAt(LocalDateTime.now());
            payment.setFailureReason(paymentIntent.getLastPaymentError() != null ?
                    paymentIntent.getLastPaymentError().getMessage() : "Unknown error");

            paymentRepository.save(payment);

            Order order = orderService.getOrderById(payment.getOrderId());
            order.setOrderStatus(OrderStatus.CANCELLED);
            orderService.updateOrder(order);

            logger.info("Processed failed payment for order: {}", payment.getOrderId());
        } catch (Exception e) {
            logger.error("Error processing failed payment: ", e);
            throw new RuntimeException("Error processing failed payment: " + e.getMessage());
        }
    }

}