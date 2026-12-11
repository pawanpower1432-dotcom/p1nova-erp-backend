package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.HolidayRequestDTO;
import com.p1nova.erp.dto.HolidayResponseDTO;
import com.p1nova.erp.entity.Holiday;
import com.p1nova.erp.repository.HolidayRepository;
import com.p1nova.erp.service.HolidayService;
import java.util.Comparator;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HolidayServiceImpl
        implements HolidayService {

    @Autowired
    private HolidayRepository holidayRepository;

    @Override
    public HolidayResponseDTO createHoliday(
            HolidayRequestDTO request) {

        if (holidayRepository.existsByDate(request.getDate())) {
            throw new BadRequestException(
                    "Holiday already exists for this date");
        }

        Holiday holiday = new Holiday();

        holiday.setName(request.getName());
        holiday.setDate(request.getDate());
        holiday.setType(request.getType());
        holiday.setDescription(request.getDescription());

        Holiday saved =
                holidayRepository.save(holiday);

        return convertToResponse(saved);
    }

    @Override
    public List<HolidayResponseDTO> getAllHolidays() {

        return holidayRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Holiday::getDate))
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public HolidayResponseDTO getHolidayById(Long id) {

        Holiday holiday =
                holidayRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Holiday not found with id: " + id));

        return convertToResponse(holiday);
    }

    @Override
    public HolidayResponseDTO updateHoliday(
            Long id,
            HolidayRequestDTO request) {

        Holiday holiday =
                holidayRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Holiday not found with id: " + id));

        if (!holiday.getDate().equals(request.getDate())
                && holidayRepository.existsByDate(
                request.getDate())) {

            throw new BadRequestException(
                    "Another holiday already exists for this date");
        }

        holiday.setName(request.getName());
        holiday.setDate(request.getDate());
        holiday.setType(request.getType());
        holiday.setDescription(request.getDescription());

        Holiday updated =
                holidayRepository.save(holiday);

        return convertToResponse(updated);
    }

    @Override
    public void deleteHoliday(Long id) {

        Holiday holiday =
                holidayRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Holiday not found with id: " + id));

        holidayRepository.delete(holiday);
    }

    private HolidayResponseDTO convertToResponse(
            Holiday holiday) {

        return new HolidayResponseDTO(
                holiday.getId(),
                holiday.getName(),
                holiday.getDate(),
                holiday.getType(),
                holiday.getDescription()
        );
    }
}