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

    /**
     * নতুন ইউজার রেজিস্ট্রেশন।
     * ইমেইল ডুপ্লিকেট চেক → পাসওয়ার্ড হ্যাশ → ইউজার সেভ → সেশন টোকেন রিটার্ন।
     */
    public AuthResponse register(RegisterRequest request) {
        // ডুপ্লিকেট ইমেইল চেক
        Optional<User> existing = userRepository.findByEmail(request.getEmail());
        if (existing.isPresent()) {
            return AuthResponse.error("এই ইমেইল ইতিমধ্যে ব্যবহৃত হচ্ছে।");
        }

        // নতুন ইউজার তৈরি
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
            user.setSessionToken(request.getSessionToken().trim());
        } else {
            user.setSessionToken(UUID.randomUUID().toString());
        }

        User saved = userRepository.save(user);

        return AuthResponse.success(
                saved.getSessionToken(),
                saved.getName(),
                saved.getEmail(),
                saved.getRole().name()
        );
    }

    /**
     * ইউজার লগইন।
     * ইমেইল দিয়ে ইউজার খুঁজে → পাসওয়ার্ড ভেরিফাই → নতুন সেশন টোকেন জেনারেট।
     */
    public AuthResponse login(LoginRequest request) {
        Optional<User> optUser = userRepository.findByEmail(request.getEmail());
        if (optUser.isEmpty()) {
            return AuthResponse.error("ইমেইল বা পাসওয়ার্ড সঠিক নয়।");
        }

        User user = optUser.get();

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            return AuthResponse.error("ইমেইল বা পাসওয়ার্ড সঠিক নয়।");
        }

        // নতুন সেশন টোকেন জেনারেট
        user.setSessionToken(UUID.randomUUID().toString());
        userRepository.save(user);

        return AuthResponse.success(
                user.getSessionToken(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    /**
     * ফ্রন্টএন্ড থেকে আসা role string কে enum-এ ম্যাপ করে।
     * Frontend sends: citizen, ngo_worker, law_student, researcher
     */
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

    /**
     * Get currently logged-in user by session token.
     */
    public AuthResponse getCurrentUser(String token) {
        Optional<User> optUser = userRepository.findBySessionToken(token);
        if (optUser.isEmpty()) {
            return AuthResponse.error("অসৎ অথবা মেয়াদোত্তীর্ণ সেশন।");
        }
        User user = optUser.get();
        return AuthResponse.success(
                user.getSessionToken(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
