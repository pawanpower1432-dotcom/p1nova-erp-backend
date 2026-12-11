package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoProfileResponseDTO;
import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.service.demo.DemoProfileService;
import org.springframework.stereotype.Service;

@Service
public class DemoProfileServiceImpl implements DemoProfileService {

    @Override
    public DemoProfileResponseDTO getDemoProfile() {

        return DemoProfileResponseDTO.builder()
                .id(101L)
                .username("demo.hr")
                .role("HR")
                .name("Ananya Sharma")
                .email("ananya.sharma@p1nova-demo.com")
                .phone("+91 9876543210")
                .departmentId(1L)
                .departmentName("Human Resources")
                .designation("HR Manager")
                .salary(55000.0)
                .status(EmployeeStatus.ACTIVE)
                .profilePhotoUrl(null)
                .build();
    }
}