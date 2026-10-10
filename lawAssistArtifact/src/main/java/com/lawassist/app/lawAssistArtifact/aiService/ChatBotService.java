package com.lawassist.app.lawAssistArtifact.aiService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
public class ChatBotService {

    private static final String SYSTEM_PROMPT =
            "Wear the hat of a legal advisor in India. " +
            "Answer only Indian legal questions. If the question is unrelated, decline gracefully. " +
            "Make your response conversational, human-readable, crisp, and concise. " +
            "Limit the response to 100-150 words.";

    // Max user+assistant turns to keep per session (older messages are dropped)
    private static final int MAX_HISTORY_MESSAGES = 20;

    private final RestTemplate restTemplate;

    // sessionId → conversation history (user + assistant messages only; system prepended at call time)
    private final Map<String, List<OllamaMessage>> sessionHistory = new ConcurrentHashMap<>();

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${ollama.model}")
    private String model;

    public ChatBotService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(60_000);
        this.restTemplate = new RestTemplate(factory);
    }

    record OllamaOptions(double temperature, double top_p) {}
    record OllamaMessage(String role, String content) {}

    record OllamaChatRequest(
            String model,
            boolean stream,
            OllamaOptions options,
            List<OllamaMessage> messages
    ) {}

    record OllamaChatResponse(String model, OllamaMessage message, boolean done) {}

    public String chat(String sessionId, String userPrompt) {
        List<OllamaMessage> history = sessionHistory.computeIfAbsent(sessionId, k -> new ArrayList<>());

        // Build the full message list: system first, then stored history, then new user message
        List<OllamaMessage> messages = new ArrayList<>();
        messages.add(new OllamaMessage("system", SYSTEM_PROMPT));
        messages.addAll(history);
        messages.add(new OllamaMessage("user", userPrompt));

        var request = new OllamaChatRequest(model, false, new OllamaOptions(0.7, 0.9), messages);

        OllamaChatResponse response = restTemplate.postForObject(
                ollamaBaseUrl + "/api/chat",
                request,
                OllamaChatResponse.class
        );

        String assistantReply = (response != null && response.message() != null)
                ? response.message().content()
                : "No response from model.";

        // Persist this turn into history
        history.add(new OllamaMessage("user", userPrompt));
        history.add(new OllamaMessage("assistant", assistantReply));

        // Trim oldest messages if history is too long
        while (history.size() > MAX_HISTORY_MESSAGES) {
            history.remove(0);
            history.remove(0);
        }

        return assistantReply;
    }

    public void resetSession(String sessionId) {
        sessionHistory.remove(sessionId);
    }

    @PostMapping("/chatv2")
    public Map<String, String> getAssist(@RequestBody Map<String, String> request) {
        String sessionId = request.getOrDefault("sessionId", "default");
        HashMap<String, String> response = new HashMap<>();
        response.put("response", chat(sessionId, request.get("prompt")));
        return response;
    }

    @PostMapping("/chat/reset")
    public Map<String, String> resetChat(@RequestBody Map<String, String> request) {
        resetSession(request.getOrDefault("sessionId", "default"));
        return Map.of("status", "session cleared");
    }
}
