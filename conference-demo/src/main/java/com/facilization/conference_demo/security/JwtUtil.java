package com.facilization.conference_demo.security;

/*
import io.jsonwebtoken.*;
import org.springframework.stereotype.Component;

import java.util.Date;
    @Component
    public class JwtUtil {

        private final String SECRET = "mySecretKey123456";

        public String generateToken(String email) {
            return Jwts.builder()
                    .setSubject(email)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + 86400000))
                    .signWith(SignatureAlgorithm.HS256, SECRET)
                    .compact();
        }

        public String extractEmail(String token) {
            return Jwts.parser()
                    .setSigningKey(SECRET)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        }

        public boolean isValid(String token, String email) {
            return extractEmail(token).equals(email) && !isExpired(token);
        }

        private boolean isExpired(String token) {
            return Jwts.parser()
                    .setSigningKey(SECRET)
                    .parseClaimsJws(token)
                    .getBody()
                    .getExpiration()
                    .before(new Date());
        }
    }*/

