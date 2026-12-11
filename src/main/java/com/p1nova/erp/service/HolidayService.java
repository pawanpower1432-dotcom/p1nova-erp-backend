package com.p1nova.erp.service;

import com.p1nova.erp.dto.HolidayRequestDTO;
import com.p1nova.erp.dto.HolidayResponseDTO;

import java.util.List;

public interface HolidayService {

    HolidayResponseDTO createHoliday(
            HolidayRequestDTO request);

    List<HolidayResponseDTO> getAllHolidays();

    HolidayResponseDTO getHolidayById(Long id);

    HolidayResponseDTO updateHoliday(
            Long id,
            HolidayRequestDTO request);

    void deleteHoliday(Long id);
}