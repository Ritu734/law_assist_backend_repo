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

    @Autowired
    private GeminiService geminiService;

    @Autowired
    private OpenAiService openAiService;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/feed")
    public List<Story> getFeed() throws IOException, InterruptedException {
        Path filePath = Paths.get("women_rights.json");
        String jsonContent = Files.readString(filePath);
        if (jsonContent.isEmpty()) {
            String jsonResponse = geminiService.askGemini("give me 50 stories on Women’s rights in india in below format:\n" +
                    "Headline: Clear, catchy title\n" +
                    "Summary (80–100 words): Write a simplified, human-readable version of the law or update. Avoid jargon.\n" +
                    "Read More Link: Link to the official source. For each, give me the output in a JSON object with the keys 'title', 'description', and 'url' pure valid json format without any leading trailing quotes or any redundant text before json start, don't indicate ```json");
            try {
                fileStorageService.saveJsonToFile(jsonResponse, "women_rights.json");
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

    @GetMapping("/gender")
    public List<Story> getGender() throws IOException {
        Path filePath = Paths.get("gender_rights.json");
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
        String promptResponse = geminiService.askGemini("Wear the hat of legal advisor in india and answer this" + prompt + "make you response conversational and human readable. Make it bit crisp and concise. Limit the words to be around 100-150. Answer only legal india related question, otherwise decline gracefully.");
        HashMap<String, String> response = new HashMap<>();
        response.put("response", promptResponse);
        return response;
    }

    @GetMapping("/updateAll")
    public HashMap<String, Boolean> updateAll() {
        new Thread(() -> {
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
                Thread.sleep(2000);
                updateGender();
                String filename = "lastUpdateDate.txt";
                Instant currentDate = Instant.now();
                try (FileWriter writer = new FileWriter(filename)) {
                    writer.write(currentDate.toString());
                    System.out.println("Date saved: " + currentDate);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                System.out.println("updateAll completed successfully.");
            } catch (IOException | InterruptedException e) {
                System.err.println("updateAll failed: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();

        HashMap<String, Boolean> response = new HashMap<>();
        response.put("started", true);
        return response;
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

        String htmlResponse = geminiService.askGemini(prompt);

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
        String prompt = "Give me 50 useful stories on criminal legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section only without describing it" +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "Make sure the title of the is catchy like these examples: Pulled over for a 'Broken Taillight'? When a police 'Pretextual Stop' becomes an illegal search." +
                "The 'Right to Counsel' for misdemeanors: Why you shouldn't plead guilty without speaking to a lawyer." +
                "Unfairly flagged by 'Predictive Policing' software? How to challenge AI-generated 'Suspicious Activity' reports." +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");

                fileStorageService.saveJsonToFile(cleanJson, "criminal.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        }

    void updateDigital() throws IOException, InterruptedException {
        Path filePath = Paths.get("digital.json");
        String prompt = "Give me 50 useful stories on digital legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it." +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "Make sure the title of the is catchy like these examples: Biometric data taken at the stadium? Your right to opt-out of facial recognition in public spaces." +
                "Hacked due to a company's weak security? Your legal path to compensation after a major data breach." +
                "Targeted by 'Revenge Porn'? How new laws force platforms to take down non-consensual images in 48 hours." +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                fileStorageService.saveJsonToFile(cleanJson, "digital.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    void updateRenting() throws IOException, InterruptedException {
        Path filePath = Paths.get("renting.json");
        String prompt = "Give me 50 useful stories on renting legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon" +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it. " +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "Make sure the title of the is catchy like these examples: Landlord ignoring the mold? How to legally use 'Rent Withholding' to force essential repairs." +
                "The 2026 'No-Fault' Eviction Ban: Why your landlord can no longer kick you out just to raise the rent." +
                "Pet deposits and 'Emotional Support' animals: When a 'No Pets' policy is legally unenforceable." +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
        try {
            String cleanJson = jsonResponse
                    .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                    .replaceFirst("\\s*```$", "");
            fileStorageService.saveJsonToFile(cleanJson, "renting.json");
        } catch (IOException e) {
            e.printStackTrace();
            // Handle the exception, e.g., log an error or retry
            throw new RuntimeException("Failed to read stories.json", e);
        }
    }

    void updateCivil() throws IOException, InterruptedException {
        Path filePath = Paths.get("civil.json");
        String prompt = "Give me 50 useful stories on civil legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it." +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content" +
                "Make sure the title of the is catchy like these examples: Barred from a business because of a service animal? The ADA protections every manager must follow." +
                "Wrongfully scrubbed from the voter rolls? Your right to a 'Provisional Ballot' on election day." +
                "Denied a loan based on an 'Algorithm'? How to challenge automated credit discrimination." +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                fileStorageService.saveJsonToFile(cleanJson, "civil.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    void updateWomen() throws IOException, InterruptedException {
        Path filePath = Paths.get("women_rights.json");
        String prompt = "Give me 50 useful stories on women legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it." +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content" +
                "Make sure the title of the is catchy like these examples: Is your health app sharing your cycle data? Your privacy rights under the 2026 'My Body, My Data' laws." +
                "Denied a raise for the same job as a man? How to use 'Salary Transparency' laws to prove pay inequity." +
                "Domestic abuse and your lease: Your right to break a rental contract for safety without penalty." +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                fileStorageService.saveJsonToFile(cleanJson, "women_rights.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    void updateGender() throws IOException, InterruptedException {
        Path filePath = Paths.get("gender_rights.json");
        String prompt = "Give me 50 useful stories on gender specific legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it." +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content" +
                "Make sure the title of the is catchy like these examples: Is your health app sharing your cycle data? Your privacy rights under the 2026 'My Body, My Data' laws." +
                "Denied a raise for the same job as a man? How to use 'Salary Transparency' laws to prove pay inequity." +
                "Domestic abuse and your lease: Your right to break a rental contract for safety without penalty." +
                "Description should be very useful and informative";
        String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
        try {
            String cleanJson = jsonResponse
                    .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                    .replaceFirst("\\s*```$", "");
            fileStorageService.saveJsonToFile(cleanJson, "gender_rights.json");
        } catch (IOException e) {
            e.printStackTrace();
            // Handle the exception, e.g., log an error or retry
            throw new RuntimeException("Failed to read stories.json", e);
        }
    }

    void updateTrending() throws IOException, InterruptedException {
        String prompt = "Give me 50 useful stories on trending legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it." +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content" +
                "Make sure the title of the is catchy like these examples: AI using your voice or likeness? Your new rights under the 'No Fakes' and 'No AI Fraud' Acts." +
                "Is that influencer ad a 'Deepfake'? How new transparency laws require clear AI disclosures." +
                "EV Battery failing early? Understanding the new 'Right to Repair' laws for electric vehicle owners." +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")
                        .replaceFirst("\\s*```$", "")
                        .trim();
                new ObjectMapper().readValue(cleanJson, new TypeReference<List<Story>>() {});
                fileStorageService.saveJsonToFile(cleanJson, "trending.json");
            } catch (IOException e) {
                e.printStackTrace();
                System.err.println("updateTrending: Gemini returned invalid JSON, keeping existing file. Response was: " + jsonResponse.substring(0, Math.min(200, jsonResponse.length())));
            }
    }

    void updateConstitutional() throws IOException, InterruptedException {
        Path filePath = Paths.get("constitutional.json");
        String prompt = "Give me 50 useful stories on constitutional legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it." +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content" +
                "Make sure the title of the is catchy like these examples: Filming the police in public? Know the 'First Amendment' protections that keep your camera rolling." +
                "Border agents asking for your phone password? Your 'Fourth Amendment' rights at international crossings." +
                "Can a state ban your travel for medical care? Navigating the 'Right to Interstate Travel' in 2026." +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                fileStorageService.saveJsonToFile(cleanJson, "constitutional.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    void updateFamily() throws IOException, InterruptedException {
        Path filePath = Paths.get("family.json");
        String prompt = "Give me 50 useful stories on family legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it." +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content" +
                "Make sure the title of the is catchy like these examples: Splitting after a long-term 'Common Law' partnership? What you are actually entitled to (and what you aren't)." +
                "Grandparents' Visitation Rights: When can a court legally override a parent’s 'No'?" +
                "Ex-partner stopped paying child support? How to use 'Wage Garnishment' to get what is owed." +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                fileStorageService.saveJsonToFile(cleanJson, "family.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    void updateEmployment() throws IOException, InterruptedException {
        Path filePath = Paths.get("employment.json");
        String prompt = "Give me 50 useful stories on employment legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80–100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it." +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content" +
                "Make sure the title of the is catchy like these examples: Is your boss tracking your keystrokes? Understanding your rights against 'Bossware' surveillance." +
                "Passed over for a promotion while on maternity leave? How to identify and report 'Pregnancy Discrimination'." +
                "The Right to Disconnect: Can your employer legally discipline you for ignoring late-night pings?" +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                fileStorageService.saveJsonToFile(cleanJson, "employment.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
    }

    void updateConsumer() throws IOException, InterruptedException {
        Path filePath = Paths.get("consumer.json");
        String prompt = "Give me 50 useful stories on consumer legal rights in India in the following format: Headline: Clear, catchy title, human readable, interesting. Summary (80-100 words): Simplified, human-readable version of the law or update. " +
                "Avoid jargon." +
                "BNC or IPC section tags: Provide the exact official IPC or BNS section, preferably BNS section without describing it." +
                "Output: JSON array with keys: title, description, ipc_section. Do not include any extra text or code blocks. " +
                "The news link must be real links pointing directly to content" +
                "Make sure the title of the is catchy like these examples: Stuck in a 'Subscription Trap'? How the new 2026 cancellation laws let you opt-out in one click." +
                "Package stolen from your porch? Why the seller is legally responsible until it’s in your hands." +
                "Auto-renewed without a warning? Your right to a refund under the updated Negative Option Rule." +
                "Description should be very useful and informative";
            String jsonResponse = geminiService.askGemini(prompt);
//        String jsonResponse = openAiService.getChatCompletion(prompt);
            try {
                String cleanJson = jsonResponse
                        .replaceFirst("^```json\\s*", "")  // Remove starting ```json and any whitespace/newlines after
                        .replaceFirst("\\s*```$", "");
                fileStorageService.saveJsonToFile(cleanJson, "consumer.json");
            } catch (IOException e) {
                e.printStackTrace();
                // Handle the exception, e.g., log an error or retry
                throw new RuntimeException("Failed to read stories.json", e);
            }
        }

    public static String getLegalPrompt(String category) {
        String normalizedCategory = category.trim().toLowerCase();

        String categoryContext = switch (normalizedCategory) {
            case "employment" -> "labor laws, workplace harassment, wage disputes, and maternity benefits";
            case "criminal" -> "bail procedures, FIR filing, rights during arrest, and cybercrime";
            case "consumer" -> "e-commerce fraud, product liability, refund rights, and unfair trade practices";
            case "family" -> "divorce proceedings, child custody, inheritance rights, and maintenance";
            default -> "general legal rights and recent judicial updates";
        };

        return String.format(
                "Task: Act as a Legal Researcher and Content Creator specializing in Indian %s Law. " +
                        "Generate 50 distinct stories regarding %s in India.\n\n" +
                        "Constraints:\n" +
                        "1. Content: Focus on %s.\n" +
                        "2. Tone: Use 'Click-to-Action' headlines. Avoid legalese.\n" +
                        "3. Legal Mapping: Map each story to the Bharatiya Nyaya Sanhita (BNS) primarily. " +
                        "Use IPC only if BNS is inapplicable.\n" +
                        "4. URL Integrity: Use live news links from reputable outlets like LiveLaw, Bar and Bench, or The Hindu. " +
                        "Do not hallucinate links.\n\n" +
                        "Data Structure: Return a single JSON array of objects. No intro text, no code blocks.\n\n" +
                        "Schema:\n" +
                        "- \"title\": Catchy headline.\n" +
                        "- \"description\": 60–80 words simplifying the law.\n" +
                        "- \"url\": Verified news link.\n" +
                        "- \"ipc_section\": Exact BNS or IPC section number.",
                category, category, categoryContext
        );
    }

}
