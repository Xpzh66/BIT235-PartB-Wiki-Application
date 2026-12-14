package com.bit235.wiki.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bit235.wiki.model.Admin;

/**
 * Repository layer for admin accounts.
 * Spring Data generates the queries from the method names, which also means
 * values are passed as bind parameters (no string-concatenated SQL).
 */
public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByUsername(String username);

    boolean existsByUsername(String username);
}
