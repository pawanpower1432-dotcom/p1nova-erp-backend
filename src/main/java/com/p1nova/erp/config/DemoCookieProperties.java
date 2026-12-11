package com.p1nova.erp.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "security.demo.cookie")
@Validated
public class DemoCookieProperties {

    // ACCESS COOKIE NAME
    @NotBlank(message = "Access cookie name is required")
    private String accessName = "P1NOVA_DEMO_ACCESS";

    // REFRESH COOKIE NAME
    @NotBlank(message = "Refresh cookie name is required")
    private String refreshName = "P1NOVA_DEMO_REFRESH";

    // CSRF COOKIE NAME
    @NotBlank(message = "CSRF cookie name is required")
    private String csrfName = "XSRF-TOKEN";

    // COOKIE SECURITY
    private boolean secure = false;

    // SAME SITE POLICY
    @NotBlank(message = "SameSite policy is required")
    private String sameSite = "Lax";

    // ACCESS COOKIE EXPIRATION - 10 MINUTES
    @Min(value = 60, message = "Access cookie max age must be at least 60 seconds")
    private long accessMaxAge = 600;

    // REFRESH COOKIE EXPIRATION - 1 HOUR
    @Min(value = 60, message = "Refresh cookie max age must be at least 60 seconds")
    private long refreshMaxAge = 3600;


    // GETTERS AND SETTERS

    public String getAccessName() {
        return accessName;
    }

    public void setAccessName(String accessName) {
        this.accessName = accessName;
    }

    public String getRefreshName() {
        return refreshName;
    }

    public void setRefreshName(String refreshName) {
        this.refreshName = refreshName;
    }

    public String getCsrfName() {
        return csrfName;
    }

    public void setCsrfName(String csrfName) {
        this.csrfName = csrfName;
    }

    public boolean isSecure() {
        return secure;
    }

    public void setSecure(boolean secure) {
        this.secure = secure;
    }

    public String getSameSite() {
        return sameSite;
    }

    public void setSameSite(String sameSite) {
        this.sameSite = sameSite;
    }

    public long getAccessMaxAge() {
        return accessMaxAge;
    }

    public void setAccessMaxAge(long accessMaxAge) {
        this.accessMaxAge = accessMaxAge;
    }

    public long getRefreshMaxAge() {
        return refreshMaxAge;
    }

    public void setRefreshMaxAge(long refreshMaxAge) {
        this.refreshMaxAge = refreshMaxAge;
    }
}
