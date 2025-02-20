package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.model.Cart;
import com.dalhousie.dalhousie_marketplace_backend.service.CartService;
import com.dalhousie.dalhousie_marketplace_backend.util.JwtAuthUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final JwtAuthUtils jwtAuthUtils;

    public CartController(CartService cartService, JwtAuthUtils jwtAuthUtils) {
        this.cartService = cartService;
        this.jwtAuthUtils = jwtAuthUtils;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Cart> getCart(
            @PathVariable Long userId,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7); // Remove "Bearer " prefix
        jwtAuthUtils.validateUserAccess(token, userId);
        return ResponseEntity.ok(cartService.getCartByUserId(userId));
    }

    @PostMapping("/{userId}/add/{listingId}")
    public ResponseEntity<Cart> addItemToCart(
            @PathVariable Long userId,
            @PathVariable Long listingId,
            @RequestParam int quantity,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        jwtAuthUtils.validateUserAccess(token, userId);
        return ResponseEntity.ok(cartService.addItemToCart(userId, listingId, quantity));
    }

    @PutMapping("/{userId}/items/{listingId}")
    public ResponseEntity<Cart> updateCartItemQuantity(
            @PathVariable Long userId,
            @PathVariable Long listingId,
            @RequestParam int quantity,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        jwtAuthUtils.validateUserAccess(token, userId);
        return ResponseEntity.ok(cartService.updateCartItemQuantity(userId, listingId, quantity));
    }

    @DeleteMapping("/{userId}/items/{listingId}")
    public ResponseEntity<Cart> removeCartItem(
            @PathVariable Long userId,
            @PathVariable Long listingId,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        jwtAuthUtils.validateUserAccess(token, userId);
        return ResponseEntity.ok(cartService.removeCartItem(userId, listingId));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> clearCart(
            @PathVariable Long userId,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        jwtAuthUtils.validateUserAccess(token, userId);
        Cart cart = cartService.getCartByUserId(userId);
        cartService.clearCart(cart.getCartId());
        return ResponseEntity.noContent().build();
    }
}