package com.example.secureapp.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.example.secureapp.service.OneTimePadService;
import com.example.secureapp.repository.UserRepository;
import com.example.secureapp.model.User;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

@RestController
public class LoginController {
    private final OneTimePadService otpService;
    private final UserRepository userRepository;

    @Autowired
    public LoginController(OneTimePadService otpService, UserRepository userRepository) {
        this.otpService = otpService;
        this.userRepository = userRepository;
    }


    @PostMapping(value = "/login", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> login(@RequestParam String username, @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                response.put("status", "error");
                response.put("message", "Invalid input.");
                return ResponseEntity.badRequest().body(response);
            }
            User user = userRepository.findByUsernameAndPassword(username, password);
            if (user != null) {
                response.put("status", "success");
                response.put("message", "Login successful");
                return ResponseEntity.ok(response);
            }
            response.put("status", "fail");
            response.put("message", "Login failed");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }


    @PostMapping(value = "/otp", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> otp(@RequestParam String text, @RequestParam String key) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (text == null || key == null || text.length() != key.length()) {
                response.put("status", "error");
                response.put("message", "Key must be same length as text.");
                return ResponseEntity.badRequest().body(response);
            }
            String cipher = otpService != null ? otpService.encrypt(text, key) : null;
            if (cipher == null) {
                response.put("status", "error");
                response.put("message", "OTP service unavailable.");
                return ResponseEntity.status(500).body(response);
            }
            response.put("status", "success");
            response.put("text", text);
            response.put("key", key);
            response.put("cipher", cipher);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }


    @PostMapping(value = "/otp/generate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> otpGenerate(@RequestParam String text) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (text == null || text.isBlank()) {
                response.put("status", "error");
                response.put("message", "Text must not be blank.");
                return ResponseEntity.badRequest().body(response);
            }
            String key = generateRandomKey(text.length());
            String cipher = otpService.encrypt(text, key);
            response.put("status", "success");
            response.put("text", text);
            response.put("key", key);
            response.put("cipher", cipher);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    private String generateRandomKey(int length) {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            // Use printable ASCII characters (A-Z)
            sb.append((char) ('A' + random.nextInt(26)));
        }
        return sb.toString();
    }
}
