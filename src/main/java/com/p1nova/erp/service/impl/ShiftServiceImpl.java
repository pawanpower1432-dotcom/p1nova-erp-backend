package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.ShiftRequestDTO;
import com.p1nova.erp.dto.ShiftResponseDTO;
import com.p1nova.erp.entity.Shift;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.ShiftRepository;
import com.p1nova.erp.service.ShiftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
public class ShiftServiceImpl implements ShiftService {

    @Autowired
    private ShiftRepository shiftRepository;

    @Override
    public ShiftResponseDTO createShift(
            ShiftRequestDTO request) {

        validateShiftTime(
                request.getStartTime(),
                request.getEndTime()
        );

        if (shiftRepository
                .findByNameIgnoreCase(
                        request.getName().trim())
                .isPresent()) {

            throw new BadRequestException(
                    "Shift with this name already exists"
            );
        }

        Shift shift = new Shift();

        shift.setName(
                request.getName().trim());

        shift.setStartTime(
                request.getStartTime());

        shift.setEndTime(
                request.getEndTime());

        shift.setActive(
                request.getActive() == null
                        || request.getActive());

        Shift saved =
                shiftRepository.save(shift);

        return convertToResponse(saved);
    }

    @Override
    public ShiftResponseDTO getShiftById(
            Long id) {

        Shift shift =
                shiftRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Shift not found"));

        return convertToResponse(shift);
    }

    @Override
    public List<ShiftResponseDTO> getAllShifts() {

        return shiftRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public List<ShiftResponseDTO> getActiveShifts() {

        return shiftRepository
                .findByActiveTrue()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public ShiftResponseDTO updateShift(
            Long id,
            ShiftRequestDTO request) {

        Shift shift =
                shiftRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Shift not found"));

        validateShiftTime(
                request.getStartTime(),
                request.getEndTime()
        );

        shiftRepository
                .findByNameIgnoreCase(
                        request.getName().trim())
                .ifPresent(existing -> {

                    if (!existing.getId()
                            .equals(id)) {

                        throw new BadRequestException(
                                "Shift with this name already exists"
                        );
                    }
                });

        shift.setName(
                request.getName().trim());

        shift.setStartTime(
                request.getStartTime());

        shift.setEndTime(
                request.getEndTime());

        shift.setActive(
                request.getActive() == null
                        || request.getActive());

        Shift updated =
                shiftRepository.save(shift);

        return convertToResponse(updated);
    }

    @Override
    public void deleteShift(
            Long id) {

        Shift shift =
                shiftRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Shift not found"));

        shiftRepository.delete(shift);
    }

    private void validateShiftTime(
            LocalTime startTime,
            LocalTime endTime) {

        if (startTime == null
                || endTime == null) {

            throw new BadRequestException(
                    "Shift start and end time are required"
            );
        }

        if (!startTime.isBefore(endTime)) {

            throw new BadRequestException(
                    "Shift start time must be before end time"
            );
        }
    }

    private ShiftResponseDTO convertToResponse(
            Shift shift) {

        return new ShiftResponseDTO(
                shift.getId(),
                shift.getName(),
                shift.getStartTime(),
                shift.getEndTime(),
                shift.getActive()
        );
    }
}