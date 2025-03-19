package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.model.UserPreferences;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserPreferencesRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserPreferencesService {
    @Autowired
    private UserPreferencesRepository userPreferencesRepository;

    @Autowired
    private UserRepository userRepository;

    public UserPreferences getUserPreferences(Long userId) {
        return userPreferencesRepository.findByUser_UserId(userId);
    }

    public void updatePreferences(Long userId, UserPreferences preferences) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        UserPreferences existingPreferences = userPreferencesRepository.findByUser_UserId(userId);
        if (existingPreferences == null) {
            existingPreferences = new UserPreferences(user, true, true, true);
        }

        existingPreferences.setReceiveMessages(preferences.isReceiveMessages());
        existingPreferences.setReceiveItems(preferences.isReceiveItems());
        existingPreferences.setReceiveBids(preferences.isReceiveBids());

        userPreferencesRepository.save(existingPreferences);
    }
}
