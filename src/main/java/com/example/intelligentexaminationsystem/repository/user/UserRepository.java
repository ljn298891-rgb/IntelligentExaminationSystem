package com.example.intelligentexaminationsystem.repository.user;

import com.example.intelligentexaminationsystem.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
}
