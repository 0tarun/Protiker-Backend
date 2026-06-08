package com.pothikar.protikerbackend.util;

import com.pothikar.protikerbackend.entity.User;
import com.pothikar.protikerbackend.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SessionAuthHelper {

    @Autowired
    private UserRepository userRepository;

    public Optional<User> resolveUser(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findBySessionToken(token.trim());
    }

    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        String sessionHeader = request.getHeader("X-Session-Token");
        if (sessionHeader != null && !sessionHeader.isBlank()) {
            return sessionHeader.trim();
        }
        return null;
    }
}
