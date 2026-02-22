package com.lawassist.app.lawAssistArtifact.controllers;


import com.lawassist.app.lawAssistArtifact.models.FCMTokenEntity;
import com.lawassist.app.lawAssistArtifact.repository.FCMTokenRepository;
import com.lawassist.app.lawAssistArtifact.notifications.FCMTokenRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fcm")
public class FCMTokenController {

    private final FCMTokenRepository repository;

    public FCMTokenController(FCMTokenRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/register")
    public String registerToken(@RequestBody FCMTokenRequest request) {

        repository.findByToken(request.getToken())
                .orElseGet(() -> {
                    FCMTokenEntity entity = new FCMTokenEntity();
                    entity.setToken(request.getToken());
                    return repository.save(entity);
                });

        return "Token saved";
    }
}
