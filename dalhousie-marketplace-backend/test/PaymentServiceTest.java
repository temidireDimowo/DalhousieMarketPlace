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

/**
 * Tests the payment service functionality including checkout session creation,
 * payment processing, and handling of Stripe payment intents.
 */
@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private PaymentService paymentService;

    /**
     * Sets up the test environment by configuring the test Stripe API key
     * using reflection to inject into the payment service.
     */
    @BeforeEach
    public void setup() {
        ReflectionTestUtils.setField(paymentService, "stripeApiKey", "test_stripe_api_key");
    }

    /**
     * Tests successful creation of a Stripe checkout session with mocked
     * Session and PaymentIntent objects. Verifies the URL is returned and
     * payment record is created in the database.
     * @return void
     * @throws Exception if Stripe API call fails
     */
    @Test
    public void testCreateCheckoutSession_Success() throws Exception {
        Order order = new Order();
        order.setOrderId(1L);
        order.setTotalPrice(new BigDecimal("100.00"));
        order.setOrderStatus(OrderStatus.PENDING);
        Payment savedPayment = new Payment();
        savedPayment.setId(1L);
        savedPayment.setOrderId(1L);
        savedPayment.setStripePaymentIntentId("pi_test_intent");
        when(paymentRepository.save(any(Payment.class))).thenReturn(savedPayment);

        try (MockedStatic<Session> mockedSession = Mockito.mockStatic(Session.class)) {
            Session mockSession = Mockito.mock(Session.class);
            when(mockSession.getUrl()).thenReturn("https://checkout.stripe.com/test-session");
            when(mockSession.getPaymentIntent()).thenReturn("pi_test_intent");


            mockedSession.when(() -> Session.create(any(SessionCreateParams.class))).thenReturn(mockSession);


            try (MockedStatic<PaymentIntent> mockedPaymentIntent = Mockito.mockStatic(PaymentIntent.class)) {
                PaymentIntent mockPaymentIntent = Mockito.mock(PaymentIntent.class);
                when(mockPaymentIntent.getId()).thenReturn("pi_test_intent");

                mockedPaymentIntent.when(() -> PaymentIntent.retrieve(anyString())).thenReturn(mockPaymentIntent);


                String checkoutUrl = paymentService.createCheckoutSession(order);


                assertNotNull(checkoutUrl);
                assertEquals("https://checkout.stripe.com/test-session", checkoutUrl);


                verify(paymentRepository, times(1)).save(any(Payment.class));
            }
        }
    }

    /**
     * Tests handling of successful payment when payment record already exists.
     * Verifies status updates to COMPLETED, transaction ID is set, and order
     * status is updated accordingly.
     * @return void
     */
    @Test
    public void testHandleSuccessfulPayment_ExistingPayment() {
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_test_intent");
        lenient().when(paymentIntent.getLatestCharge()).thenReturn("ch_test_charge");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.of(payment));

        Order order = new Order();
        order.setOrderId(1L);
        order.setOrderStatus(OrderStatus.PENDING);
        when(orderService.getOrderById(1L)).thenReturn(order);


        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);


        paymentService.handleSuccessfulPayment(paymentIntent);


        assertEquals(Payment.PaymentStatus.COMPLETED, payment.getPaymentStatus());
        assertEquals("ch_test_charge", payment.getTransactionId());
        assertNotNull(payment.getUpdatedAt());


        verify(orderService, times(1)).updateOrder(any(Order.class));
    }

    /**
     * Tests handling of successful payment when no payment record exists yet.
     * Verifies a new payment is created with correct order ID and amount,
     * and order status is properly updated.
     * @return void
     */
    @Test
    public void testHandleSuccessfulPayment_NewPayment() {
        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        when(paymentIntent.getId()).thenReturn("pi_test_intent");
        when(paymentIntent.getLatestCharge()).thenReturn("ch_test_charge");
        when(paymentIntent.getDescription()).thenReturn("Order #1");
        when(paymentIntent.getAmount()).thenReturn(10000L);

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.empty());

        Order order = new Order();
        order.setOrderId(1L);
        order.setOrderStatus(OrderStatus.PENDING);
        when(orderService.getOrderById(1L)).thenReturn(order);


        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment savedPayment = invocation.getArgument(0);

            return savedPayment;
        });


        paymentService.handleSuccessfulPayment(paymentIntent);


        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(paymentCaptor.capture());

        Payment capturedPayment = paymentCaptor.getValue();
        assertEquals(1L, capturedPayment.getOrderId());


        assertTrue(capturedPayment.getAmount().doubleValue() >= 99.99 &&
                        capturedPayment.getAmount().doubleValue() <= 100.01,
                "Amount should be approximately 100");

        // Verify the order status was updated
        verify(orderService, times(1)).updateOrder(any(Order.class));
    }

    /**
     * Tests handling of failed payment for existing payment record.
     * Verifies status updates to FAILED, failure reason is recorded,
     * and order status is updated appropriately.
     * @return void
     */
    @Test
    public void testHandleFailedPayment_ExistingPayment() {
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_test_intent");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");


        StripeError stripeError = Mockito.mock(StripeError.class);
        when(stripeError.getMessage()).thenReturn("Your card was declined");
        when(paymentIntent.getLastPaymentError()).thenReturn(stripeError);

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.of(payment));

        Order order = new Order();
        order.setOrderId(1L);
        order.setOrderStatus(OrderStatus.PENDING);
        when(orderService.getOrderById(1L)).thenReturn(order);


        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        // Act
        paymentService.handleFailedPayment(paymentIntent);


        assertEquals(Payment.PaymentStatus.FAILED, payment.getPaymentStatus());
        assertEquals("Your card was declined", payment.getFailureReason());
        assertNotNull(payment.getUpdatedAt());


        verify(orderService, times(1)).updateOrder(any(Order.class));
    }

    /**
     * Tests payment creation/update when a payment with matching intent ID exists.
     * Verifies the existing payment is found and updated correctly without
     * creating a duplicate record.
     * @return void
     */
    @Test
    public void testCreateOrUpdatePaymentFromIntent_ExistingPaymentByIntentId() {
        Payment existingPayment = new Payment();
        existingPayment.setId(1L);
        existingPayment.setStripePaymentIntentId("pi_test_intent");
        existingPayment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        existingPayment.setCreatedAt(LocalDateTime.now());

        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_test_intent");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");
        lenient().when(paymentIntent.getAmount()).thenReturn(10000L);

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.of(existingPayment));


        when(paymentRepository.save(any(Payment.class))).thenReturn(existingPayment);

        // Act
        Payment result = paymentService.createOrUpdatePaymentFromIntent(paymentIntent, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(existingPayment.getId(), result.getId());
        assertEquals(1L, result.getOrderId());


        verify(paymentRepository, times(1)).save(existingPayment);
    }

    /**
     * Tests payment update when payment exists for the order but with different intent ID.
     * Verifies the existing payment is found by order ID and updated with
     * the new payment intent information.
     * @return void
     */
    @Test
    public void testCreateOrUpdatePaymentFromIntent_ExistingPaymentByOrderId() {
        Payment existingPayment = new Payment();
        existingPayment.setId(1L);
        existingPayment.setStripePaymentIntentId("pi_old_intent");
        existingPayment.setOrderId(1L);
        existingPayment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        existingPayment.setCreatedAt(LocalDateTime.now());

        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_new_intent");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");
        lenient().when(paymentIntent.getAmount()).thenReturn(10000L);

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


        verify(paymentRepository, times(1)).save(existingPayment);
    }

    /**
     * Tests creating a completely new payment when no matching records exist.
     * Verifies a new payment is properly created with correct payment intent ID,
     * order ID, and payment details.
     * @return void
     */
    @Test
    public void testCreateOrUpdatePaymentFromIntent_NewPayment() {
        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        lenient().when(paymentIntent.getId()).thenReturn("pi_test_intent");
        lenient().when(paymentIntent.getDescription()).thenReturn("Order #1");
        lenient().when(paymentIntent.getAmount()).thenReturn(10000L);

        when(paymentRepository.findByStripePaymentIntentId("pi_test_intent")).thenReturn(Optional.empty());
        when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.empty());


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


        verify(paymentRepository, times(1)).save(any(Payment.class));
    }
}