package com.p1nova.erp.config;

import com.p1nova.erp.entity.Department;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.Role;
import com.p1nova.erp.repository.DepartmentRepository;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Value("${app.bootstrap.hr-password:}")
    private String hrPassword;

    @Value("${app.bootstrap.hr-email:}")
    private String hrEmail;

    @Bean
    public CommandLineRunner initializeData(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Find HR User
            User hrUser = userRepository.findAll()
                    .stream()
                    .filter(user -> user.getRole() == Role.HR)
                    .findFirst()
                    .orElse(null);

            // Create HR User if it does not exist
            if (hrUser == null) {

                if (hrPassword.isBlank()) {
                    throw new IllegalStateException(
                            "P1NOVA HR password is not configured.");
                }

                hrUser = new User();

                hrUser.setUsername("hr");
                hrUser.setPassword(
                        passwordEncoder.encode(hrPassword));
                hrUser.setRole(Role.HR);

                hrUser = userRepository.save(hrUser);
            }

            // Find HR Department
            Department hrDepartment = departmentRepository.findAll()
                    .stream()
                    .filter(dept ->
                            "HR".equalsIgnoreCase(
                                    dept.getDepartmentCode()))
                    .findFirst()
                    .orElse(null);

            // Create HR Department if it does not exist
            if (hrUser == null) {

                if (hrPassword.isBlank()) {
                    throw new IllegalStateException(
                            "P1NOVA HR password is not configured.");
                }

                hrUser = new User();
                hrUser.setUsername("hr");
                hrUser.setPassword(passwordEncoder.encode(hrPassword));
                hrUser.setRole(Role.HR);

                hrUser = userRepository.save(hrUser);

            }

            // Create HR Employee only if User has no Employee
            if (hrUser.getEmployee() == null) {

                if (hrEmail.isBlank()) {
                    throw new IllegalStateException(
                            "P1NOVA HR email is not configured.");
                }

                Employee hrEmployee = new Employee();

                hrEmployee.setName("HR Admin");
                hrEmployee.setEmail(hrEmail);
                hrEmployee.setPhone("9999999999");
                hrEmployee.setDepartment(hrDepartment);
                hrEmployee.setDesignation("HR Manager");
                hrEmployee.setSalary(50000.0);

                hrEmployee =
                        employeeRepository.save(hrEmployee);

                // Link HR User with HR Employee
                hrUser.setEmployee(hrEmployee);

                userRepository.save(hrUser);

                System.out.println(
                        "P1NOVA HR Employee linked successfully.");
            }
        };
    }
}