package com.example.TaskManager.repository;


import com.example.TaskManager.models.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Integer> {
    public AppUser findByEmail(String email);

    Optional<AppUser> findById(Long id);
}
