package com.p1nova.erp.service;

public interface EmailService {

    void sendPasswordResetEmail(String toEmail, String resetToken);
}