package com.lawassist.app.lawAssistArtifact.aiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class OpenAiService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Value("${openai.api.key}")
    private String openaiKey;

    public String getChatCompletion(String prompt) {
        String url = "https://api.openai.com/v1/chat/completions";
                HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openaiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "gpt-5");

        String dynamicPrompt = prompt + "\n\nCurrent timestamp: " + System.currentTimeMillis();
        requestBody.put("messages", new Object[]{ Map.of("role", "user", "content", dynamicPrompt) });

//        requestBody.put("temperature", 0.3);
//        requestBody.put("max_completion_tokens", 800);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

        try {
            JsonNode jsonNode = objectMapper.readTree(response.getBody());
            return jsonNode.get("choices").get(0).get("message").get("content").asText();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error parsing OpenAI response.";
        }
    }
}
