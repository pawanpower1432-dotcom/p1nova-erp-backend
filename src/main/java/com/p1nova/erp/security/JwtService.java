package com.p1nova.erp.security;

import com.p1nova.erp.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private static final String TOKEN_TYPE = "ACCESS";

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;

        try {
            byte[] keyBytes = Decoders.BASE64.decode(
                    jwtProperties.getAccessSecret()
            );

            if (keyBytes.length < 32) {
                throw new IllegalStateException(
                        "JWT secret must contain at least 32 decoded bytes"
                );
            }

            this.signingKey = Keys.hmacShaKeyFor(keyBytes);

        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "Invalid JWT access secret. Provide a valid Base64-encoded secret.",
                    exception
            );
        }
    }

    // Generate Access Token
    public String generateAccessToken(
            String username,
            String role,
            Integer tokenVersion) {

        Date now = new Date();
        Date expiration = new Date(
                now.getTime() + jwtProperties.getAccessExpiration()
        );

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("tokenType", "ACCESS")
                .claim("tokenVersion", tokenVersion)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    // Temporary compatibility method
    public String generateAccessToken(
            String username,
            String role
    ) {
        return generateAccessToken(username, role, 0);
    }

    // Extract Username
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extract Role
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    // Extract Token Type
    public String extractTokenType(String token) {
        return extractAllClaims(token).get("tokenType", String.class);
    }

    //Extract Token Version
    public Integer extractTokenVersion(String token) { return extractAllClaims(token).get("tokenVersion", Integer.class); }

    // Validate Access Token Type
    public boolean isAccessToken(String token) {

        try {
            Claims claims = extractAllClaims(token);

            return TOKEN_TYPE.equals(
                    claims.get("tokenType", String.class)
            );

        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    // Validate Token and Username
    public boolean isTokenValid(String token, String username) {

        try {
            Claims claims = extractAllClaims(token);

            String tokenUsername = claims.getSubject();

            Date expiration = claims.getExpiration();

            return TOKEN_TYPE.equals(
                    claims.get("tokenType", String.class)
            )
                    && tokenUsername != null
                    && tokenUsername.equals(username)
                    && expiration != null
                    && expiration.after(new Date());

        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    // Extract All Claims
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .zip().clear()
                .and()
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}