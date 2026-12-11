package com.p1nova.erp.service;

import com.p1nova.erp.dto.FaceEnrollmentRequestDTO;
import com.p1nova.erp.dto.FaceEnrollmentResponseDTO;
import com.p1nova.erp.dto.FaceVerificationRequestDTO;
import java.util.Map;

public interface FaceService {

    String createLivenessSession();

    FaceEnrollmentResponseDTO enrollFace(
            FaceEnrollmentRequestDTO request
    );

    FaceEnrollmentResponseDTO getEnrollment(
            Long employeeId
    );

    FaceEnrollmentResponseDTO reEnrollFace(
            FaceEnrollmentRequestDTO request
    );

    boolean verifyFace(
            FaceVerificationRequestDTO request
    );

    Map<String, Object> getLivenessResult(String sessionId);

}