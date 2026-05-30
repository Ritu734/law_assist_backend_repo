package com.lawassist.app.lawAssistArtifact.controllers;
import com.lawassist.app.lawAssistArtifact.aiService.GeminiService;
import com.lawassist.app.lawAssistArtifact.aiService.OpenAiService;
import com.lawassist.app.lawAssistArtifact.fileService.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.HashMap;

@Component
public class CronJob {
    // Runs every 12 hours at minute 0
    @Scheduled(fixedRate = 12 * 60 * 60 * 1000)
    public void runEveryHour() throws InterruptedException {
        System.out.println("Running job 12 every hours: " + java.time.LocalDateTime.now());
        updateAll();
    }

    public void updateAll() throws InterruptedException {
        try {
            apiControllers.updateDigital();
            apiControllers.updateRenting();
            Thread.sleep(2000);
            apiControllers.updateCivil();
            apiControllers.updateCriminal();
            Thread.sleep(2000);
            apiControllers.updateConstitutional();
            apiControllers.updateConsumer();
            Thread.sleep(2000);
            apiControllers.updateEmployment();
            apiControllers.updateFamily();
            Thread.sleep(2000);
            apiControllers.updateTrending();
            apiControllers.updateWomen();
            Thread.sleep(2000);
            apiControllers.updateGender();
            String filename = "lastUpdateDate.txt";
            Instant currentDate = Instant.now();
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(currentDate.toString());
                System.out.println("Date saved: " + currentDate);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Autowired
    private ApiControllers apiControllers;
}
