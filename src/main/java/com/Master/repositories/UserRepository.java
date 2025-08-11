package com.Master.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.Master.models.Users;

public interface UserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByEmailIgnoreCase(String email);

    Optional<Users> findByUsername(String username);

    // New method for searching usernames containing substring (case insensitive)
    @Query("SELECT u FROM Users u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :usernamePart, '%'))")
    List<Users> findByUsernameContainingIgnoreCase(@Param("usernamePart") String usernamePart);

}
