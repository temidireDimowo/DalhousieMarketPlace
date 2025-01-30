package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private static final String DAL_EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@dal\\.ca$";

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String register(User user) {
        if (isValidDalEmail(user.getEmail())) {
            return "Only Dalhousie emails (dal.ca) are allowed";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "User registered successfully";
    }

    public boolean authenticate(String email, String password) {
        if (isValidDalEmail(email)) {
            return false;
        }
        Optional<User> user = userRepository.findByEmail(email);
        return user.isPresent() && passwordEncoder.matches(password, user.get().getPassword());
    }

    private boolean isValidDalEmail(String email) {
        return !Pattern.matches(DAL_EMAIL_REGEX, email);
    }
}
