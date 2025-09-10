package com.example.secureapp.service;
import org.springframework.stereotype.Service;

@Service
public class OneTimePadService {
    public String encrypt(String text, String key) {
        if (text.length() != key.length()) {
            return "Key must be same length as text.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = (char) (text.charAt(i) ^ key.charAt(i));
            sb.append(String.format("%02X", (int) c));
        }
        return sb.toString();
    }
    public String decrypt(String cipherHex, String key) {
        if (cipherHex.length() != key.length() * 2) {
            return "Invalid cipher or key length.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < key.length(); i++) {
            int c = Integer.parseInt(cipherHex.substring(i*2, i*2+2), 16);
            sb.append((char) (c ^ key.charAt(i)));
        }
        return sb.toString();
    }
}
