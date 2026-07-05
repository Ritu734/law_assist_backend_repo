package com.lawassist.app.lawAssistArtifact.aiService;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final Client client;

    public GeminiService(@Value("${gemini.api.key:}") String apiKey) {
        String key = apiKey;
        if (key == null || key.isEmpty()) {
            key = System.getenv("GOOGLE_API_KEY");
        }

        if (key != null && !key.isEmpty()) {
            System.setProperty("GOOGLE_API_KEY", key);
        }

        this.client = new Client();
    }

    public String askGemini(String prompt) throws InterruptedException {
        int maxRetries = 5;
        long delayMillis = 2000; // 1 second initial delay

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                GenerateContentResponse response = client.models.generateContent(
                        "gemini-2.5-flash",
                        prompt,
                        null
                );

                System.out.println(response.text());
                return response.text();

            } catch (com.google.genai.errors.ClientException e) {
                if (e.getMessage().contains("429")) {
                    System.out.println("Quota exceeded. Retrying in " + delayMillis/1000 + " seconds...");
                    try {
                        Thread.sleep(delayMillis);
                        delayMillis *= 2; // Double the wait time for next attempt
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    throw e; // If it's not a 429, throw it
                }
            }
        }

        throw new RuntimeException("Failed to get a response from Gemini after " + maxRetries + " attempts.");
    }
}
