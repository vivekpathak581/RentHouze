
package com.renthouze.user.repository;

import com.renthouze.user.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    // Find a user using their email address
    Optional<User> findByEmail(String email);

    // Check whether an email address already exists
    boolean existsByEmail(String email);

}
