package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.model.Order;
import com.dalhousie.dalhousie_marketplace_backend.model.Payment;
import com.dalhousie.dalhousie_marketplace_backend.service.OrderService;
import com.dalhousie.dalhousie_marketplace_backend.service.PaymentService;
import com.dalhousie.dalhousie_marketplace_backend.repository.PaymentRepository;
import com.stripe.exception.StripeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderService orderService;

    @PostMapping("/{orderId}/pay")
    public ResponseEntity<?> createCheckoutSession(@PathVariable Long orderId) {
        try {
            logger.info("Initiating payment process for order: {}", orderId);

            // Validate order exists
            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                logger.warn("Order not found: {}", orderId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Order not found: " + orderId));
            }

            // Validate order status
            if (order.getOrderStatus() == null) {
                logger.error("Invalid order status for order: {}", orderId);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Invalid order status"));
            }

            // Create Stripe checkout session
            String checkoutUrl = paymentService.createCheckoutSession(order);

            if (checkoutUrl == null || checkoutUrl.isEmpty()) {
                logger.error("Failed to generate checkout URL for order: {}", orderId);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("error", "Failed to generate checkout URL"));
            }

            Map<String, String> response = new HashMap<>();
            response.put("checkoutUrl", checkoutUrl);

            logger.info("Successfully created checkout session for order: {}", orderId);
            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            logger.error("Stripe error processing order {}: {}", orderId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Payment processing error: " + e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error processing order {}: {}", orderId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred: " + e.getMessage()));
        }
    }

    @GetMapping("/{orderId}/payment-status")
    public ResponseEntity<?> getPaymentStatus(@PathVariable Long orderId) {
        try {
            logger.info("Checking payment status for order: {}", orderId);

            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                logger.warn("Order not found: {}", orderId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Order not found"));
            }

            Map<String, String> response = new HashMap<>();
            response.put("orderStatus", order.getOrderStatus().toString());

            logger.info("Successfully retrieved payment status for order: {}", orderId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error checking payment status for order {}: {}", orderId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error checking payment status: " + e.getMessage()));
        }
    }

    @GetMapping("/api/payments/{paymentIntentId}/status")
    public ResponseEntity<?> getPaymentStatus(@PathVariable String paymentIntentId) {
        try {
            Payment payment = PaymentRepository.findByStripePaymentIntentId(paymentIntentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            Map<String, Object> response = new HashMap<>();
            response.put("paymentStatus", payment.getPaymentStatus());
            response.put("orderId", payment.getOrderId());
            response.put("amount", payment.getAmount());
            response.put("updatedAt", payment.getUpdatedAt());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}