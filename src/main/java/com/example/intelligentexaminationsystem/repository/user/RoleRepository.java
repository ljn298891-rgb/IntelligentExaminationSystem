package com.example.intelligentexaminationsystem.repository.user;

import com.example.intelligentexaminationsystem.domain.user.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByCode(String code);
}
