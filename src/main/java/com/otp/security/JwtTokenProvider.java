package com.otp.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.util.Date;

public class JwtTokenProvider {
    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);
    private static final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    private static final long EXPIRATION_TIME = 3600000;

    public static String generateToken(int userId, String login, String role) {
        try {
            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + EXPIRATION_TIME);

            String token = Jwts.builder()
                    .subject(String.valueOf(userId))
                    .claim("login",login)
                    .claim("role",role)
                    .issuedAt(now)
                    .expiration(expiryDate)
                    .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                    .compact();

            logger.info("Сгенерирован JWT токен для пользователя: {}", login);
            return token;
        } catch (Exception e) {
            logger.error("Ошибка генерации JWT токена", e);
            throw new RuntimeException("Failed to generate JWT token", e);
        }
    }

    public static Claims validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getPayload();
            logger.info("JWT токен подтвержден");
            return claims;
        } catch (Exception e) {
            logger.error("Некорректный JWT токен: {}", e.getMessage());
            return null;
        }
    }

    public static String getLoginFromToken(String token) {
        Claims claims = validateToken(token);
        return claims != null ? (String) claims.get("login") : null;
    }

    public static String getRoleFromToken(String token) {
        Claims claims = validateToken(token);
        return claims != null ? (String) claims.get("role") : null;
    }
}
