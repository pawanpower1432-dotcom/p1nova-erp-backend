package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoHolidayDTO;
import java.util.List;

public interface DemoHolidayService {

    List<DemoHolidayDTO> getAllDemoHolidays();

    DemoHolidayDTO getDemoHolidayById(Long id);
}