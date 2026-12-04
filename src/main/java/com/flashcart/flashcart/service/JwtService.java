
package com.flashcart.flashcart.service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Generate JWT Token
    public String generateToken(String email) {

        Date now = new Date();

        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(new Date(
                        now.getTime() + jwtExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    // Extract email from JWT Token
    public String extractEmail(String token) {

        return extractAllClaims(token).getSubject();
    }

    // Extract all claims
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Validate JWT Token
    public boolean isTokenValid(String token, String email) {

        try {
            if (token == null || token.isBlank()
                    || email == null || email.isBlank()) {
                return false;
            }

            String tokenEmail = extractEmail(token);

            return tokenEmail != null && tokenEmail.equals(email);

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

}
