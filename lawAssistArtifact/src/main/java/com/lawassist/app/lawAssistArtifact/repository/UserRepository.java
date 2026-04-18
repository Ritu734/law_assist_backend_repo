package com.lawassist.app.lawAssistArtifact.repository;

import com.lawassist.app.lawAssistArtifact.models.AppUser; // Ensure this matches your User entity path
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<AppUser, String> {
    Optional<AppUser> findByEmail(String email);
}
