package com.myapp.authservice.repository;

import com.myapp.authservice.entity.User;
import com.myapp.authservice.enums.ROLES;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Integer> {
    Optional<User> findByUsername(String name) throws RuntimeException;
    boolean existsByRole(ROLES role);
}
