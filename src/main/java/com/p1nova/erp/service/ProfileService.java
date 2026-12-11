package com.p1nova.erp.service;

import com.p1nova.erp.dto.ProfileResponseDTO;
import com.p1nova.erp.dto.ProfileUpdateRequestDTO;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {

    ProfileResponseDTO getMyProfile();

    String uploadProfilePhoto(MultipartFile file);

    ProfileResponseDTO updateMyProfile(ProfileUpdateRequestDTO request);

}