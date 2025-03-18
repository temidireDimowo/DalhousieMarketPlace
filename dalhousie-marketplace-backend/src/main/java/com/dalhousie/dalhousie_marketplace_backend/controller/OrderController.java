package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.model.Order;
import com.dalhousie.dalhousie_marketplace_backend.service.OrderService;
import com.dalhousie.dalhousie_marketplace_backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.dalhousie.dalhousie_marketplace_backend.repository.OrderRepository;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private JwtUtil jwtUtil;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderById(@PathVariable Long orderId) {
        try {
            Order order = orderService.getOrderById(orderId);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body("Order not found for ID: " + orderId);
        }
    }

    @PostMapping("/cart/{userId}")
    public ResponseEntity<Order> convertCartToOrder(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.createOrderFromCart(userId));
    }

    @GetMapping("/{orderId}/items")
    public ResponseEntity<?> getOrderItemsByOrderId(
            @PathVariable Long orderId,
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Get the order with items - using the autowired instance
            Order order = orderRepository.findOrderWithItems(orderId);

            if (order == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Order not found"));
            }

            // Extract token and validate user access
            String token = authHeader.substring(7); // Remove "Bearer " prefix
            Long tokenUserId = jwtUtil.getUserIdFromUsername(jwtUtil.extractUsername(token));

            // Check if the user making the request is the owner of the order
            if (!order.getUserId().equals(tokenUserId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "You don't have permission to access this order"));
            }

            // If we reach here, the user is authorized to see the order items
            return ResponseEntity.ok(order.getItems());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error retrieving order items: " + e.getMessage()));
        }
    }
}