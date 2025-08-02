package com.lawassist.app.lawAssistArtifact.fileService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileStorageService {

    public void saveJsonToFile(String jsonContent, String fileName) throws IOException {
        Path filePath = Paths.get(fileName);

        // This method writes the string to the file,
        // overwriting it if it already exists.
        Files.writeString(filePath, jsonContent);

        System.out.println("JSON data saved to: " + filePath.toAbsolutePath());
    }
}
