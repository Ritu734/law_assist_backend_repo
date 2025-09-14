package com.lawassist.app.lawAssistArtifact.controllers;
import com.lawassist.app.lawAssistArtifact.aiService.OpenAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/chatai")
public class OpenAiController {

    @Autowired
    private OpenAiService openAiService;

    @PostMapping
    public String ask(@RequestBody Map<String, String> request) {
        String prompt = request.get("prompt");
        String encodedPrompt = URLEncoder.encode(prompt, StandardCharsets.UTF_8);
        return openAiService.getChatCompletion(encodedPrompt);
    }
}
