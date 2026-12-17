package com.p1nova.erp.repository;

import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.username = :username")
    Optional<User> findByUsernameForUpdate(
            @Param("username") String username);

    Optional<User> findByUsername(String username);

    Optional <User> findByEmployeeId(Long employeeId);

    List<User> findByRole(Role role);
}