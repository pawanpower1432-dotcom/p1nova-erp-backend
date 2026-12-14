package com.p1nova.erp.config;

import com.p1nova.erp.entity.Department;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.enums.Role;
import com.p1nova.erp.repository.DepartmentRepository;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class DataInitializer {

    private final TransactionTemplate transactionTemplate;

    public DataInitializer(
            PlatformTransactionManager transactionManager) {

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);
    }

    @Value("${app.bootstrap.hr-password:}")
    private String hrPassword;

    @Value("${app.bootstrap.hr-email:}")
    private String hrEmail;

    @Value("${app.bootstrap.ceo-password:}")
    private String ceoPassword;

    @Value("${app.bootstrap.ceo-email:}")
    private String ceoEmail;

    @Bean
    public CommandLineRunner initializeData(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder) {

        return args -> transactionTemplate.executeWithoutResult(status ->

                initializeAccounts(
                        userRepository,
                        employeeRepository,
                        departmentRepository,
                        passwordEncoder)
        );
    }

    public void initializeAccounts(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder) {

        // 1. Create or retrieve HR department
        Department hrDepartment = findOrCreateDepartment(
                departmentRepository,
                "HR",
                "Human Resources");

        // 2. Create or retrieve CEO department
        Department ceoDepartment = findOrCreateDepartment(
                departmentRepository,
                "CEO",
                "Executive");

        // 3. Initialize HR account
        initializeUser(
                userRepository,
                employeeRepository,
                passwordEncoder,
                Role.HR,
                "hr",
                hrPassword,
                hrEmail,
                "HR Admin",
                "HR Manager",
                "9999999999",
                hrDepartment);

        // 4. Initialize CEO account
        initializeUser(
                userRepository,
                employeeRepository,
                passwordEncoder,
                Role.CEO,
                "ceo",
                ceoPassword,
                ceoEmail,
                "CEO Admin",
                "Chief Executive Officer",
                "9999999998",
                ceoDepartment);

        System.out.println(
                "P1NOVA HR and CEO initialization completed.");
    }

    private Department findOrCreateDepartment(
            DepartmentRepository departmentRepository,
            String code,
            String name) {

        Department department = departmentRepository.findAll()
                .stream()
                .filter(item -> code.equalsIgnoreCase(
                        item.getDepartmentCode()))
                .findFirst()
                .orElse(null);

        if (department == null) {

            department = new Department();
            department.setDepartmentCode(code);
            department.setDepartmentName(name);

            department = departmentRepository.save(department);
        }

        return department;
    }

    private void initializeUser(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder,
            Role role,
            String username,
            String bootstrapPassword,
            String email,
            String employeeName,
            String designation,
            String phone,
            Department department) {

        User user = userRepository.findAll()
                .stream()
                .filter(item -> item.getRole() == role)
                .findFirst()
                .orElse(null);

        // Create user only when missing
        if (user == null) {

            if (bootstrapPassword == null
                    || bootstrapPassword.isBlank()) {

                throw new IllegalStateException(
                        username.toUpperCase()
                                + " bootstrap password is not configured.");
            }

            if (email == null || email.isBlank()) {

                throw new IllegalStateException(
                        username.toUpperCase()
                                + " bootstrap email is not configured.");
            }

            user = new User();
            user.setUsername(username);

            user.setPassword(
                    passwordEncoder.encode(bootstrapPassword));

            user.setRole(role);

            user = userRepository.save(user);
        }

        // Preserve existing employee profile
        Employee employee = user.getEmployee();

        if (employee == null) {

            if (email == null || email.isBlank()) {

                throw new IllegalStateException(
                        username.toUpperCase()
                                + " employee email is not configured.");
            }

            employee = new Employee();
            employee.setName(employeeName);
            employee.setEmail(email);
            employee.setPhone(phone);
            employee.setDesignation(designation);
            employee.setSalary(
                    role == Role.HR ? 50000.0 : 0.0);
            employee.setStatus(EmployeeStatus.ACTIVE);
        }

        // Link employee to correct department
        employee.setDepartment(department);

        employee = employeeRepository.save(employee);

        if (user.getEmployee() == null) {

            user.setEmployee(employee);
            userRepository.save(user);
        }
    }
}