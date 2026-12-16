package com.decorloop.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.decorloop.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User,Long>,JpaSpecificationExecutor<User> {
    
        // Derived query
    Optional<User> findByEmail(String email);

    // JPQL
    @Query("SELECT u FROM User u WHERE u.city = :city")
    List<User> findUsersByCity(@Param("city") String city);

    // Native SQL
    @Query(
        value = "SELECT * FROM users WHERE role = :role",
        nativeQuery = true
    )
    List<User> findUsersByRole(@Param("role") String role);

    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);


}   
