// package com.dalhousie.dalhousie_marketplace_backend;

// import com.dalhousie.dalhousie_marketplace_backend.model.*;
// import com.dalhousie.dalhousie_marketplace_backend.repository.BidRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
// import com.dalhousie.dalhousie_marketplace_backend.service.BidService;
// import com.dalhousie.dalhousie_marketplace_backend.service.NotificationService;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.ArgumentCaptor;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;
// import org.springframework.messaging.simp.SimpMessagingTemplate;

// import java.util.Arrays;
// import java.util.Date;
// import java.util.List;
// import java.util.Optional;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.eq;
// import static org.mockito.Mockito.*;

// /**
//  * Test class for BidService functionality.
//  * Verifies bidding creation, status updates, and related operations.
//  */
// @ExtendWith(MockitoExtension.class)
// public class BidServiceTest {

//     @Mock
//     private BidRepository bidRepository;

//     @Mock
//     private ListingRepository listingRepository;

//     @Mock
//     private UserRepository userRepository;

//     @Mock
//     private NotificationService notificationService;

//     @Mock
//     private SimpMessagingTemplate messagingTemplate;

//     @InjectMocks
//     private BidService bidService;

//     private User buyer;
//     private User seller;
//     private Listing listing;
//     private Bid bid;

//     /**
//      * Sets up test data before each test.
//      * Creates test buyer, seller, listing, and bid objects.
//      */
//     @BeforeEach
//     void setUp() {
//         buyer = new User();
//         buyer.setUserId(1L);
//         buyer.setEmail("buyer@example.com");
//         buyer.setusername("Buyer User");

//         seller = new User();
//         seller.setUserId(2L);
//         seller.setEmail("seller@example.com");
//         seller.setusername("Seller User");

//         listing = new Listing();
//         listing.setId(1L);
//         listing.setTitle("Test Listing");
//         listing.setDescription("A listing for testing");
//         listing.setPrice(100.0);
//         listing.setBiddingAllowed(true);
//         listing.setStartingBid(50.0);
//         listing.setSeller(seller);

//         bid = new Bid();
//         bid.setId(1L);
//         bid.setListing(listing);
//         bid.setBuyer(buyer);
//         bid.setProposedPrice(80.0);
//         bid.setAdditionalTerms("I can pick it up today");
//         bid.setStatus(BidStatus.PENDING);
//         bid.setCreatedAt(new Date());
//         bid.setUpdatedAt(new Date());
//     }

//     /**
//      * Tests that a valid bid can be created successfully.
//      */
//     @Test
//     void createValidBid() {
//         Double proposedPrice = 80.0;
//         String additionalTerms = "I can pick it up today";

//         when(listingRepository.findById(listing.getId())).thenReturn(Optional.of(listing));
//         when(userRepository.findById(buyer.getUserId())).thenReturn(Optional.of(buyer));
//         when(bidRepository.save(any(Bid.class))).thenReturn(bid);

//         Bid result = bidService.createBid(listing.getId(), buyer.getUserId(), proposedPrice, additionalTerms);

//         assertNotNull(result);
//         assertEquals(proposedPrice, result.getProposedPrice());
//         assertEquals(additionalTerms, result.getAdditionalTerms());
//         assertEquals(BidStatus.PENDING, result.getStatus());

//         verify(notificationService).sendNotification(
//                 eq(seller),
//                 eq(NotificationType.BID),
//                 contains("New bid of $80.0 received")
//         );
//     }

//     /**
//      * Tests that bidding on a non-existent listing throws an exception.
//      */
//     @Test
//     void bidOnNonExistentListing() {
//         when(listingRepository.findById(99L)).thenReturn(Optional.empty());

//         Exception exception = assertThrows(RuntimeException.class, () -> {
//             bidService.createBid(99L, buyer.getUserId(), 80.0, "Terms");
//         });

//         assertEquals("Listing not found", exception.getMessage());
//     }

//     /**
//      * Tests that bidding is rejected when a listing doesn't allow bidding.
//      */
//     @Test
//     void bidWhenNotAllowed() {
//         listing.setBiddingAllowed(false);
//         when(listingRepository.findById(listing.getId())).thenReturn(Optional.of(listing));

