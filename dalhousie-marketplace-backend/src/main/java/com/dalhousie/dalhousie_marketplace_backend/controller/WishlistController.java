package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.model.Wishlist;
import com.dalhousie.dalhousie_marketplace_backend.service.WishlistService;
import com.dalhousie.dalhousie_marketplace_backend.util.JwtAuthUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final JwtAuthUtils jwtAuthUtils;

    public WishlistController(WishlistService wishlistService, JwtAuthUtils jwtAuthUtils) {
        this.wishlistService = wishlistService;
        this.jwtAuthUtils = jwtAuthUtils;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Wishlist> getWishlist(
            @PathVariable Long userId,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7); // Remove "Bearer " prefix
        jwtAuthUtils.validateUserAccess(token, userId);
        return ResponseEntity.ok(wishlistService.getWishlistByUserId(userId));
    }

    @PostMapping("/{userId}/add/{listingId}")
    public ResponseEntity<Wishlist> addItemToWishlist(
            @PathVariable Long userId,
            @PathVariable Long listingId,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        jwtAuthUtils.validateUserAccess(token, userId);
        return ResponseEntity.ok(wishlistService.addItemToWishlist(userId, listingId));
    }

    @DeleteMapping("/{userId}/items/{listingId}")
    public ResponseEntity<Wishlist> removeWishlistItem(
            @PathVariable Long userId,
            @PathVariable Long listingId,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        jwtAuthUtils.validateUserAccess(token, userId);
        return ResponseEntity.ok(wishlistService.removeWishlistItem(userId, listingId));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> clearWishlist(
            @PathVariable Long userId,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        jwtAuthUtils.validateUserAccess(token, userId);
        Wishlist wishlist = wishlistService.getWishlistByUserId(userId);
        wishlistService.clearWishlist(wishlist.getWishlistId());
        return ResponseEntity.noContent().build();
    }
}