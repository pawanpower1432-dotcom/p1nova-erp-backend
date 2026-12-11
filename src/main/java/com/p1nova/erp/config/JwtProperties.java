package com.p1nova.erp.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "security.jwt")
@Validated
public class JwtProperties {

    @NotBlank(message = "JWT access secret must not be blank")
    @Size(min = 32, message = "JWT access secret must contain at least 32 characters")
    private String accessSecret;

    @Min(value = 60000, message = "Access token expiration must be at least 60 seconds")
    private long accessExpiration = 1800000;

    @Min(value = 86400000, message = "Refresh token expiration must be at least 1 day")
    private long refreshExpiration = 604800000;

    @Min(value = 32, message = "Refresh token length must be at least 32 bytes")
    private int refreshTokenLength = 64;

    public String getAccessSecret() {
        return accessSecret;
    }

    public void setAccessSecret(String accessSecret) {
        this.accessSecret = accessSecret;
    }

    public long getAccessExpiration() {
        return accessExpiration;
    }

    public void setAccessExpiration(long accessExpiration) {
        this.accessExpiration = accessExpiration;
    }

    public long getRefreshExpiration() {
        return refreshExpiration;
    }

    public void setRefreshExpiration(long refreshExpiration) {
        this.refreshExpiration = refreshExpiration;
    }

    public int getRefreshTokenLength() {
        return refreshTokenLength;
    }

    public void setRefreshTokenLength(int refreshTokenLength) {
        this.refreshTokenLength = refreshTokenLength;
    }
}