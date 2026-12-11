package com.p1nova.erp.dto;

import com.p1nova.erp.enums.HolidayType;
import lombok.Getter;
import java.time.LocalDate;

@Getter
public class HolidayResponseDTO {

    private final Long id;
    private final String name;
    private final LocalDate date;
    private final HolidayType type;
    private final String description;

    public HolidayResponseDTO(
            Long id,
            String name,
            LocalDate date,
            HolidayType type,
            String description) {

        this.id = id;
        this.name = name;
        this.date = date;
        this.type = type;
        this.description = description;
    }

}