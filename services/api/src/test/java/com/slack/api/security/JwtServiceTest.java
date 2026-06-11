package com.slack.api.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Test
    public void testValidateAndGetSubject_ValidToken_ReturnsSubject() {
        String subject = "test-subject";
        String email = "test-email";
        String token = jwtService.generateToken(subject, email);
        Optional<String> result = jwtService.validateAndGetSubject(token);
        assertTrue(result.isPresent());
        assertEquals(subject, result.get());
    }

    @Test
    public void testValidateAndGetSubject_ExpiredToken_ReturnsEmpty() {
        String subject = "test-subject";
        String email = "test-email";
        Instant now = Instant.now();
        String token = Jwts.builder()
                .subject(subject)
                .claim("email", email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.minusSeconds(1)))
                .signWith(jwtService.key)
                .compact();
        Optional<String> result = jwtService.validateAndGetSubject(token);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testValidateAndGetSubject_MalformedToken_ReturnsEmpty() {
        String token = "random-string";
        Optional<String> result = jwtService.validateAndGetSubject(token);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testValidateAndGetSubject_TamperedToken_ReturnsEmpty() {
        String subject = "test-subject";
        String email = "test-email";
        String token = jwtService.generateToken(subject, email);
        // Tamper with the token
        token = token.substring(0, token.length() - 1) + "x";
        Optional<String> result = jwtService.validateAndGetSubject(token);
        assertTrue(result.isEmpty());
    }
}