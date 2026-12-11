package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoProfileResponseDTO;
import com.p1nova.erp.service.demo.DemoProfileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo/profile")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoProfileController {

    @Autowired
    private DemoProfileService demoProfileService;

    @GetMapping
    public DemoProfileResponseDTO getDemoProfile() {
        return demoProfileService.getDemoProfile();
    }
}