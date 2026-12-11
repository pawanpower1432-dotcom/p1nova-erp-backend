package com.p1nova.erp.dto.demo;

import com.p1nova.erp.enums.HolidayType;
import java.time.LocalDate;

public record DemoHolidayDTO(
        Long id,
        String name,
        LocalDate date,
        HolidayType type,
        String description
) {}