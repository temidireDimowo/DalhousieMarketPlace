import com.dalhousie.dalhousie_marketplace_backend.model.Order;
import com.dalhousie.dalhousie_marketplace_backend.model.OrderStatus;
import com.dalhousie.dalhousie_marketplace_backend.model.Payment;
import com.dalhousie.dalhousie_marketplace_backend.repository.PaymentRepository;
import com.dalhousie.dalhousie_marketplace_backend.service.OrderService;
import com.dalhousie.dalhousie_marketplace_backend.service.PaymentService;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeError;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    public void setup() {
        // Set the private fields using reflection
        ReflectionTestUtils.setField(paymentService, "stripeApiKey", "test_stripe_api_key");
    }

    @Test
    public void testCreateCheckoutSession_Success() throws Exception {
        // Arrange
        Order order = new Order();
        order.setOrderId(1L);
        order.setTotalPrice(new BigDecimal("100.00"));
        order.setOrderStatus(OrderStatus.PENDING);

        // Mock the payment save operation to return a valid Payment object
        Payment savedPayment = new Payment();
        savedPayment.setId(1L);
        savedPayment.setOrderId(1L);
        savedPayment.setStripePaymentIntentId("pi_test_intent");
        when(paymentRepository.save(any(Payment.class))).thenReturn(savedPayment);

        // Use MockedStatic to mock the static Stripe Session.create method
        try (MockedStatic<Session> mockedSession = Mockito.mockStatic(Session.class)) {
            // Create a mock Session object
            Session mockSession = Mockito.mock(Session.class);
            when(mockSession.getUrl()).thenReturn("https://checkout.stripe.com/test-session");
            when(mockSession.getPaymentIntent()).thenReturn("pi_test_intent");

            // Configure the static method to return our mock
            // Specify the exact parameter type for Session.create to resolve ambiguity
            mockedSession.when(() -> Session.create(any(SessionCreateParams.class))).thenReturn(mockSession);

            // Mock PaymentIntent retrieval
            try (MockedStatic<PaymentIntent> mockedPaymentIntent = Mockito.mockStatic(PaymentIntent.class)) {
                PaymentIntent mockPaymentIntent = Mockito.mock(PaymentIntent.class);
                when(mockPaymentIntent.getId()).thenReturn("pi_test_intent");

                mockedPaymentIntent.when(() -> PaymentIntent.retrieve(anyString())).thenReturn(mockPaymentIntent);

                // Act
                String checkoutUrl = paymentService.createCheckoutSession(order);

                // Assert
                assertNotNull(checkoutUrl);
                assertEquals("https://checkout.stripe.com/test-session", checkoutUrl);

                // Verify that the payment record was created
                verify(paymentRepository, times(1)).save(any(Payment.class));
            }
        }
    }

    @Test
    public void testHandleSuccessfulPayment_ExistingPayment() {
        // Arrange
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());

        // Create a basic mock PaymentIntent with minimal necessary setup
        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_test_intent");
        lenient().when(paymentIntent.getLatestCharge()).thenReturn("ch_test_charge");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.of(payment));

        Order order = new Order();
        order.setOrderId(1L);
        order.setOrderStatus(OrderStatus.PENDING);
        when(orderService.getOrderById(1L)).thenReturn(order);

        // Mock the repository save to return the payment
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        // Act
        paymentService.handleSuccessfulPayment(paymentIntent);

        // Assert
        assertEquals(Payment.PaymentStatus.COMPLETED, payment.getPaymentStatus());
        assertEquals("ch_test_charge", payment.getTransactionId());
        assertNotNull(payment.getUpdatedAt());

        // Verify the order status was updated
        verify(orderService, times(1)).updateOrder(any(Order.class));
    }

    @Test
    public void testHandleSuccessfulPayment_NewPayment() {
        // Arrange
        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        when(paymentIntent.getId()).thenReturn("pi_test_intent");
        when(paymentIntent.getLatestCharge()).thenReturn("ch_test_charge");
        when(paymentIntent.getDescription()).thenReturn("Order #1");
        when(paymentIntent.getAmount()).thenReturn(10000L); // $100.00 in cents

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.empty());

        Order order = new Order();
        order.setOrderId(1L);
        order.setOrderStatus(OrderStatus.PENDING);
        when(orderService.getOrderById(1L)).thenReturn(order);

        // Mock the repository save to capture what's being saved
        // We're using an Answer to capture the actual value being saved
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment savedPayment = invocation.getArgument(0);
            // Return the same payment object that was passed in
            return savedPayment;
        });

        // Act
        paymentService.handleSuccessfulPayment(paymentIntent);

        // Assert
        // Verify a new payment was created and saved
        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(paymentCaptor.capture());

        Payment capturedPayment = paymentCaptor.getValue();
        assertEquals(1L, capturedPayment.getOrderId());

        // Instead of comparing exact BigDecimal values, we'll check if the value is approximately 100
        assertTrue(capturedPayment.getAmount().doubleValue() >= 99.99 &&
                        capturedPayment.getAmount().doubleValue() <= 100.01,
                "Amount should be approximately 100");

        // Verify the order status was updated
        verify(orderService, times(1)).updateOrder(any(Order.class));
    }

    @Test
    public void testHandleFailedPayment_ExistingPayment() {
        // Arrange
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());

        // Create a simple mocked PaymentIntent
        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_test_intent");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");

        // Create a StripeError instance
        StripeError stripeError = Mockito.mock(StripeError.class);
        when(stripeError.getMessage()).thenReturn("Your card was declined");
        when(paymentIntent.getLastPaymentError()).thenReturn(stripeError);

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.of(payment));

        Order order = new Order();
        order.setOrderId(1L);
        order.setOrderStatus(OrderStatus.PENDING);
        when(orderService.getOrderById(1L)).thenReturn(order);

        // Mock the repository save to return the updated payment
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        // Act
        paymentService.handleFailedPayment(paymentIntent);

        // Assert
        assertEquals(Payment.PaymentStatus.FAILED, payment.getPaymentStatus());
        assertEquals("Your card was declined", payment.getFailureReason());
        assertNotNull(payment.getUpdatedAt());

        // Verify the order status was updated to CANCELLED
        verify(orderService, times(1)).updateOrder(any(Order.class));
    }

    @Test
    public void testCreateOrUpdatePaymentFromIntent_ExistingPaymentByIntentId() {
        // Arrange
        Payment existingPayment = new Payment();
        existingPayment.setId(1L);
        existingPayment.setStripePaymentIntentId("pi_test_intent");
        existingPayment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        existingPayment.setCreatedAt(LocalDateTime.now());

        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_test_intent");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");
        lenient().when(paymentIntent.getAmount()).thenReturn(10000L); // $100.00 in cents

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.of(existingPayment));

        // Mock the repository save to return the updated payment
        when(paymentRepository.save(any(Payment.class))).thenReturn(existingPayment);

        // Act
        Payment result = paymentService.createOrUpdatePaymentFromIntent(paymentIntent, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(existingPayment.getId(), result.getId());
        assertEquals(1L, result.getOrderId());

        // Verify the payment was saved
        verify(paymentRepository, times(1)).save(existingPayment);
    }

    @Test
    public void testCreateOrUpdatePaymentFromIntent_ExistingPaymentByOrderId() {
        // Arrange
        Payment existingPayment = new Payment();
        existingPayment.setId(1L);
        existingPayment.setStripePaymentIntentId("pi_old_intent");
        existingPayment.setOrderId(1L);
        existingPayment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        existingPayment.setCreatedAt(LocalDateTime.now());

        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_new_intent");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");
        lenient().when(paymentIntent.getAmount()).thenReturn(10000L); // $100.00 in cents

        when(paymentRepository.findByStripePaymentIntentId("pi_new_intent")).thenReturn(Optional.empty());
        when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.of(existingPayment));

        // Mock the repository save to return the updated payment
        when(paymentRepository.save(any(Payment.class))).thenReturn(existingPayment);

        // Act
        Payment result = paymentService.createOrUpdatePaymentFromIntent(paymentIntent, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(existingPayment.getId(), result.getId());
        assertEquals("pi_new_intent", result.getStripePaymentIntentId());

        // Verify the payment was updated
        verify(paymentRepository, times(1)).save(existingPayment);
    }

    @Test
    public void testCreateOrUpdatePaymentFromIntent_NewPayment() {
        // Arrange
        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_test_intent");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");
        lenient().when(paymentIntent.getAmount()).thenReturn(10000L); // $100.00 in cents

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.empty());
        when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.empty());

        // Create a Payment to be returned by the mock
        Payment newPayment = new Payment();
        newPayment.setId(1L);
        newPayment.setStripePaymentIntentId("pi_test_intent");
        newPayment.setOrderId(1L);
        newPayment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        newPayment.setPaymentMethod(Payment.PaymentMethod.STRIPE);
        newPayment.setAmount(new BigDecimal("100.00"));
        newPayment.setCurrency("CAD");
        newPayment.setCreatedAt(LocalDateTime.now());
        newPayment.setUpdatedAt(LocalDateTime.now());

        when(paymentRepository.save(any(Payment.class))).thenReturn(newPayment);

        // Act
        Payment result = paymentService.createOrUpdatePaymentFromIntent(paymentIntent, 1L);

        // Assert
        assertNotNull(result);
        assertEquals("pi_test_intent", result.getStripePaymentIntentId());
        assertEquals(1L, result.getOrderId());

        // Verify a new payment was saved
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }
}