package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.model.UserPreferences;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserPreferencesRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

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
            existingPreferences = new UserPreferences(user, true, true, true, new ArrayList<>());
        }

        existingPreferences.setReceiveMessages(preferences.isReceiveMessages());
        existingPreferences.setReceiveItems(preferences.isReceiveItems());
        existingPreferences.setReceiveBids(preferences.isReceiveBids());
        if (preferences.getKeywords() != null) {
            existingPreferences.setKeywords(preferences.getKeywords());
        }
        userPreferencesRepository.save(existingPreferences);
    }

    // Add keyword
    public void addKeyword(Long userId, String keyword) {
        UserPreferences preferences = userPreferencesRepository.findByUser_UserId(userId);
        if (preferences != null && keyword != null && !keyword.trim().isEmpty()) {
            preferences.getKeywords().add(keyword.trim());
            userPreferencesRepository.save(preferences);
        }
    }

    // Remove keyword
    public void removeKeyword(Long userId, String keyword) {
        UserPreferences preferences = userPreferencesRepository.findByUser_UserId(userId);
        if (preferences != null) {
            preferences.getKeywords().removeIf(k -> k.equalsIgnoreCase(keyword));
            userPreferencesRepository.save(preferences);
        }
    }

}
