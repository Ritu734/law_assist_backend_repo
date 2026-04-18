package com.lawassist.app.lawAssistArtifact.controllers;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.lawassist.app.lawAssistArtifact.models.AppUser;
import com.lawassist.app.lawAssistArtifact.aiService.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;

@RestController
public class LoginController {

    @Autowired
    private UserService userService;

    @PostMapping("/auth/login")
    public ResponseEntity<?> authenticateUser(@RequestHeader("Authorization") String bearerToken) {
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Missing Token");
        }

        String idToken = bearerToken.replace("Bearer ", "");
        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
            String uid = decodedToken.getUid();
            String email = decodedToken.getEmail();
            String name = (String) decodedToken.getClaims().getOrDefault("name", "User");
            String photoUrl = (String) decodedToken.getClaims().getOrDefault("picture", "");

             AppUser user = userService.getOrCreateUser(uid, email, name);

            // Return a JSON object instead of a String so Flutter can parse it easily
            Map<String, Object> response = new HashMap<>();
            response.put("uid", uid);
            response.put("email", email);
            response.put("displayName", name);
            response.put("photoUrl", photoUrl);
            response.put("isPremium", user.getIsPremium());
            response.put("message", "Login successful");

            return ResponseEntity.ok(response);

        } catch (FirebaseAuthException e) {
            return ResponseEntity.status(401).body("Invalid Token: " + e.getMessage());
        }
    }
}

