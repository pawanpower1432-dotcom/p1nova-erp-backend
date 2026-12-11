package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.ProfileResponseDTO;
import com.p1nova.erp.dto.ProfileUpdateRequestDTO;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.UserRepository;
import com.p1nova.erp.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class ProfileServiceImpl implements ProfileService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public ProfileResponseDTO getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Employee employee = user.getEmployee();

        if (employee == null) {
            throw new ResourceNotFoundException("Employee profile not linked to this user");
        }

        Long departmentId = null;
        String departmentName = null;

        if (employee.getDepartment() != null) {
            departmentId = employee.getDepartment().getId();
            departmentName = employee.getDepartment().getDepartmentName();
        }

        return new ProfileResponseDTO(
                employee.getId(),
                user.getUsername(),
                user.getRole().name(),
                employee.getName(),
                employee.getEmail(),
                employee.getPhone(),
                departmentId,
                departmentName,
                employee.getDesignation(),
                employee.getSalary(),
                employee.getStatus(),
                employee.getProfilePhotoUrl()
        );
    }

    @Override
    public ProfileResponseDTO updateMyProfile(ProfileUpdateRequestDTO request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Employee employee = user.getEmployee();

        if (employee == null) {
            throw new ResourceNotFoundException("Employee profile not linked to this user");
        }

        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }

        employeeRepository.findByEmail(request.getEmail()).ifPresent(existingEmployee -> {
            if (!existingEmployee.getId().equals(employee.getId())) {
                throw new BadRequestException("Email already belongs to another employee");
            }
        });

        employee.setName(request.getName().trim());
        employee.setEmail(request.getEmail().trim());
        employee.setPhone(request.getPhone().trim());

        Employee updatedEmployee = employeeRepository.save(employee);

        Long departmentId = null;
        String departmentName = null;

        if (updatedEmployee.getDepartment() != null) {
            departmentId = updatedEmployee.getDepartment().getId();
            departmentName = updatedEmployee.getDepartment().getDepartmentName();
        }

        return new ProfileResponseDTO(
                updatedEmployee.getId(),
                user.getUsername(),
                user.getRole().name(),
                updatedEmployee.getName(),
                updatedEmployee.getEmail(),
                updatedEmployee.getPhone(),
                departmentId,
                departmentName,
                updatedEmployee.getDesignation(),
                updatedEmployee.getSalary(),
                updatedEmployee.getStatus(),
                updatedEmployee.getProfilePhotoUrl()
        );
    }

    @Override
    public String uploadProfilePhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Profile photo is required");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }

        if (file.getSize() > 15 * 1024 * 1024) {
            throw new IllegalArgumentException("Profile photo must not exceed 15MB");
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Employee employee = user.getEmployee();

        if (employee == null) {
            throw new ResourceNotFoundException("Employee profile not linked to this user");
        }

        try {
            Path uploadDirectory = Paths.get("uploads/profile-photos");
            Files.createDirectories(uploadDirectory);

            String extension = getFileExtension(file.getOriginalFilename());
            String fileName = UUID.randomUUID() + extension;
            Path filePath = uploadDirectory.resolve(fileName);

            Files.copy(
                    file.getInputStream(),
                    filePath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            String photoUrl = "/uploads/profile-photos/" + fileName;

            employee.setProfilePhotoUrl(photoUrl);
            employeeRepository.save(employee);

            return photoUrl;

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload profile photo", e);
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return ".jpg";
        }

        return fileName.substring(fileName.lastIndexOf("."));
    }
}
