package com.lawassist.app.lawAssistArtifact.repository;

import com.lawassist.app.lawAssistArtifact.models.FCMTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FCMTokenRepository extends JpaRepository<FCMTokenEntity, Long> {

    Optional<FCMTokenEntity> findByToken(String token);
}
