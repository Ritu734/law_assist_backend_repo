package com.lawassist.app.lawAssistArtifact.fileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    private final String uploadDir = "uploads/profiles/";

    public void saveJsonToFile(String jsonContent, String fileName) throws IOException {
        Path filePath = Paths.get(fileName);

        // This method writes the string to the file,
        // overwriting it if it already exists.
        Files.writeString(filePath, jsonContent);

        System.out.println("JSON data saved to: " + filePath.toAbsolutePath());
    }

    public String saveFile(MultipartFile file) throws IOException {
        // Create directory if it doesn't exist
        File directory = new File(uploadDir);
        if (!directory.exists()) directory.mkdirs();

        // Generate a unique file name to avoid overwriting
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir + fileName);

        // Copy the file to the target location
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return "/images/" + fileName; // Return the relative path/URL
    }
}
