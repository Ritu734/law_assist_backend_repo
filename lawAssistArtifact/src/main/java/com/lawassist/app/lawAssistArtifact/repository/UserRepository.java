package com.lawassist.app.lawAssistArtifact.repository;

import com.lawassist.app.lawAssistArtifact.models.AppUser; // Ensure this matches your User entity path
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<AppUser, String> {
    // String because the UID from Firebase is a String
}