//         Exception exception = assertThrows(RuntimeException.class, () -> {
//             bidService.createBid(listing.getId(), buyer.getUserId(), 80.0, "Terms");
//         });

//         assertEquals("This listing does not allow bidding", exception.getMessage());
//     }

//     /**
//      * Tests that sellers cannot bid on their own listings.
//      */
//     @Test
//     void sellerBidOnOwnListing() {
//         when(listingRepository.findById(listing.getId())).thenReturn(Optional.of(listing));
//         when(userRepository.findById(seller.getUserId())).thenReturn(Optional.of(seller));

//         Exception exception = assertThrows(RuntimeException.class, () -> {
//             bidService.createBid(listing.getId(), seller.getUserId(), 80.0, "Terms");
//         });

//         assertEquals("You cannot bid on your own listing", exception.getMessage());
//     }

//     /**
//      * Tests that a seller can accept a bid and proper notifications are sent.
//      */
//     @Test
//     void sellerAcceptsBid() {
//         when(bidRepository.findById(bid.getId())).thenReturn(Optional.of(bid));
//         when(bidRepository.save(any(Bid.class))).thenReturn(bid);

//         Bid result = bidService.updateBidStatus(bid.getId(), seller.getUserId(), BidStatus.ACCEPTED);

//         assertNotNull(result);
//         assertEquals(BidStatus.ACCEPTED, result.getStatus());

//         verify(notificationService).sendNotification(
//                 eq(buyer),
//                 eq(NotificationType.BID),
//                 contains("was accepted")
//         );
//     }

//     /**
//      * Tests that a seller can reject a bid and proper notifications are sent.
//      */
//     @Test
//     void sellerRejectsBid() {
//         when(bidRepository.findById(bid.getId())).thenReturn(Optional.of(bid));
//         when(bidRepository.save(any(Bid.class))).thenReturn(bid);

//         Bid result = bidService.updateBidStatus(bid.getId(), seller.getUserId(), BidStatus.REJECTED);

//         assertNotNull(result);
//         assertEquals(BidStatus.REJECTED, result.getStatus());

//         verify(notificationService).sendNotification(
//                 eq(buyer),
//                 eq(NotificationType.BID),
//                 contains("was rejected")
//         );
//     }

//     /**
//      * Tests that non-sellers cannot update bid status.
//      */
//     @Test
//     void nonSellerUpdatesBidStatus() {
//         when(bidRepository.findById(bid.getId())).thenReturn(Optional.of(bid));

//         Exception exception = assertThrows(RuntimeException.class, () -> {
//             bidService.updateBidStatus(bid.getId(), buyer.getUserId(), BidStatus.ACCEPTED);
//         });

//         assertEquals("Only the seller can update bid status", exception.getMessage());
//     }

//     /**
//      * Tests retrieving all bids for a specific listing.
//      */
//     @Test
//     void getBidsForListing() {
//         List<Bid> expectedBids = Arrays.asList(bid);
//         when(bidRepository.findByListingId(listing.getId())).thenReturn(expectedBids);

//         List<Bid> result = bidService.getBidsByListing(listing.getId());

//         assertEquals(expectedBids.size(), result.size());
//         assertEquals(expectedBids.get(0), result.get(0));
//     }

//     /**
//      * Tests retrieving all bids made by a specific user.
//      */
//     @Test
//     void getBidsForUser() {
//         List<Bid> expectedBids = Arrays.asList(bid);
//         when(bidRepository.findByBuyerId(buyer.getUserId())).thenReturn(expectedBids);

//         List<Bid> result = bidService.getBidsByUser(buyer.getUserId());

//         assertEquals(expectedBids.size(), result.size());
//         assertEquals(expectedBids.get(0), result.get(0));
//     }

//     /**
//      * Tests retrieving bids with a specific status for a listing.
//      */
//     @Test
//     void getPendingBids() {
//         List<Bid> expectedBids = Arrays.asList(bid);
//         when(bidRepository.findByListingIdAndStatus(listing.getId(), BidStatus.PENDING)).thenReturn(expectedBids);

//         List<Bid> result = bidService.getBidsByListingAndStatus(listing.getId(), BidStatus.PENDING);

