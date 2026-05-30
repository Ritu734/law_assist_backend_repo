package com.lawassist.app.lawAssistArtifact.aiService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
public class ChatBotService {

    private final ChatClient chatClient;

    // Spring Boot will automatically inject the ChatClient.Builder
    public ChatBotService(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("Wear the hat of a legal advisor in India. " +
                        "`Answer only Indian legal questions. If the question is unrelated, decline gracefully. " +
                        "Make your response conversational, human-readable, crisp, and concise. " +
                        "Limit the response to 100-150 words.")
                .build();
    }

    @PostMapping("/chatv2")
    public Map<String, String> getAssist(@RequestBody Map<String, String> request) {
        String userPrompt = request.get("prompt");

        // Call Groq via Spring AI
        String promptResponse = this.chatClient.prompt()
                .user(userPrompt)
                .call()
                .content();

        // Return as HashMap to match your client-side expectation
        HashMap<String, String> response = new HashMap<>();
        response.put("response", promptResponse);
        return response;
    }
}