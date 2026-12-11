package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoAuthUserDTO;
import com.p1nova.erp.service.demo.DemoAuthService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/auth")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoAuthUsersController {

    private final DemoAuthService demoAuthService;

    public DemoAuthUsersController(DemoAuthService demoAuthService) {
        this.demoAuthService = demoAuthService;
    }

    @GetMapping("/users")
    public List<DemoAuthUserDTO> getAllDemoUsers() {
        return demoAuthService.getAllDemoUsers();
    }

    @GetMapping("/users/{userId}")
    public DemoAuthUserDTO getDemoUserById(
            @PathVariable Long userId) {

        return demoAuthService.getDemoUserById(userId);
    }
}