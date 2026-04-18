package com.lawassist.app.lawAssistArtifact.controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lawassist.app.lawAssistArtifact.aiService.GeminiService;
import com.lawassist.app.lawAssistArtifact.aiService.OpenAiService;
import com.lawassist.app.lawAssistArtifact.fileService.FileStorageService;
import com.lawassist.app.lawAssistArtifact.models.Story;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
public class ApiControllers {

    @GetMapping("/feed")
    public List<Story> getFeed() throws IOException, InterruptedException {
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

    @GetMapping("/renting")
    public List<Story> getRenting() throws IOException {
        Path filePath = Paths.get("renting.json");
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
    public HashMap<String, String> getAssist(@RequestBody Map<String, String> request) throws InterruptedException {
        String prompt = request.get("prompt");
        String promptResponse = new GeminiService().askGemini("Wear the hat of legal advisor in india and answer this" + prompt + "make you response conversational and human readable. Make it bit crisp and concise. Limit the words to be around 100-150. Answer only legal india related question, otherwise decline gracefully.");
        HashMap<String, String> response = new HashMap<>();
        response.put("response", promptResponse);
        return response;
    }

    @GetMapping("/updateAll")
    public HashMap<String, Boolean> updateAll() {
        try {
            updateDigital();
            updateRenting();
            Thread.sleep(2000);
            updateCivil();
            updateCriminal();
            Thread.sleep(2000);
            updateConstitutional();
            updateConsumer();
            Thread.sleep(2000);
            updateEmployment();
            updateFamily();
            Thread.sleep(2000);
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
        } catch (IOException | InterruptedException e) {
            HashMap<String, Boolean> response = new HashMap<>();
            response.put("success", false);
            return response;
        }

    }

    @GetMapping("/details")
    public Map<String, String> getLegalDetails(@RequestParam String section) throws IOException, InterruptedException {
        String cacheKey = normalizeSection(section);
        Path cachePath = Paths.get("legal_cache", cacheKey + ".html");

        Files.createDirectories(cachePath.getParent());

        if (Files.exists(cachePath)) {
            return Collections.singletonMap("content", Files.readString(cachePath));
        }

        // 4. If not in cache, call Gemini
        String prompt = String.format(
                "Assume that you are providing legal official source information from official sources in India, " +
                        "information should be latest, be as descriptive as possible like an official source. " +
                        "Explain %s in detail. Use high-quality HTML formatting. Use <h3> for the title, " +
                        "<strong> for key terms, and <ul> with <li> for punishments and exceptions. " +
                        "Return ONLY the HTML string, no markdown code blocks.", section);

        String htmlResponse = new GeminiService().askGemini(prompt);

        Files.writeString(cachePath, htmlResponse);
        return Collections.singletonMap("content", htmlResponse);
    }

    private String normalizeSection(String input) {
        if (input == null || input.isEmpty()) return "unknown";

        String lowerInput = input.toLowerCase();
        String type = "";
        String sectionNumber = "";

        // 1. Extract the Law Type (IPC, BNS, or BNC)
        if (lowerInput.contains("ipc")) {
            type = "ipc";
        } else if (lowerInput.contains("bns") || lowerInput.contains("bnc")) {
            type = "bns"; // Normalizing BNC to BNS for consistency
        }

        // 2. Extract only the digits (Section Number)
        // This regex finds the first sequence of numbers in the string
        Pattern digitPattern = Pattern.compile("\\d+");
        Matcher matcher = digitPattern.matcher(lowerInput);
        if (matcher.find()) {
            sectionNumber = matcher.group();
        }

        // 3. Construct the strict key
        if (!type.isEmpty() && !sectionNumber.isEmpty()) {
            return type + "_" + sectionNumber; // Returns "ipc_302" or "bns_103"
        }

        // Fallback for non-standard queries (e.g., "Constitution Article 21")
        return lowerInput.replaceAll("[^a-z0-9]", "_");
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

    void updateCriminal() throws IOException, InterruptedException {
        Path filePath = Paths.get("criminal.json");
        String prompt = "Give me 50 stories on criminal legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section." +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news links must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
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

    void updateDigital() throws IOException, InterruptedException {
        Path filePath = Paths.get("digital.json");
        String prompt = "Give me 50 stories on digital legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story. " +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section." +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news links must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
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

    void updateRenting() throws IOException, InterruptedException {
        Path filePath = Paths.get("renting.json");
        String prompt = "Give me 50 stories on renting legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story. " +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section. " +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
        try {
            String cleanJson = jsonResponse
                    .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                    .replaceFirst("\\s*```$", "");
            new FileStorageService().saveJsonToFile(cleanJson, "renting.json");
        } catch (IOException e) {
            e.printStackTrace();
            // Handle the exception, e.g., log an error or retry
            throw new RuntimeException("Failed to read stories.json", e);
        }
    }

    void updateCivil() throws IOException, InterruptedException {
        Path filePath = Paths.get("civil.json");
        String prompt = "Give me 50 stories on civil legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section." +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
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

    void updateWomen() throws IOException, InterruptedException {
        Path filePath = Paths.get("women_rights.json");
        String prompt = "Give me 50 stories on women legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story. " +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section." +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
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

    void updateTrending() throws IOException, InterruptedException {
        Path filePath = Paths.get("trending.json");
        String prompt = "Give me 50 stories on trending legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story. " +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section." +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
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

    void updateConstitutional() throws IOException, InterruptedException {
        Path filePath = Paths.get("constitutional.json");
        String prompt = "Give me 50 stories on constitutional legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story. " +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section." +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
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

    void updateFamily() throws IOException, InterruptedException {
        Path filePath = Paths.get("family.json");
        String prompt = "Give me 50 stories on family legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story. " +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section." +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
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

    void updateEmployment() throws IOException, InterruptedException {
        Path filePath = Paths.get("employment.json");
        String prompt = "Give me 50 stories on employment legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story. " +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section." +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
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

    void updateConsumer() throws IOException, InterruptedException {
        Path filePath = Paths.get("consumer.json");
        String prompt = "Give me 50 stories on consumer legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (60–80 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon. Read More Link: Provide a valid working news link to read more about the story. " +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section." +
                "Output: JSON array with keys: title, description, url, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content";
            String jsonResponse = new GeminiService().askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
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

    @Autowired
    private OpenAiService openAiService;
    }
