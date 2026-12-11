package com.p1nova.erp.controller;

import com.p1nova.erp.dto.HolidayRequestDTO;
import com.p1nova.erp.dto.HolidayResponseDTO;
import com.p1nova.erp.service.HolidayService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/holidays")
@SecurityRequirement(name = "BearerAuth")
public class HolidayController {

    @Autowired
    private HolidayService holidayService;

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PostMapping
    public HolidayResponseDTO createHoliday(
            @Valid @RequestBody HolidayRequestDTO request) {

        return holidayService.createHoliday(request);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping
    public List<HolidayResponseDTO> getAllHolidays() {

        return holidayService.getAllHolidays();
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/{id}")
    public HolidayResponseDTO getHolidayById(
            @PathVariable Long id) {

        return holidayService.getHolidayById(id);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PutMapping("/{id}")
    public HolidayResponseDTO updateHoliday(
            @PathVariable Long id,
            @Valid @RequestBody HolidayRequestDTO request) {

        return holidayService.updateHoliday(id, request);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @DeleteMapping("/{id}")
    public void deleteHoliday(
            @PathVariable Long id) {

        holidayService.deleteHoliday(id);
    }
}