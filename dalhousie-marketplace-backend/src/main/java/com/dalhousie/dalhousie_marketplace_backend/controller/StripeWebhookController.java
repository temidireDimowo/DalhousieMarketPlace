package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.net.Webhook;
import com.dalhousie.dalhousie_marketplace_backend.service.PaymentService;

@RestController
public class StripeWebhookController {
    private static final Logger logger = LoggerFactory.getLogger(StripeWebhookController.class);

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        logger.info("Received Stripe webhook");

        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            logger.info("Webhook event type: {}", event.getType());
        } catch (SignatureVerificationException e) {
            logger.error("Invalid Stripe webhook signature: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Invalid signature");
        }

        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        if (!dataObjectDeserializer.getObject().isPresent()) {
            logger.error("Failed to deserialize Stripe event object");
            return ResponseEntity.badRequest().body("Failed to deserialize Stripe event");
        }

        StripeObject stripeObject = dataObjectDeserializer.getObject().get();
        logger.info("Processing Stripe object type: {}", stripeObject.getClass().getSimpleName());

        try {
            switch (event.getType()) {
                case "payment_intent.succeeded":
                    logger.info("Processing payment_intent.succeeded event");
                    PaymentIntent successfulPaymentIntent = (PaymentIntent) stripeObject;
                    logger.info("Payment Intent ID: {}", successfulPaymentIntent.getId());
                    paymentService.handleSuccessfulPayment(successfulPaymentIntent);
                    break;

                case "payment_intent.payment_failed":
                    logger.info("Processing payment_intent.payment_failed event");
                    PaymentIntent failedPaymentIntent = (PaymentIntent) stripeObject;
                    logger.info("Failed Payment Intent ID: {}", failedPaymentIntent.getId());
                    paymentService.handleFailedPayment(failedPaymentIntent);
                    break;

                case "charge.succeeded":
                    logger.info("Received charge.succeeded event");
                    // You might want to update additional charge-related information here
                    break;

                default:
                    logger.info("Unhandled event type: {}", event.getType());
                    return ResponseEntity.ok().body("Unhandled event type");
            }
        } catch (Exception e) {
            logger.error("Error processing webhook: {} for event type: {}", e.getMessage(), event.getType(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing webhook: " + e.getMessage());
        }

        return ResponseEntity.ok().body("Webhook processed successfully");
    }
}