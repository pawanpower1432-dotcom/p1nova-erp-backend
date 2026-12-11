package com.p1nova.erp.controller;

import com.p1nova.erp.dto.FaceEnrollmentRequestDTO;
import com.p1nova.erp.dto.FaceEnrollmentResponseDTO;
import com.p1nova.erp.dto.FaceVerificationRequestDTO;
import com.p1nova.erp.service.FaceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/face")
public class FaceController {

    @Autowired
    private FaceService faceService;

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER')")
    @PostMapping("/enroll")
    public FaceEnrollmentResponseDTO enrollFace(
            @Valid @RequestBody FaceEnrollmentRequestDTO request) {

        return faceService.enrollFace(request);
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/enrollment/{employeeId}")
    public FaceEnrollmentResponseDTO getEnrollment(
            @PathVariable Long employeeId) {

        return faceService.getEnrollment(employeeId);
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER')")
    @PutMapping("/re-enroll")
    public FaceEnrollmentResponseDTO reEnrollFace(
            @Valid @RequestBody FaceEnrollmentRequestDTO request) {

        return faceService.reEnrollFace(request);
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER','TEAM_LEAD','EMPLOYEE')")
    @PostMapping("/verify")
    public boolean verifyFace(
            @Valid @RequestBody FaceVerificationRequestDTO request) {

        return faceService.verifyFace(request);
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER','TEAM_LEAD','EMPLOYEE')")
    @PostMapping("/liveness/session")
    public String createLivenessSession() {

        return faceService.createLivenessSession();
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/liveness/{sessionId}/result")
    public Map<String, Object> getLivenessResult(
            @PathVariable String sessionId) {

        return faceService.getLivenessResult(sessionId);
    }
}