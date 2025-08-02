package com.lawassist.app.lawAssistArtifact.aiService;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final Client client = new Client();

    public String askGemini(String prompt) {
        GenerateContentResponse response;
        try (Client client = new Client()) {
            response = client.models.generateContent(
                    "gemini-2.5-flash",
                    prompt,
                    null);
        }

        System.out.println(response.text());
        return response.text();
    }
}
