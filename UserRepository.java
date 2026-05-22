package com.edugrade.repository;

import com.edugrade.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * UserRepository — Spring Data JPA auto-generates all SQL.
 * No boilerplate needed; just declare method signatures.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Find a user by email (used during login) */
    Optional<User> findByEmail(String email);

    /** Check if an email is already registered */
    boolean existsByEmail(String email);

    /** Get all users with a specific role (e.g. fetch all STUDENT users) */
    List<User> findByRole(User.Role role);
}
