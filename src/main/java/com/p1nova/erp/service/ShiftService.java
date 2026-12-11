package com.p1nova.erp.service;

import com.p1nova.erp.dto.ShiftRequestDTO;
import com.p1nova.erp.dto.ShiftResponseDTO;

import java.util.List;

public interface ShiftService {

    ShiftResponseDTO createShift(
            ShiftRequestDTO request
    );

    ShiftResponseDTO getShiftById(
            Long id
    );

    List<ShiftResponseDTO> getAllShifts();

    List<ShiftResponseDTO> getActiveShifts();

    ShiftResponseDTO updateShift(
            Long id,
            ShiftRequestDTO request
    );

    void deleteShift(
            Long id
    );
}