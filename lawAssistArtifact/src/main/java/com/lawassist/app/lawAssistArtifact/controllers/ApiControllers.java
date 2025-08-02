package com.lawassist.app.lawAssistArtifact.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lawassist.app.lawAssistArtifact.aiService.GeminiService;
import com.lawassist.app.lawAssistArtifact.fileService.FileStorageService;
import com.lawassist.app.lawAssistArtifact.models.Story;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;

import java.nio.file.Path;
import java.nio.file.Paths;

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
        if (!Files.exists(filePath) || Files.readString(filePath).isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on trending legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source. + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "trending.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            String cleanJson = Files.readString(filePath);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
            });
        }
    }

    @GetMapping("/constitutional")
    public List<Story> getConstitutional() throws IOException {
        Path filePath = Paths.get("constitutional.json");
        if (!Files.exists(filePath) || Files.readString(filePath).isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on constitutional rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "constitutional.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            String cleanJson = Files.readString(filePath);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(cleanJson, new TypeReference<List<Story>>() {
            });
        }
    }

    @GetMapping("/consumer")
    public List<Story> getConsumer() throws IOException {
        Path filePath = Paths.get("consumer.json");
        if (!Files.exists(filePath) || Files.readString(filePath).isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on consumer legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "consumer.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            String jsonContent = Files.readString(filePath);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonContent, new TypeReference<List<Story>>() {
            });
        }
    }

    @GetMapping("/women")
    public List<Story> getWomen() throws IOException {
        Path filePath = Paths.get("women_rights.json");
        if (!Files.exists(filePath) || Files.readString(filePath).isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on women's rights rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "women_rights.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            String jsonContent = Files.readString(filePath);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonContent, new TypeReference<List<Story>>() {
            });
        }
    }

    @GetMapping("/employment")
    public List<Story> getEmployment() throws IOException {
        Path filePath = Paths.get("employment.json");
        if (!Files.exists(filePath) || Files.readString(filePath).isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on employment legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "employment.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            String jsonContent = Files.readString(filePath);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonContent, new TypeReference<List<Story>>() {
            });
        }
    }

    @GetMapping("/family")
    public List<Story> getFamily() throws IOException {
        Path filePath = Paths.get("family.json");
        if (!Files.exists(filePath) || Files.readString(filePath).isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on family legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "family.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            String jsonContent = Files.readString(filePath);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonContent, new TypeReference<List<Story>>() {
            });
        }
    }

    @GetMapping("/civil")
    public List<Story> getCivil() throws IOException {
        Path filePath = Paths.get("civil.json");
        if (!Files.exists(filePath) || Files.readString(filePath).isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on civil legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "civil.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            String jsonContent = Files.readString(filePath);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonContent, new TypeReference<List<Story>>() {
            });
        }
    }

    @GetMapping("/digital")
    public List<Story> getDigital() throws IOException {
        Path filePath = Paths.get("digital.json");
        if (!Files.exists(filePath) || Files.readString(filePath).isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on digital legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source. + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "digital.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            String jsonContent = Files.readString(filePath);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonContent, new TypeReference<List<Story>>() {
            });
        }
    }

    @GetMapping("/criminal")
    public List<Story> getCriminal() throws IOException {
        Path filePath = Paths.get("criminal.json");
        if (!Files.exists(filePath) || Files.readString(filePath).isEmpty()) {
            String jsonResponse = new GeminiService().askGemini("give me 50 stories on criminal legal rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source + ipc section tags. For each, give me the output in a JSON object with the keys 'title', 'description', 'source' and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                new FileStorageService().saveJsonToFile(cleanJson, "criminal.json");
                String jsonContent1 = Files.readString(filePath);
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(jsonContent1, new TypeReference<List<Story>>() {});
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        } else {
            String jsonContent = Files.readString(filePath);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonContent, new TypeReference<List<Story>>() {
            });
        }
    }
}
