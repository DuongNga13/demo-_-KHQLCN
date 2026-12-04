package com.example.final_web.config;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {
    private final Map<String, String> tokenToUsername = new ConcurrentHashMap<>();

    public void put(String token, String username) {
        if (token != null && username != null) {
            tokenToUsername.put(token, username);
        }
    }

    public String getUsername(String token) {
        return token == null ? null : tokenToUsername.get(token);
    }

    public void remove(String token) {
        if (token != null) {
            tokenToUsername.remove(token);
        }
    }
}
