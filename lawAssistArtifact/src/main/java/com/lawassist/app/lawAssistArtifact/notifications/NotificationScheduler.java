package com.lawassist.app.lawAssistArtifact.notifications;

import com.lawassist.app.lawAssistArtifact.aiService.NotificationService;
import com.lawassist.app.lawAssistArtifact.models.FCMTokenEntity;
import com.lawassist.app.lawAssistArtifact.models.Story;
import com.lawassist.app.lawAssistArtifact.repository.FCMTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationScheduler {

    private final FCMTokenRepository repository;
    private final NotificationService notificationService;

    public NotificationScheduler(FCMTokenRepository repository,
                                NotificationService notificationService) {
        this.repository = repository;
        this.notificationService = notificationService;
    }

    // Runs every day at 9 AM, 3 PM, 6 PM, 8PM
    @Scheduled(cron = "0 0 9,12,15,18,20 * * ?", zone = "Asia/Kolkata")
    public void sendDailyNotifications() {

        // 1. Get the random story from our new service
        Story randomStory = notificationService.getRandomStory();
        if (randomStory == null) return;

        // 2. Fetch all registered tokens
        List<String> tokens = repository.findAll()
                .stream()
                .map(FCMTokenEntity::getToken)
                .toList();
        // 3. Send the story data via notification
        if (!tokens.isEmpty()) {
            notificationService.sendDailyNotification(tokens, randomStory);
        }
    }
}
