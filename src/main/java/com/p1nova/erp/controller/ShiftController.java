package com.p1nova.erp.controller;

import com.p1nova.erp.dto.ShiftRequestDTO;
import com.p1nova.erp.dto.ShiftResponseDTO;
import com.p1nova.erp.service.ShiftService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shifts")
public class ShiftController {

    @Autowired
    private ShiftService shiftService;

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER')")
    @PostMapping
    public ShiftResponseDTO createShift(
            @Valid @RequestBody ShiftRequestDTO request) {

        return shiftService.createShift(request);
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/{id}")
    public ShiftResponseDTO getShiftById(
            @PathVariable Long id) {

        return shiftService.getShiftById(id);
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER','TEAM_LEAD','EMPLOYEE')")
    @GetMapping
    public List<ShiftResponseDTO> getAllShifts() {

        return shiftService.getAllShifts();
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/active")
    public List<ShiftResponseDTO> getActiveShifts() {

        return shiftService.getActiveShifts();
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER')")
    @PutMapping("/{id}")
    public ShiftResponseDTO updateShift(
            @PathVariable Long id,
            @Valid @RequestBody ShiftRequestDTO request) {

        return shiftService.updateShift(
                id,
                request
        );
    }

    @PreAuthorize("hasAnyRole('CEO','HR','MANAGER')")
    @DeleteMapping("/{id}")
    public void deleteShift(
            @PathVariable Long id) {

        shiftService.deleteShift(id);
    }
}