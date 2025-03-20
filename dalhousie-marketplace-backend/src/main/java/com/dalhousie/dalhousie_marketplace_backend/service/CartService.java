package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.Cart;
import com.dalhousie.dalhousie_marketplace_backend.model.CartItem;
import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.repository.CartRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ListingRepository listingRepository;

    public CartService(CartRepository cartRepository, ListingRepository listingRepository) {
        this.cartRepository = cartRepository;
        this.listingRepository = listingRepository;
    }

    public Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart newCart = new Cart(userId);
            return cartRepository.save(newCart);
        });
    }

    /**
     * Adds an item to the user's cart
     * Only active listings can be added to the cart
     *
     * @param userId User ID
     * @param listingId Listing ID
     * @param quantity Quantity to add
     * @return Updated cart
     * @throws RuntimeException If listing is not active or not found
     */
    public Cart addItemToCart(Long userId, Long listingId, int quantity) {
        Cart cart = getCartByUserId(userId);
        Optional<Listing> listingOpt = listingRepository.findById(listingId);

        if (listingOpt.isEmpty()) {
            throw new RuntimeException("Listing not found");
        }

        Listing listing = listingOpt.get();

        // Check if listing is active
        if (listing.getStatus() == Listing.ListingStatus.INACTIVE) {
            throw new RuntimeException("Cannot add inactive listing to cart");
        }

        if (listing.getStatus() == Listing.ListingStatus.SOLD) {
            throw new RuntimeException("Cannot add sold listing to cart");
        }

        // Check if there's enough quantity available
        if (listing.getQuantity() < quantity) {
            throw new RuntimeException("Not enough quantity available. Available: " + listing.getQuantity());
        }

        CartItem cartItem = new CartItem(cart, listing, quantity, BigDecimal.valueOf(listing.getPrice()));
        cart.addCartItem(cartItem);

        return cartRepository.save(cart);
    }

    public void clearCart(Long cartId) {
        cartRepository.deleteById(cartId);
    }

    public Cart updateCartItemQuantity(Long userId, Long listingId, int newQuantity) {
        Cart cart = getCartByUserId(userId);

        CartItem cartItemToUpdate = cart.getCartItems().stream()
                .filter(item -> item.getListing().getId().equals(listingId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        // Update the total price by removing the old price contribution
        BigDecimal oldPriceContribution = cartItemToUpdate.getPrice()
                .multiply(BigDecimal.valueOf(cartItemToUpdate.getQuantity()));
        cart.setTotalPrice(cart.getTotalPrice().subtract(oldPriceContribution));

        // Update quantity
        cartItemToUpdate.setQuantity(newQuantity);

        // Add new price contribution
        BigDecimal newPriceContribution = cartItemToUpdate.getPrice()
                .multiply(BigDecimal.valueOf(newQuantity));
        cart.setTotalPrice(cart.getTotalPrice().add(newPriceContribution));

        return cartRepository.save(cart);
    }

    public Cart removeCartItem(Long userId, Long listingId) {
        Cart cart = getCartByUserId(userId);

        CartItem cartItemToRemove = cart.getCartItems().stream()
                .filter(item -> item.getListing().getId().equals(listingId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        // Update total price
        BigDecimal priceReduction = cartItemToRemove.getPrice()
                .multiply(BigDecimal.valueOf(cartItemToRemove.getQuantity()));
        cart.setTotalPrice(cart.getTotalPrice().subtract(priceReduction));

        // Remove the item
        cart.getCartItems().remove(cartItemToRemove);

        return cartRepository.save(cart);
    }


}
