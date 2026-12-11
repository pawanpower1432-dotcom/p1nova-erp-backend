package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoHolidayDTO;
import com.p1nova.erp.enums.HolidayType;

import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.service.demo.DemoHolidayService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DemoHolidayServiceImpl implements DemoHolidayService {

    private final List<DemoHolidayDTO> holidays = List.of(

            new DemoHolidayDTO(
                    1L,
                    "New Year's Day",
                    LocalDate.of(2027, 1, 1),
                    HolidayType.NATIONAL,
                    "New Year celebration"
            ),

            new DemoHolidayDTO(
                    2L,
                    "Republic Day",
                    LocalDate.of(2027, 1, 26),
                    HolidayType.NATIONAL,
                    "Republic Day of India"
            ),

            new DemoHolidayDTO(
                    3L,
                    "Holi",
                    LocalDate.of(2027, 3, 22),
                    HolidayType.FESTIVAL,
                    "Festival of Colors"
            ),

            new DemoHolidayDTO(
                    4L,
                    "Independence Day",
                    LocalDate.of(2027, 8, 15),
                    HolidayType.NATIONAL,
                    "Independence Day of India"
            ),

            new DemoHolidayDTO(
                    5L,
                    "Gandhi Jayanti",
                    LocalDate.of(2027, 10, 2),
                    HolidayType.NATIONAL,
                    "Birth anniversary of Mahatma Gandhi"
            ),

            new DemoHolidayDTO(
                    6L,
                    "Diwali",
                    LocalDate.of(2027, 11, 8),
                    HolidayType.FESTIVAL,
                    "Festival of Lights"
            ),

            new DemoHolidayDTO(
                    7L,
                    "P1NOVA Foundation Day",
                    LocalDate.of(2027, 7, 22),
                    HolidayType.COMPANY,
                    "Company foundation day"
            )
    );

    @Override
    public List<DemoHolidayDTO> getAllDemoHolidays() {
        return holidays;
    }

    @Override
    public DemoHolidayDTO getDemoHolidayById(Long id) {
        return holidays.stream()
                .filter(holiday -> holiday.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demo holiday not found with id: " + id
                        )
                );
    }
}