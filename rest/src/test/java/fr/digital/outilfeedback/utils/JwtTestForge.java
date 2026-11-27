package fr.bpce.digital.outilfeedback.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtTestForge {
    private final String secretKey;

    public JwtTestForge(String secretKey) {
        this.secretKey = secretKey;
    }

    public String generateExpiredToken(String username) {
        long nowMillis = System.currentTimeMillis();
        Date issueDate = new Date(nowMillis - (3600000L * 2));
        Date expiredDate = new Date(nowMillis - 3600000L);

        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject(username)
                .issuedAt(issueDate)
                .expiration(expiredDate)
                .signWith(key, Jwts.SIG.HS512)
                .compact();
    }
}