//         assertEquals(expectedBids.size(), result.size());
//         assertEquals(expectedBids.get(0), result.get(0));
//     }

//     /**
//      * Tests that a seller can counter a bid with a new price.
//      */
//     @Test
//     void sellerCountersBid() {
//         Double counterPrice = 90.0;
//         String counterTerms = "I can do 90$ if you pick it up";

//         when(bidRepository.findById(bid.getId())).thenReturn(Optional.of(bid));

//         Bid counterBid = new Bid();
//         counterBid.setId(2L);
//         counterBid.setListing(listing);
//         counterBid.setBuyer(buyer);
//         counterBid.setProposedPrice(counterPrice);
//         counterBid.setAdditionalTerms(counterTerms);
//         counterBid.setStatus(BidStatus.COUNTERED);

//         when(bidRepository.save(any(Bid.class))).thenReturn(counterBid);

//         Bid result = bidService.counterBid(bid.getId(), seller.getUserId(), counterPrice, counterTerms);

//         assertNotNull(result);
//         assertEquals(counterPrice, result.getProposedPrice());
//         assertEquals(counterTerms, result.getAdditionalTerms());
//         assertEquals(BidStatus.COUNTERED, result.getStatus());

//         ArgumentCaptor<Bid> bidCaptor = ArgumentCaptor.forClass(Bid.class);
//         verify(bidRepository, times(2)).save(bidCaptor.capture());
//         List<Bid> savedBids = bidCaptor.getAllValues();
//         assertEquals(BidStatus.COUNTERED, savedBids.get(0).getStatus());

//         verify(notificationService).sendNotification(
//                 eq(buyer),
//                 eq(NotificationType.BID),
//                 contains("has countered your bid")
//         );
//     }

//     /**
//      * Tests retrieving the count of active bids for a listing.
//      */
//     @Test
//     void countActiveBids() {
//         when(bidRepository.countByListingIdAndStatusIn(
//                 eq(listing.getId()),
//                 anyList()
//         )).thenReturn(5);

//         int count = bidService.getActiveBidCount(listing.getId());

//         assertEquals(5, count);
//     }

//     /**
//      * Tests bid finalization process that selects the highest bid as winner.
//      */
// //    @Test
// //    void finalizeAuction() {
// //        Bid highestBid = new Bid();
// //        highestBid.setId(3L);
// //        highestBid.setListing(listing);
// //        highestBid.setBuyer(buyer);
// //        highestBid.setProposedPrice(120.0);
// //        highestBid.setStatus(BidStatus.PENDING);
// //
// //        List<Bid> allBids = Arrays.asList(bid, highestBid);
// //
// //        when(bidRepository.findByListingIdAndStatusOrderByProposedPriceDesc(
// //                eq(listing.getId()),
// //                eq(BidStatus.PENDING)
// //        )).thenReturn(allBids);
// //
// //        when(bidRepository.save(any(Bid.class))).thenReturn(highestBid);
// //        when(listingRepository.findById(listing.getId())).thenReturn(Optional.of(listing));
// //        when(listingRepository.save(any(Listing.class))).thenReturn(listing);
// //
// //        Bid winner = bidService.finalizeBidding(listing.getId(), seller.getUserId());
// //
// //        assertNotNull(winner);
// //        assertEquals(highestBid.getId(), winner.getId());
// //        assertEquals(BidStatus.ACCEPTED, winner.getStatus());
// //
// //        ArgumentCaptor<Listing> listingCaptor = ArgumentCaptor.forClass(Listing.class);
// //        verify(listingRepository).save(listingCaptor.capture());
// //        Listing savedListing = listingCaptor.getValue();
// //        assertEquals(Listing.ListingStatus.SOLD, savedListing.getStatus());
// //
// //        ArgumentCaptor<Bid> bidCaptor = ArgumentCaptor.forClass(Bid.class);
// //        verify(bidRepository, atLeast(2)).save(bidCaptor.capture());
// //
// //        verify(notificationService).sendNotification(
// //                eq(buyer),
// //                eq(NotificationType.BID),
// //                contains("Your bid has been accepted as the winner")
// //        );
// //    }
// }