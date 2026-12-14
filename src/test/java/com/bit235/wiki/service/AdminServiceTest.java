package com.bit235.wiki.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.AdminRepository;

/**
 * Tests the login logic of AdminService.
 * These are the most important tests in the application: if password checking is
 * wrong, the admin area is either open to everybody or closed to everybody.
 */
@SpringBootTest
@Transactional
class AdminServiceTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AdminRepository adminRepository;

    @Test
    void passwordIsStoredAsHashAndCorrectPasswordLogsIn() {
        // Arrange
        Admin created = adminService.register("wikiadmin", "secret123", "secret123");

        // The database must not contain the clear-text password
        assertThat(created.getPasswordHash()).isNotEqualTo("secret123");
        assertThat(created.getPasswordHash()).startsWith("$2");

        // Act
        Optional<Admin> result = adminService.authenticate("wikiadmin", "secret123");

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("wikiadmin");
    }

    @Test
    void wrongPasswordIsRejected() {
        adminService.register("wikiuser", "correct-horse", "correct-horse");

        assertThat(adminService.authenticate("wikiuser", "wrong-password")).isEmpty();
        assertThat(adminService.authenticate("wikiuser", "")).isEmpty();
        assertThat(adminService.authenticate("nobody", "correct-horse")).isEmpty();
    }

    @Test
    void duplicateUsernameIsRejected() {
        adminService.register("duplicate", "password1", "password1");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> adminService.register("duplicate", "password2", "password2"));

        assertThat(error.getMessage()).contains("already registered");
        assertThat(adminRepository.findByUsername("duplicate")).isPresent();
    }

    @Test
    void testAccountFromTheBriefExistsWithHashedPassword() {
        // DataInitializer creates the username "1" with password "1"
        Admin testAccount = adminRepository.findByUsername("1").orElseThrow();

        assertThat(testAccount.getPasswordHash()).isNotEqualTo("1");
        assertThat(adminService.authenticate("1", "1")).isPresent();
    }
}
