package com.p1nova.erp.repository;

import com.p1nova.erp.entity.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShiftRepository
        extends JpaRepository<Shift, Long> {

    Optional<Shift> findByNameIgnoreCase(
            String name
    );

    List<Shift> findByActiveTrue();
}