package com.p1nova.erp.repository;

import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.enums.EmployeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByStatus(EmployeeStatus status);

    Optional<Employee> findByEmail(String email);

    List<Employee> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingOrDesignationContainingIgnoreCase(
            String name,
            String email,
            String phone,
            String designation
    );
}