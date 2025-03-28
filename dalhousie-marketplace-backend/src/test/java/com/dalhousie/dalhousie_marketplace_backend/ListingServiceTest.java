// package com.dalhousie.dalhousie_marketplace_backend;

// import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
// import com.dalhousie.dalhousie_marketplace_backend.model.User;
// import com.dalhousie.dalhousie_marketplace_backend.repository.CategoryRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.ListingImageRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
// import com.dalhousie.dalhousie_marketplace_backend.service.ListingService;
// import com.dalhousie.dalhousie_marketplace_backend.service.NotificationService;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockitoAnnotations;

// import java.util.ArrayList;
// import java.util.Arrays;
// import java.util.Date;
// import java.util.List;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertTrue;
// import static org.mockito.Mockito.*;

// /**
//  * Tests for the ListingService class
//  */
// public class ListingServiceTest {

//     @Mock
//     private ListingRepository listingRepository;

//     @Mock
//     private UserRepository userRepository;

//     @Mock
//     private CategoryRepository categoryRepository;

//     @Mock
//     private ListingImageRepository listingImageRepository;

//     @Mock
//     private NotificationService notificationService;

//     @InjectMocks
//     private ListingService listingService;

//     private Listing activeListing1;
//     private Listing activeListing2;
//     private Listing inactiveListing;
//     private Listing soldListing;

//     /**
//      * Setup method that runs before each test
//      */
//     @BeforeEach
//     void setUp() {
//         MockitoAnnotations.openMocks(this);

//         // Create a mock seller
//         User seller = new User();
//         seller.setUserId(1L);
//         seller.setEmail("seller@example.com");
//         seller.setIsVerified(true);

//         // Create sample listings with different statuses
//         activeListing1 = createListing(1L, "Active Listing 1", 100.0, Listing.ListingStatus.ACTIVE, seller);
//         activeListing2 = createListing(2L, "Active Listing 2", 200.0, Listing.ListingStatus.ACTIVE, seller);
//         inactiveListing = createListing(3L, "Inactive Listing", 150.0, Listing.ListingStatus.INACTIVE, seller);
//         soldListing = createListing(4L, "Sold Listing", 300.0, Listing.ListingStatus.SOLD, seller);
//     }

//     /**
//      * Helper method to create a listing with specified properties
//      */
//     private Listing createListing(Long id, String title, Double price, Listing.ListingStatus status, User seller) {
//         Listing listing = new Listing();
//         listing.setId(id);
//         listing.setTitle(title);
//         listing.setDescription("Description for " + title);
//         listing.setPrice(price);
//         listing.setQuantity(1);
//         listing.setCategoryId(1L);
//         listing.setSeller(seller);
//         listing.setStatus(status);
//         listing.setViews(0);
//         listing.setCreatedAt(new Date());
//         listing.setUpdatedAt(new Date());
//         return listing;
//     }

//     /**
//      * Test that getActiveListings returns only listings with ACTIVE status
//      */
//     @Test
//     void getActiveListings_shouldReturnOnlyActiveListings() {
//         // Arrange
//         List<Listing> allListings = Arrays.asList(activeListing1, activeListing2, inactiveListing, soldListing);
//         List<Listing> activeListings = Arrays.asList(activeListing1, activeListing2);

//         when(listingRepository.findByStatus(Listing.ListingStatus.ACTIVE)).thenReturn(activeListings);

//         // Act
//         List<Listing> result = listingService.getActiveListings();

//         // Assert
//         assertEquals(2, result.size());

//         // Verify only active listings are returned
//         for (Listing listing : result) {
//             assertEquals(Listing.ListingStatus.ACTIVE, listing.getStatus());
//         }

//         // Verify the repository method was called with the correct status
//         verify(listingRepository).findByStatus(Listing.ListingStatus.ACTIVE);

//         // Verify the titles are what we expect
//         List<String> expectedTitles = Arrays.asList("Active Listing 1", "Active Listing 2");
//         List<String> actualTitles = new ArrayList<>();
//         for (Listing listing : result) {
//             actualTitles.add(listing.getTitle());
//         }
//         assertTrue(actualTitles.containsAll(expectedTitles));
//     }
// }