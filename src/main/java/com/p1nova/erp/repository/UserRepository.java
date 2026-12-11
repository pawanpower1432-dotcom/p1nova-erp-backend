package com.p1nova.erp.repository;

import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional <User> findByEmployeeId(Long employeeId);

    List<User> findByRole(Role role);
}