package com.lawassist.app.lawAssistArtifact.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lawassist.app.lawAssistArtifact.aiService.GeminiService;
import com.lawassist.app.lawAssistArtifact.fileService.FileStorageService;
import com.lawassist.app.lawAssistArtifact.models.Story;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.time.Instant;
import java.util.Map;

@RestController
public class ApiControllers {

    @GetMapping("/feed")
    public List<Story> getFeed() throws IOException {
        Path filePath = Paths.get("women_rights.json");
        String jsonContent = Files.readString(filePath);
        if (jsonContent.isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on Women’s rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source. For each, give me the output in a JSON object with the keys 'title', 'description', and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                new FileStorageService().saveJsonToFile(jsonResponse, "women_rights.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonContent, new TypeReference<List<Story>>() {});
        }
    }

    @GetMapping("/trending")
    public List<Story> getTrending() throws IOException {
        Path filePath = Paths.get("trending.json");
        String cleanJson = Files.readString(filePath);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
        });
    }

    @GetMapping("/constitutional")
    public List<Story> getConstitutional() throws IOException {
        Path filePath = Paths.get("constitutional.json");
        String cleanJson = Files.readString(filePath);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
        });
    }

    @GetMapping("/consumer")
    public List<Story> getConsumer() throws IOException {
        Path filePath = Paths.get("consumer.json");
        String cleanJson = Files.readString(filePath);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
        });
    }

    @GetMapping("/women")
    public List<Story> getWomen() throws IOException {
        Path filePath = Paths.get("women_rights.json");
        String cleanJson = Files.readString(filePath);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
        });
    }

    @GetMapping("/employment")
    public List<Story> getEmployment() throws IOException {
        Path filePath = Paths.get("employment.json");
        String cleanJson = Files.readString(filePath);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
        });
    }

    @GetMapping("/family")
    public List<Story> getFamily() throws IOException {
        Path filePath = Paths.get("family.json");
        String cleanJson = Files.readString(filePath);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
        });
    }

    @GetMapping("/civil")
    public List<Story> getCivil() throws IOException {
        Path filePath = Paths.get("civil.json");
        String cleanJson = Files.readString(filePath);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
        });
    }

    @GetMapping("/digital")
    public List<Story> getDigital() throws IOException {
        Path filePath = Paths.get("digital.json");
        String cleanJson = Files.readString(filePath);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
        });
    }

    @GetMapping("/criminal")
    public List<Story> getCriminal() throws IOException {
        Path filePath = Paths.get("criminal.json");
        String cleanJson = Files.readString(filePath);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
        });
    }

    @PostMapping("/chat")
    public HashMap<String, String> getAssist(@RequestBody Map<String, String> request)  {
        String prompt = request.get("prompt");
        String promptResponse = new GeminiService().askGemini("Wear the hat of legal advisor in india and answer this" + prompt);
        HashMap<String, String> response = new HashMap<>();
        response.put("response", promptResponse);
        return response;
    }

    @GetMapping("/updateAll")
    public HashMap<String, Boolean> updateAll() {
        try {
            updateDigital();
            updateCivil();
            updateCriminal();
            updateConstitutional();
            updateConsumer();
            updateEmployment();
            updateFamily();
            updateTrending();
            updateWomen();
            String filename = "lastUpdateDate.txt";
            Instant currentDate = Instant.now();
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(currentDate.toString());
                System.out.println("Date saved: " + currentDate);
            } catch (IOException e) {
                e.printStackTrace();
            }
            HashMap<String, Boolean> response = new HashMap<>();
            response.put("success", true);
            return response;
        } catch (IOException e) {
            HashMap<String, Boolean> response = new HashMap<>();
            response.put("success", false);
            return response;
        }

    }

    @GetMapping("/checkReset")
    public HashMap<String, String> checkReset() {
        String filename = "lastUpdateDate.txt";  // Path to the file
        HashMap<String, String> response = new HashMap<>();

        try {
            // Read all content from the file
            String content = new String(Files.readAllBytes(Paths.get(filename))).trim();

            // Parse it as an Instant
            Instant savedInstant = Instant.parse(content);

            System.out.println("Saved Instant: " + savedInstant);
            response.put("resetDate", savedInstant.toString());
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            response.put("resetDate", "error_reading_file");
        } catch (Exception e) {
            System.err.println("Invalid date format: " + e.getMessage());
            response.put("resetDate", "invalid_date_format");
        }

        return response;

    }

    private void updateCriminal() throws IOException {
        Path filePath = Paths.get("criminal.json");
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on criminal legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "criminal.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        }

    private void updateDigital() throws IOException {
        Path filePath = Paths.get("digital.json");
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on digital legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source. + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "digital.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    private void updateCivil() throws IOException {
        Path filePath = Paths.get("civil.json");
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on civil legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "civil.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    private void updateWomen() throws IOException {
        Path filePath = Paths.get("women_rights.json");
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on women's rights rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "women_rights.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    private void updateTrending() throws IOException {
        Path filePath = Paths.get("trending.json");
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on trending legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source. + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "trending.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    private void updateConstitutional() throws IOException {
        Path filePath = Paths.get("constitutional.json");
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on constitutional rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "constitutional.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    private void updateFamily() throws IOException {
        Path filePath = Paths.get("family.json");
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on family legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "family.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    private void updateEmployment() throws IOException {
        Path filePath = Paths.get("employment.json");
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on employment legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "employment.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    private void updateConsumer() throws IOException {
        Path filePath = Paths.get("consumer.json");
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on consumer legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "consumer.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        }
    }
