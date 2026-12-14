package com.bit235.wiki.service;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.AdminRepository;

/**
 * Service layer for administrator accounts.
 *
 * Responsibilities:
 *  - hash a new password before it is saved (clear text never reaches the database)
 *  - check a submitted password against the stored hash during login
 */
@Service
public class AdminService {

    /** Minimum characters accepted for a new admin password. */
    public static final int MIN_PASSWORD_LENGTH = 4;

    private final AdminRepository adminRepository;

    /**
     * BCrypt is a slow, salted hashing algorithm, so two admins with the same
     * password still store different hashes. A single shared encoder instance is
     * enough for this application.
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    /**
     * Checks a login attempt.
     *
     * @return the matching admin when the username exists and the password matches its hash
     */
    @Transactional(readOnly = true)
    public Optional<Admin> authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }
        return adminRepository.findByUsername(username.trim())
                // matches() hashes the submitted value and compares it with the stored hash
                .filter(admin -> passwordEncoder.matches(rawPassword, admin.getPasswordHash()));
    }

    /**
     * Registers a new administrator. Used by the Register button on the login page.
     *
     * @throws IllegalArgumentException when the input is invalid or the username is taken
     */
    @Transactional
    public Admin register(String username, String rawPassword, String confirmPassword) {
        String cleanUsername = username == null ? "" : username.trim();
        if (cleanUsername.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters long.");
        }
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
        }
        if (!rawPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("The two passwords do not match.");
        }
        if (adminRepository.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException("That username is already registered.");
        }
        Admin admin = new Admin(cleanUsername, passwordEncoder.encode(rawPassword));
        return adminRepository.save(admin);
    }

    /** Creates a hashed admin record, used by the data seeder and by the tests. */
    @Transactional
    public Admin createWithHashedPassword(String username, String rawPassword) {
        return adminRepository.save(new Admin(username, passwordEncoder.encode(rawPassword)));
    }
}
