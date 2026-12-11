package com.p1nova.erp.controller;

import com.p1nova.erp.dto.FaceLivenessCredentialsResponseDTO;
import com.p1nova.erp.service.FaceLivenessCredentialsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/face/liveness")
public class FaceLivenessCredentialsController {

    @Autowired
    private FaceLivenessCredentialsService credentialsService;

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/credentials")
    public FaceLivenessCredentialsResponseDTO getTemporaryCredentials() {

        return credentialsService.getTemporaryCredentials();
    }
}