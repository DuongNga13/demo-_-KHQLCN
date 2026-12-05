package com.example.final_web.config;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {
    private static final long TOKEN_TTL_SECONDS = 60L * 60 * 24 * 7; // 7 days
    private static final String TOKEN_PREFIX = "vju.";
    private static final String SIGNING_SECRET =
            System.getenv().getOrDefault("AUTH_TOKEN_SECRET", "vju-qlkhcn-spring-token-secret-2026");

    private final Map<String, String> tokenToUsername = new ConcurrentHashMap<>();
    private final Set<String> revokedTokens = ConcurrentHashMap.newKeySet();

    public String issueToken(String username) {
        if (username == null || username.isBlank()) return null;
        long exp = Instant.now().getEpochSecond() + TOKEN_TTL_SECONDS;
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString((username + "|" + exp).getBytes(StandardCharsets.UTF_8));
        String sig = sign(payload);
        String token = TOKEN_PREFIX + payload + "." + sig;
        tokenToUsername.put(token, username);
        return token;
    }

    public void put(String token, String username) {
        if (token != null && username != null) {
            revokedTokens.remove(token);
            tokenToUsername.put(token, username);
        }
    }

    public String getUsername(String token) {
        if (token == null || token.isBlank() || revokedTokens.contains(token)) {
            return null;
        }
        String cached = tokenToUsername.get(token);
        if (cached != null) {
            return cached;
        }
        if (!token.startsWith(TOKEN_PREFIX)) {
            return null;
        }
        String rest = token.substring(TOKEN_PREFIX.length());
        int dot = rest.indexOf('.');
        if (dot <= 0) return null;
        String payload = rest.substring(0, dot);
        String sig = rest.substring(dot + 1);
        String expectedSig = sign(payload);
        if (!MessageDigest.isEqual(sig.getBytes(StandardCharsets.UTF_8), expectedSig.getBytes(StandardCharsets.UTF_8))) {
            return null;
        }
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8);
            int sep = decoded.lastIndexOf('|');
            if (sep <= 0) return null;
            String username = decoded.substring(0, sep);
            long exp = Long.parseLong(decoded.substring(sep + 1));
            if (Instant.now().getEpochSecond() > exp) {
                return null;
            }
            return username;
        } catch (Exception e) {
            return null;
        }
    }

    public void remove(String token) {
        if (token != null) {
            revokedTokens.add(token);
            tokenToUsername.remove(token);
        }
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SIGNING_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to sign token", e);
        }
    }
}
