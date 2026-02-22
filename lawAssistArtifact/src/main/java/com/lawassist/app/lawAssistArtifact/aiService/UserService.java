package com.lawassist.app.lawAssistArtifact.aiService;

import com.lawassist.app.lawAssistArtifact.models.AppUser;
import com.lawassist.app.lawAssistArtifact.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public AppUser getOrCreateUser(String uid, String email, String name) {
        return userRepository.findById(uid).map(user -> {
            user.setLastLogin(LocalDateTime.now());
            return userRepository.save(user);
        }).orElseGet(() -> {
            AppUser newUser = new AppUser();
            newUser.setUid(uid);
            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setLastLogin(LocalDateTime.now());
            return userRepository.save(newUser);
        });
    }
}
