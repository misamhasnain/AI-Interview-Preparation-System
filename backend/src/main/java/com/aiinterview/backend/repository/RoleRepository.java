package com.aiinterview.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aiinterview.backend.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Byte> {

    Optional<Role> findByName(String name);
}