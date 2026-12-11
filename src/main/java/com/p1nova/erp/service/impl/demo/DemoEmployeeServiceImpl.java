package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoEmployeeDTO;
import com.p1nova.erp.service.demo.DemoEmployeeService;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DemoEmployeeServiceImpl implements DemoEmployeeService {

    @Override
    public List<DemoEmployeeDTO> getAllEmployees() {

        return List.of(

                new DemoEmployeeDTO(
                        1L, "P1N-1001", "Arjun Reddy",
                        "arjun.reddy@example.com",
                        "Engineering", "Java Developer",
                        "ACTIVE", LocalDate.of(2023, 3, 15)
                ),

                new DemoEmployeeDTO(
                        2L, "P1N-1002", "Priya Sharma",
                        "priya.sharma@example.com",
                        "HR", "HR Executive",
                        "ACTIVE", LocalDate.of(2022, 8, 10)
                ),

                new DemoEmployeeDTO(
                        3L, "P1N-1003", "Rahul Kumar",
                        "rahul.kumar@example.com",
                        "Finance", "Financial Analyst",
                        "ACTIVE", LocalDate.of(2024, 1, 8)
                ),

                new DemoEmployeeDTO(
                        4L, "P1N-1004", "Sneha Reddy",
                        "sneha.reddy@example.com",
                        "Engineering", "Frontend Developer",
                        "ACTIVE", LocalDate.of(2023, 6, 20)
                ),

                new DemoEmployeeDTO(
                        5L, "P1N-1005", "Kiran Patel",
                        "kiran.patel@example.com",
                        "Sales", "Sales Executive",
                        "ACTIVE", LocalDate.of(2022, 11, 5)
                ),

                new DemoEmployeeDTO(
                        6L, "P1N-1006", "Ananya Rao",
                        "ananya.rao@example.com",
                        "Engineering", "Backend Developer",
                        "ACTIVE", LocalDate.of(2024, 4, 12)
                ),

                new DemoEmployeeDTO(
                        7L, "P1N-1007", "Vikram Singh",
                        "vikram.singh@example.com",
                        "Operations", "Operations Manager",
                        "ACTIVE", LocalDate.of(2021, 9, 18)
                ),

                new DemoEmployeeDTO(
                        8L, "P1N-1008", "Divya Nair",
                        "divya.nair@example.com",
                        "HR", "Recruiter",
                        "ACTIVE", LocalDate.of(2023, 2, 1)
                ),

                new DemoEmployeeDTO(
                        9L, "P1N-1009", "Sandeep Kumar",
                        "sandeep.kumar@example.com",
                        "Engineering", "QA Engineer",
                        "ACTIVE", LocalDate.of(2022, 5, 14)
                ),

                new DemoEmployeeDTO(
                        10L, "P1N-1010", "Meghana Reddy",
                        "meghana.reddy@example.com",
                        "Finance", "Accountant",
                        "INACTIVE", LocalDate.of(2021, 12, 3)
                ),

                new DemoEmployeeDTO(
                        11L, "P1N-1011", "Rohit Verma",
                        "rohit.verma@example.com",
                        "Sales", "Business Development Executive",
                        "ACTIVE", LocalDate.of(2024, 2, 19)
                ),

                new DemoEmployeeDTO(
                        12L, "P1N-1012", "Kavya Shetty",
                        "kavya.shetty@example.com",
                        "Engineering", "UI/UX Designer",
                        "ACTIVE", LocalDate.of(2023, 7, 11)
                ),

                new DemoEmployeeDTO(
                        13L, "P1N-1013", "Ajay Kumar",
                        "ajay.kumar@example.com",
                        "Operations", "Operations Executive",
                        "ACTIVE", LocalDate.of(2022, 4, 25)
                ),

                new DemoEmployeeDTO(
                        14L, "P1N-1014", "Pooja Menon",
                        "pooja.menon@example.com",
                        "Finance", "Finance Executive",
                        "ACTIVE", LocalDate.of(2023, 10, 9)
                ),

                new DemoEmployeeDTO(
                        15L, "P1N-1015", "Nikhil Rao",
                        "nikhil.rao@example.com",
                        "Engineering", "DevOps Engineer",
                        "TERMINATED", LocalDate.of(2020, 6, 15)
                )

        );
    }
}