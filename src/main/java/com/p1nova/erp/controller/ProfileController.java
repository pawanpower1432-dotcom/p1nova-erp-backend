package com.p1nova.erp.controller;

import com.p1nova.erp.dto.ProfileResponseDTO;
import com.p1nova.erp.dto.ProfileUpdateRequestDTO;
import com.p1nova.erp.service.ProfileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;

@RestController
@RequestMapping("/api/profile")
@SecurityRequirement(name = "BearerAuth")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ProfileResponseDTO getMyProfile() {

        return profileService.getMyProfile();
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ProfileResponseDTO updateMyProfile(
            @RequestBody ProfileUpdateRequestDTO request) {

        return profileService.updateMyProfile(request);
    }

    @PostMapping(
            value = "/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("isAuthenticated()")
    public String uploadProfilePhoto(
            @RequestPart("file") MultipartFile file) {

        return profileService.uploadProfilePhoto(file);
    }
}