package com.lawassist.app.lawAssistArtifact.aiService;

import com.google.genai.Client;
import com.google.genai.errors.ApiException;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.rmi.ServerException;

@Service
public class GeminiService {

    private final Client client = new Client();

    public String askGemini(String prompt) throws InterruptedException {
        int maxRetries = 5;
        long delayMillis = 1000; // 1 second initial delay

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                GenerateContentResponse response = client.models.generateContent(
                        "gemini-2.5-flash",
                        prompt,
                        null
                );

                System.out.println(response.text());
                return response.text();

            } catch (RuntimeException e) {
                String message = e.getMessage() != null ? e.getMessage() : "";

                if ((message.contains("503") || message.contains("429") || message.contains("Service Unavailable"))
                        && attempt < maxRetries) {
                    System.err.println("Attempt " + attempt + " failed. Retrying in " + delayMillis / 1000 + " seconds...");
                    Thread.sleep(delayMillis);
                    delayMillis *= 2; // exponential backoff
                } else {
                    throw e; // unrecoverable error or max retries reached
                }
            }
        }

        throw new RuntimeException("Failed to get a response from Gemini after " + maxRetries + " attempts.");
    }
}
