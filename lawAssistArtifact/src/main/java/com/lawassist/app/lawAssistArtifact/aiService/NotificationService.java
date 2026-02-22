package com.lawassist.app.lawAssistArtifact.aiService;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.messaging.*;
import com.lawassist.app.lawAssistArtifact.models.Story;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Random;

@Service
public class NotificationService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void sendDailyNotification(List<String> tokens, Story story) {

        // Construct the data payload using the fields from your Story object
        MulticastMessage message = MulticastMessage.builder()
                .setNotification(Notification.builder()
                        .setTitle(story.getTitle())
                        .setBody("Tap to read: " + story.getSource())
                        .build())
                .putData("title", story.getTitle())
                .putData("description", story.getDescription())
                .putData("url", story.getUrl())
                .putData("source", story.getSource())
//                .putData("image", story.getImage() != null ? story.getImage() : "")
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .setNotification(AndroidNotification.builder()
                                .setChannelId("high_importance_channel")
                                .setClickAction("FLUTTER_NOTIFICATION_CLICK")
                                .build())
                        .build())
                .addAllTokens(tokens)
                .build();

        try {
            BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
            System.out.println("Successfully sent " + response.getSuccessCount() + " notifications.");
        } catch (FirebaseMessagingException e) {
            e.printStackTrace();
        }
    }

    public Story getRandomStory() {
        try {
            // "." refers to the directory from which the application was launched
            File rootDir = new File(".");

            // 1. Filter for your story files, excluding the firebase config and system files
            File[] jsonFiles = rootDir.listFiles((dir, name) ->
                    name.endsWith(".json") &&
                            !name.equals("firebase-service-account.json") &&
                            !name.equals("package.json") // exclude if you have frontend files here
            );

            if (jsonFiles == null || jsonFiles.length == 0) {
                System.out.println("No story JSON files found in project root.");
                return null;
            }

            // 2. Select a random file (e.g., trending.json)
            File randomFile = jsonFiles[new Random().nextInt(jsonFiles.length)];

            // 3. FIXED: Using JavaType to bypass TypeReference compiler issues
            JavaType listType = objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, Story.class);

            List<Story> stories = objectMapper.readValue(randomFile, listType);

            if (stories == null || stories.isEmpty()) return null;

            // 4. Return one random story from the chosen file
            return stories.get(new Random().nextInt(stories.size()));

        } catch (IOException e) {
            System.err.println("Critical error reading story files: " + e.getMessage());
            return null;
        }
    }
}
