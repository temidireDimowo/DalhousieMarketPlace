// package com.dalhousie.dalhousie_marketplace_backend;

// import com.dalhousie.dalhousie_marketplace_backend.model.*;
// import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.OrderItemRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.OrderRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.PaymentRepository;
// import com.dalhousie.dalhousie_marketplace_backend.service.OrderService;
// import com.dalhousie.dalhousie_marketplace_backend.service.PaymentService;
// import com.stripe.model.PaymentIntent;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockitoAnnotations;
// import org.springframework.test.util.ReflectionTestUtils;

// import java.math.BigDecimal;
// import java.time.LocalDateTime;
// import java.util.ArrayList;
// import java.util.Optional;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;

// /**
//  * Tests for the PaymentService class.
//  * This test suite verifies payment processing functionality and inventory management.
//  */
// public class PaymentServiceTest {

//     @Mock
//     private PaymentRepository paymentRepository;

//     @Mock
//     private OrderRepository orderRepository;

//     @Mock
//     private OrderItemRepository orderItemRepository;

//     @Mock
//     private ListingRepository listingRepository;

//     @Mock
//     private OrderService orderService;

//     @InjectMocks
//     private PaymentService paymentService;

//     private Order mockOrder;
//     private Payment mockPayment;
//     private PaymentIntent mockPaymentIntent;
//     private Listing mockListing;
//     private OrderItem mockOrderItem;

//     /**
//      * Setup method that runs before each test.
//      * Initializes mock objects and test data.
//      */
//     @BeforeEach
//     void setUp() {
//         MockitoAnnotations.openMocks(this);
//         ReflectionTestUtils.setField(paymentService, "stripeApiKey", "test_key");

//         // Set up a Listing with stock
//         mockListing = new Listing();
//         mockListing.setId(1L);
//         mockListing.setTitle("Test Product");
//         mockListing.setQuantity(5); // Initial stock of 5
//         mockListing.setPrice(100.0);

//         // Set up an Order Item
//         mockOrderItem = new OrderItem();
//         mockOrderItem.setOrderItemId(1L);
//         mockOrderItem.setListing(mockListing);
//         mockOrderItem.setQuantity(2); // Buying 2 units
//         mockOrderItem.setPrice(new BigDecimal("200.00"));

//         ArrayList<OrderItem> orderItems = new ArrayList<>();
//         orderItems.add(mockOrderItem);

//         // Set up an Order
//         mockOrder = new Order();
//         mockOrder.setOrderId(1L);
//         mockOrder.setUserId(1L);
//         mockOrder.setTotalPrice(new BigDecimal("200.00"));
//         mockOrder.setOrderStatus(OrderStatus.PENDING);
//         mockOrder.setOrderDate(LocalDateTime.now());
//         mockOrder.setItems(orderItems);

//         // Set up a Payment
//         mockPayment = new Payment();
//         mockPayment.setId(1L);
//         mockPayment.setOrderId(1L);
//         mockPayment.setStripePaymentIntentId("pi_test123");
//         mockPayment.setPaymentMethod(Payment.PaymentMethod.STRIPE);
//         mockPayment.setPaymentStatus(Payment.PaymentStatus.PENDING);
//         mockPayment.setAmount(new BigDecimal("200.00"));
//         mockPayment.setCurrency("CAD");
//         mockPayment.setCreatedAt(LocalDateTime.now());

//         // Set up mock PaymentIntent
//         mockPaymentIntent = mock(PaymentIntent.class);
//         when(mockPaymentIntent.getId()).thenReturn("pi_test123");
//         when(mockPaymentIntent.getDescription()).thenReturn("Order #1");
//         when(mockPaymentIntent.getAmount()).thenReturn(20000L); // In cents
//     }

//     /**
//      * Tests that a new payment is created when no existing payment is found.
//      * Verifies the payment repository save method is called with the correct data.
//      */
//     @Test
//     void createOrUpdatePaymentFromIntent_shouldCreateNewPayment_whenNoExistingPayment() {
//         // Arrange
//         when(paymentRepository.findByStripePaymentIntentId(anyString())).thenReturn(Optional.empty());
//         when(paymentRepository.findByOrderId(anyLong())).thenReturn(Optional.empty());
//         when(paymentRepository.save(any(Payment.class))).thenReturn(mockPayment);

//         // Act
//         Payment result = paymentService.createOrUpdatePaymentFromIntent(mockPaymentIntent, 1L);

//         // Assert
//         verify(paymentRepository).save(any(Payment.class));
//         assertEquals(mockPayment, result);
//     }

//     /**
//      * Tests that an existing payment is updated when found by ID.
//      * Verifies the payment repository save method is called with the updated payment.
//      */
//     @Test
//     void createOrUpdatePaymentFromIntent_shouldUpdateExistingPayment_whenFoundById() {
//         // Arrange
//         when(paymentRepository.findByStripePaymentIntentId(anyString())).thenReturn(Optional.of(mockPayment));
//         when(paymentRepository.save(any(Payment.class))).thenReturn(mockPayment);

//         // Act
//         Payment result = paymentService.createOrUpdatePaymentFromIntent(mockPaymentIntent, 2L);

//         // Assert
//         verify(paymentRepository).save(any(Payment.class));
//         assertEquals(mockPayment, result);
//     }

