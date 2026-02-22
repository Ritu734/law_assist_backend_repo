package com.lawassist.app.lawAssistArtifact.controllers;

import com.lawassist.app.lawAssistArtifact.fileService.FileStorageService;
import com.lawassist.app.lawAssistArtifact.models.Lawyer;
import com.lawassist.app.lawAssistArtifact.repository.LawyerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/lawyers")
@CrossOrigin(origins = "*")
public class LawyerController {

    @Autowired
    private LawyerRepository lawyerRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping(value = "/onboard", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> onboardLawyer(
            @RequestParam("image") MultipartFile profileImage,
            @RequestParam("idCardImage") MultipartFile idCardImage,
            @RequestParam("name") String name,
            @RequestParam("enrollmentNumber") String enrollmentNumber,
            @RequestParam("email") String email,
            @RequestParam("contact") String contact,
            @RequestParam("specialization") String specialization,
            @RequestParam("description") String description) {

        try {
            // 1. Save Profile Image
            String profilePath = fileStorageService.saveFile(profileImage);

            // 2. Save ID Card Image
            String idCardPath = fileStorageService.saveFile(idCardImage);

            // 3. Create and Populate Lawyer Object
            Lawyer lawyer = new Lawyer();
            lawyer.setName(name);
            lawyer.setEnrollmentNumber(enrollmentNumber);
            lawyer.setEmail(email);
            lawyer.setContactNumber(contact);
            lawyer.setSpecialization(specialization);
            lawyer.setDescription(description);

            // Store paths in DB
            lawyer.setProfileImagePath(profilePath);
            lawyer.setIdCardImagePath(idCardPath);

            // Initially false, needs admin approval
            lawyer.setVerified(false);

            // 4. Save to Database
            lawyerRepository.save(lawyer);

            return ResponseEntity.ok("Success");

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing files: " + e.getMessage());
        }
    }

    // Get all lawyers (usually for the main list in Flutter)
    @GetMapping("/all")
    public ResponseEntity<List<Lawyer>> getAllLawyers() {
        List<Lawyer> lawyers = lawyerRepository.findAll();
        return ResponseEntity.ok(lawyers);
    }

    // Get only verified lawyers (for the public-facing app)
    @GetMapping("/verified")
    public ResponseEntity<List<Lawyer>> getVerifiedLawyers() {
        // You'll need to add this method to your LawyerRepository
        List<Lawyer> lawyers = lawyerRepository.findByIsVerifiedTrue();
        return ResponseEntity.ok(lawyers);
    }

    // Get a single lawyer's details by ID
    @GetMapping("/{id}")
    public ResponseEntity<Lawyer> getLawyerById(@PathVariable Long id) {
        return lawyerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
