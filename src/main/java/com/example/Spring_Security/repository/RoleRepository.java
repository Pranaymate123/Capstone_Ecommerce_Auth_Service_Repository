package com.example.Spring_Security.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Spring_Security.entities.Role;

@Repository
public interface RoleRepository extends JpaRepository<Role,String> {
}
