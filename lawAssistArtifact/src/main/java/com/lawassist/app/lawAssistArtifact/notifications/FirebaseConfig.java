package com.lawassist.app.lawAssistArtifact.notifications;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

@Profile("!test")
@Configuration
public class FirebaseConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    @PostConstruct
    public void init() {
        if (!FirebaseApp.getApps().isEmpty()) return;

        try {
            InputStream serviceAccount = resolveServiceAccount();
            if (serviceAccount == null) {
                log.warn("Firebase service account not found — push notifications disabled. " +
                         "Set FIREBASE_SERVICE_ACCOUNT_PATH env var to enable.");
                return;
            }

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            FirebaseApp.initializeApp(options);
            log.info("Firebase initialized successfully.");

        } catch (Exception e) {
            log.error("Firebase initialization failed — push notifications disabled.", e);
        }
    }

    private InputStream resolveServiceAccount() throws Exception {
        // 1. External file path via env var (production)
        String externalPath = System.getenv("FIREBASE_SERVICE_ACCOUNT_PATH");
        if (externalPath != null && !externalPath.isBlank()) {
            File file = new File(externalPath);
            if (file.exists()) return new FileInputStream(file);
            log.warn("FIREBASE_SERVICE_ACCOUNT_PATH set but file not found: {}", externalPath);
        }

        // 2. Classpath (local dev — file present but not committed)
        ClassPathResource classPathResource = new ClassPathResource("firebase-service-account.json");
        if (classPathResource.exists()) return classPathResource.getInputStream();

        return null;
    }
}
