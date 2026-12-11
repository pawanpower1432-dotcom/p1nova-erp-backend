package com.p1nova.erp.repository;

import com.p1nova.erp.entity.FaceEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FaceEnrollmentRepository
        extends JpaRepository<FaceEnrollment, Long> {

    Optional<FaceEnrollment> findByEmployeeId(Long employeeId);

    boolean existsByEmployeeId(Long employeeId);

    Optional<FaceEnrollment> findByBiometricReference(String biometricReference);
}