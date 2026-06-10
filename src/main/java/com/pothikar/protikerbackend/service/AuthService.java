package com.pothikar.protikerbackend.service;

import com.pothikar.protikerbackend.dto.AuthResponse;
import com.pothikar.protikerbackend.dto.LoginRequest;
import com.pothikar.protikerbackend.dto.RegisterRequest;
import com.pothikar.protikerbackend.entity.User;
import com.pothikar.protikerbackend.enums.Language;
import com.pothikar.protikerbackend.enums.Role;
import com.pothikar.protikerbackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // new user registration
    // email duplicate check -> password hash -> user information save -> session token return
    public AuthResponse register(RegisterRequest request) {
        // Duplicate email check
        Optional<User> existing = userRepository.findByEmail(request.getEmail());
        if (existing.isPresent()) {
            return AuthResponse.error("এই ইমেইল ইতিমধ্যে ব্যবহৃত হচ্ছে।");
        }

        // new user create
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setDivision(request.getDivision());
        user.setRole(mapRole(request.getRole()));
        user.setPreferredLanguage(Language.BN);
        user.setRegistered(true);
        user.setActive(true);

        if (request.getSessionToken() != null && !request.getSessionToken().isBlank()) {
            String token = request.getSessionToken().trim();
            if (userRepository.findBySessionToken(token).isPresent()) {
                user.setSessionToken(UUID.randomUUID().toString());
            } else {
                user.setSessionToken(token);
            }
        } else {
            user.setSessionToken(UUID.randomUUID().toString());
        }

        User saved = userRepository.save(user);

        return AuthResponse.success(
                saved.getId(),
                saved.getSessionToken(),
                saved.getName(),
                saved.getEmail(),
                saved.getRole().name()
        );
    }


    //  user login
    //  search by password using email → password varified → new session generate

    public AuthResponse login(LoginRequest request) {
        Optional<User> optUser = userRepository.findByEmail(request.getEmail());
        if (optUser.isEmpty()) {
            return AuthResponse.error("ইমেইল বা পাসওয়ার্ড সঠিক নয়।");
        }

        User user = optUser.get();

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            return AuthResponse.error("ইমেইল বা পাসওয়ার্ড সঠিক নয়।");
        }

        // new session generator
        user.setSessionToken(UUID.randomUUID().toString());
        userRepository.save(user);

        return AuthResponse.success(
                user.getId(),
                user.getSessionToken(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }


     // Maps the role string coming from the frontend to an enum.
     // Frontend sends: citizen, ngo_worker, law_student, researcher

    private Role mapRole(String role) {
        if (role == null || role.isBlank()) {
            return Role.CITIZEN;
        }
        try {
            return Role.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Role.CITIZEN;
        }
    }


     // Get currently logged-in user by session token.

    public AuthResponse getCurrentUser(String token) {
        Optional<User> optUser = userRepository.findBySessionToken(token);
        if (optUser.isEmpty()) {
            return AuthResponse.error("অসৎ অথবা মেয়াদোত্তীর্ণ সেশন।");
        }
        User user = optUser.get();
        return AuthResponse.success(
                user.getId(),
                user.getSessionToken(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
