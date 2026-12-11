package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoDepartmentDTO;
import com.p1nova.erp.service.demo.DemoDepartmentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DemoDepartmentServiceImpl implements DemoDepartmentService {

    @Override
    public List<DemoDepartmentDTO> getAllDepartments() {

        return List.of(
                new DemoDepartmentDTO(
                        1L, "DEPT-001", "Engineering",
                        "Software development and technology",
                        25, "ACTIVE"
                ),
                new DemoDepartmentDTO(
                        2L, "DEPT-002", "Human Resources",
                        "Employee management and recruitment",
                        8, "ACTIVE"
                ),
                new DemoDepartmentDTO(
                        3L, "DEPT-003", "Finance",
                        "Financial planning and accounting",
                        6, "ACTIVE"
                ),
                new DemoDepartmentDTO(
                        4L, "DEPT-004", "Sales",
                        "Sales operations and client relationships",
                        12, "ACTIVE"
                ),
                new DemoDepartmentDTO(
                        5L, "DEPT-005", "Marketing",
                        "Brand management and marketing campaigns",
                        7, "ACTIVE"
                ),
                new DemoDepartmentDTO(
                        6L, "DEPT-006", "Operations",
                        "Daily business operations",
                        10, "ACTIVE"
                ),
                new DemoDepartmentDTO(
                        7L, "DEPT-007", "Customer Support",
                        "Customer assistance and issue resolution",
                        5, "INACTIVE"
                )
        );
    }
}