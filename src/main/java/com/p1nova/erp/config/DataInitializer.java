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
                        passwordEncoder
                )
        );
    }

    private void initializeAccounts(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder) {

        Department hrDepartment = findOrCreateDepartment(
                departmentRepository, "HR", "Human Resources"
        );

        Department ceoDepartment = findOrCreateDepartment(
                departmentRepository, "CEO", "Executive"
        );

        initializeUser(
                userRepository, employeeRepository, passwordEncoder,
                Role.HR, "hr", hrPassword, hrEmail,
                "HR Admin", "HR Manager", "9999999999",
                hrDepartment
        );

        initializeUser(
                userRepository, employeeRepository, passwordEncoder,
                Role.CEO, "ceo", ceoPassword, ceoEmail,
                "CEO Admin", "Chief Executive Officer", "9999999998",
                ceoDepartment
        );

        System.out.println(
                "P1NOVA HR and CEO initialization completed."
        );
    }

    private Department findOrCreateDepartment(
            DepartmentRepository repository,
            String code,
            String name) {

        return repository.findAll().stream()
                .filter(d -> code.equalsIgnoreCase(
                        d.getDepartmentCode()))
                .findFirst()
                .orElseGet(() -> {
                    Department department = new Department();
                    department.setDepartmentCode(code);
                    department.setDepartmentName(name);
                    return repository.save(department);
                });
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

        // Always look up by the unique username first.
        User user = userRepository
                .findByUsernameForUpdate(username)
                .orElse(null);

        // Fallback lookup before considering account creation.
        if (user == null) {
            user = userRepository.findByUsername(username)
                    .orElse(null);
        }

        boolean newUser = (user == null);

        if (newUser) {
            if (bootstrapPassword == null
                    || bootstrapPassword.isBlank()) {
                throw new IllegalStateException(
                        "Missing bootstrap password for " + username
                );
            }

            user = new User();
            user.setUsername(username);
            user.setPassword(
                    passwordEncoder.encode(bootstrapPassword)
            );
        }

        // Correct the role of the confirmed bootstrap account.
        if (user.getRole() != role) {
            user.setRole(role);
        }

        // Reuse the linked employee profile whenever available.
        Employee employee = user.getEmployee();

        if (employee == null) {
            if (email == null || email.isBlank()) {
                throw new IllegalStateException(
                        "Missing bootstrap email for " + username
                );
            }

            employee = new Employee();
            employee.setName(employeeName);
            employee.setEmail(email);
            employee.setPhone(phone);
            employee.setDesignation(designation);
            employee.setSalary(role == Role.HR ? 50000.0 : 0.0);
            employee.setStatus(EmployeeStatus.ACTIVE);
        }

        // Update department without replacing the employee profile.
        employee.setDepartment(department);
        employee = employeeRepository.save(employee);

        // Link the employee and save the user once.
        user.setEmployee(employee);
        userRepository.save(user);

        System.out.println(
                "Bootstrap account checked: " + username
                        + " | Role: " + role
                        + " | New account: " + newUser
        );
    }
}