//     /**
//      * Tests that a payment's status is updated to COMPLETED upon successful payment.
//      * Verifies both payment and order status updates.
//      */
// //    @Test
// //    void handleSuccessfulPayment_shouldUpdatePaymentStatus() {
// //        // Arrange
// //        when(paymentRepository.findByStripePaymentIntentId(anyString())).thenReturn(Optional.of(mockPayment));
// //        when(orderService.getOrderById(anyLong())).thenReturn(mockOrder);
// //
// //        // Act
// //        paymentService.handleSuccessfulPayment(mockPaymentIntent);
// //
// //        // Assert
// //        verify(paymentRepository).save(argThat(payment ->
// //                payment.getPaymentStatus() == Payment.PaymentStatus.COMPLETED
// //        ));
// //
// //        verify(orderService).updateOrder(argThat(order ->
// //                order.getOrderStatus() == OrderStatus.COMPLETED
// //        ));
// //    }
// //
// //    /**
// //     * Tests that payment and order status are updated when a payment fails.
// //     * Verifies both are marked appropriately (FAILED and CANCELLED).
// //     */
// //    @Test
// //    void handleFailedPayment_shouldUpdatePaymentAndOrderStatus() {
// //        // Arrange
// //        when(paymentRepository.findByStripePaymentIntentId(anyString())).thenReturn(Optional.of(mockPayment));
// //        when(orderService.getOrderById(anyLong())).thenReturn(mockOrder);
// //
// //        // Act
// //        paymentService.handleFailedPayment(mockPaymentIntent);
// //
// //        // Assert
// //        verify(paymentRepository).save(argThat(payment ->
// //                payment.getPaymentStatus() == Payment.PaymentStatus.FAILED
// //        ));
// //
// //        verify(orderService).updateOrder(argThat(order ->
// //                order.getOrderStatus() == OrderStatus.CANCELLED
// //        ));
// //    }
// //
// //    /**
// //     * Tests that a listing's stock is reduced after a successful payment.
// //     * Verifies the listing repository save method is called with reduced quantity.
// //     */
// //    @Test
// //    void handleSuccessfulPayment_shouldReduceListingStock() {
// //        // Arrange
// //        when(paymentRepository.findByStripePaymentIntentId("pi_test123")).thenReturn(Optional.of(mockPayment));
// //        when(orderService.getOrderById(1L)).thenReturn(mockOrder);
// //        when(orderRepository.findOrderWithItems(1L)).thenReturn(mockOrder);
// //
// //        // Act
// //        paymentService.handleSuccessfulPayment(mockPaymentIntent);
// //
// //        // Assert
// //        // Verify the order status was changed to COMPLETED
// //        verify(orderService).updateOrder(any(Order.class));
// //
// //        // Verify that the listing stock was updated
// //        verify(listingRepository).save(argThat(listing -> {
// //            // The stock should be reduced by the quantity of the order item (5 - 2 = 3)
// //            return listing.getId().equals(1L) && listing.getQuantity() == 3;
// //        }));
// //    }
// //
// //    /**
// //     * Tests that a listing is marked as SOLD when its stock reaches zero.
// //     * Verifies both quantity update and status change.
// //     */
// //    @Test
// //    void handleSuccessfulPayment_shouldMarkListingAsSoldWhenStockReachesZero() {
// //        // Arrange
// //        // Change the initial stock to match the order quantity
// //        mockListing.setQuantity(2); // Initial stock of 2
// //        mockOrderItem.setQuantity(2); // Buying 2 units
// //
// //        when(paymentRepository.findByStripePaymentIntentId("pi_test123")).thenReturn(Optional.of(mockPayment));
// //        when(orderService.getOrderById(1L)).thenReturn(mockOrder);
// //        when(orderRepository.findOrderWithItems(1L)).thenReturn(mockOrder);
// //
// //        // Act
// //        paymentService.handleSuccessfulPayment(mockPaymentIntent);
// //
// //        // Assert
// //        // Verify the order status was changed to COMPLETED
// //        verify(orderService).updateOrder(any(Order.class));
// //
// //        // Verify that the listing stock was updated and status changed to SOLD
// //        verify(listingRepository).save(argThat(listing -> {
// //            return listing.getId().equals(1L)
// //                    && listing.getQuantity() == 0
// //                    && listing.getStatus() == Listing.ListingStatus.SOLD;
// //        }));
// //    }
// //
// //    /**
// //     * Tests that listing update is skipped when order items are null.
// //     * Verifies that listingRepository.save() is never called.
// //     */
// //    @Test
// //    void handleSuccessfulPayment_shouldNotUpdateListingWhenOrderItemsAreNull() {
// //        // Arrange
// //        mockOrder.setItems(null);
// //
// //        when(paymentRepository.findByStripePaymentIntentId("pi_test123")).thenReturn(Optional.of(mockPayment));
// //        when(orderService.getOrderById(1L)).thenReturn(mockOrder);
// //        when(orderRepository.findOrderWithItems(1L)).thenReturn(mockOrder);
// //
// //        // Act
// //        paymentService.handleSuccessfulPayment(mockPaymentIntent);
// //
// //        // Assert
// //        // Verify the order status was changed to COMPLETED
// //        verify(orderService).updateOrder(any(Order.class));
// //
// //        // Verify that the listing was not updated
// //        verify(listingRepository, never()).save(any(Listing.class));
// //    }
// }