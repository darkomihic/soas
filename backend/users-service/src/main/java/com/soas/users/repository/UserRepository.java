package com.soas.users.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.soas.lib.security.Role;
import com.soas.users.model.User;

public interface UserRepository extends JpaRepository<User, Long>{
    
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);
}
