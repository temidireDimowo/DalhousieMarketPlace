// package com.dalhousie.dalhousie_marketplace_backend;
// import com.dalhousie.dalhousie_marketplace_backend.model.User;
// import com.dalhousie.dalhousie_marketplace_backend.model.UserPreferences;
// import com.dalhousie.dalhousie_marketplace_backend.repository.UserPreferencesRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
// import com.dalhousie.dalhousie_marketplace_backend.service.UserPreferencesService;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockitoAnnotations;

// import java.util.ArrayList;
// import java.util.Optional;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.Mockito.*;

// public class UserPreferencesServiceTest {
//     @Mock
//     private UserPreferencesRepository userPreferencesRepository;

//     @Mock
//     private UserRepository userRepository;

//     @InjectMocks
//     private UserPreferencesService userPreferencesService;

//     private User user;
//     private UserPreferences userPreferences;

//     @BeforeEach
//     void setUp() {
//         MockitoAnnotations.openMocks(this);

//         // Sample user and preferences
//         user = new User();
//         user.setUserId(1L);

//         userPreferences = new UserPreferences();
//         userPreferences.setUser(user);
//         userPreferences.setReceiveMessages(true);
//         userPreferences.setReceiveItems(false);
//         userPreferences.setReceiveBids(true);
//     }

//     @Test
//     void testGetUserPreferences_UserExists_ReturnsPreferences() {
//         when(userPreferencesRepository.findByUser_UserId(1L)).thenReturn(userPreferences);

//         UserPreferences result = userPreferencesService.getUserPreferences(1L);

//         assertNotNull(result);
//         assertTrue(result.isReceiveMessages());
//         assertFalse(result.isReceiveItems());
//         assertTrue(result.isReceiveBids());
//         verify(userPreferencesRepository, times(1)).findByUser_UserId(1L);
//     }

//     @Test
//     void testGetUserPreferences_UserNotExists_ReturnsNull() {
//         when(userPreferencesRepository.findByUser_UserId(2L)).thenReturn(null);

//         UserPreferences result = userPreferencesService.getUserPreferences(2L);

//         assertNull(result);
//         verify(userPreferencesRepository, times(1)).findByUser_UserId(2L);
//     }

//     @Test
//     void testUpdatePreferences_UserExists_UpdatesPreferences() {
//         UserPreferences newPreferences = new UserPreferences(user, false, true, false, new ArrayList<>());

//         when(userRepository.findById(1L)).thenReturn(Optional.of(user));
//         when(userPreferencesRepository.findByUser_UserId(1L)).thenReturn(userPreferences);

//         userPreferencesService.updatePreferences(1L, newPreferences);

//         assertFalse(userPreferences.isReceiveMessages());
//         assertTrue(userPreferences.isReceiveItems());
//         assertFalse(userPreferences.isReceiveBids());
//         verify(userPreferencesRepository, times(1)).save(userPreferences);
//     }

//     @Test
//     void testUpdatePreferences_UserDoesNotExist_ThrowsException() {
//         UserPreferences newPreferences = new UserPreferences(user, false, true, false, new ArrayList<>());

//         when(userRepository.findById(1L)).thenReturn(Optional.empty());

//         Exception exception = assertThrows(RuntimeException.class, () -> {
//             userPreferencesService.updatePreferences(1L, newPreferences);
//         });

//         assertEquals("User not found", exception.getMessage());
//         verify(userPreferencesRepository, never()).save(any());
//     }

//     @Test
//     void testUpdatePreferences_NewPreferences_CreatesDefault() {
//         UserPreferences newPreferences = new UserPreferences(user, false, false, true, new ArrayList<>());

//         when(userRepository.findById(1L)).thenReturn(Optional.of(user));
//         when(userPreferencesRepository.findByUser_UserId(1L)).thenReturn(null);

//         userPreferencesService.updatePreferences(1L, newPreferences);

//         verify(userPreferencesRepository, times(1)).save(any(UserPreferences.class));
//     }
// }
