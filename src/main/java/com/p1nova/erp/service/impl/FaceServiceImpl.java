package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.FaceEnrollmentRequestDTO;
import com.p1nova.erp.dto.FaceEnrollmentResponseDTO;
import com.p1nova.erp.dto.FaceVerificationRequestDTO;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.FaceEnrollment;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.FaceEnrollmentRepository;
import com.p1nova.erp.service.FaceService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.rekognition.RekognitionClient;
import software.amazon.awssdk.services.rekognition.model.CreateFaceLivenessSessionRequest;
import software.amazon.awssdk.services.rekognition.model.CreateFaceLivenessSessionRequestSettings;
import software.amazon.awssdk.services.rekognition.model.CreateFaceLivenessSessionResponse;
import software.amazon.awssdk.services.rekognition.model.GetFaceLivenessSessionResultsRequest;
import software.amazon.awssdk.services.rekognition.model.GetFaceLivenessSessionResultsResponse;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class FaceServiceImpl implements FaceService {

    @Autowired
    private FaceEnrollmentRepository faceEnrollmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ObjectProvider<RekognitionClient> rekognitionClientProvider;

    @Override
    public String createLivenessSession() {

        CreateFaceLivenessSessionRequest request =
                CreateFaceLivenessSessionRequest.builder()
                        .settings(
                                CreateFaceLivenessSessionRequestSettings
                                        .builder()
                                        .auditImagesLimit(0)
                                        .build()
                        )
                        .build();

        CreateFaceLivenessSessionResponse response =
                getRekognitionClient()
                        .createFaceLivenessSession(request);

        return response.sessionId();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getLivenessResult(
            String sessionId) {

        GetFaceLivenessSessionResultsRequest request =
                GetFaceLivenessSessionResultsRequest.builder()
                        .sessionId(sessionId)
                        .build();

        GetFaceLivenessSessionResultsResponse response =
                getRekognitionClient()
                        .getFaceLivenessSessionResults(request);

        Map<String, Object> result = new HashMap<>();

        result.put("sessionId", sessionId);
        result.put("status", response.status());
        result.put(
                "confidence",
                response.confidence()
        );

        return result;
    }

    @Override
    public FaceEnrollmentResponseDTO enrollFace(
            FaceEnrollmentRequestDTO request) {

        if (faceEnrollmentRepository.existsByEmployeeId(
                request.getEmployeeId())) {

            throw new IllegalStateException(
                    "Face enrollment already exists for this employee"
            );
        }

        Employee employee = employeeRepository.findById(
                request.getEmployeeId()
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Employee not found"
                )
        );

        FaceEnrollment enrollment = new FaceEnrollment();

        enrollment.setEmployee(employee);
        enrollment.setProvider(request.getProvider());
        enrollment.setBiometricReference(
                request.getBiometricReference()
        );
        enrollment.setActive(true);
        enrollment.setEnrolledAt(LocalDateTime.now());
        enrollment.setUpdatedAt(null);

        FaceEnrollment saved =
                faceEnrollmentRepository.save(enrollment);

        return FaceEnrollmentResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public FaceEnrollmentResponseDTO getEnrollment(
            Long employeeId) {

        FaceEnrollment enrollment =
                faceEnrollmentRepository
                        .findByEmployeeId(employeeId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Face enrollment not found"
                                )
                        );

        return FaceEnrollmentResponseDTO.fromEntity(enrollment);
    }

    @Override
    public FaceEnrollmentResponseDTO reEnrollFace(
            FaceEnrollmentRequestDTO request) {

        Employee employee = employeeRepository.findById(
                request.getEmployeeId()
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Employee not found"
                )
        );

        FaceEnrollment enrollment =
                faceEnrollmentRepository
                        .findByEmployeeId(request.getEmployeeId())
                        .orElse(null);

        if (enrollment == null) {
            return enrollFace(request);
        }

        enrollment.setProvider(request.getProvider());
        enrollment.setBiometricReference(
                request.getBiometricReference()
        );
        enrollment.setActive(true);
        enrollment.setUpdatedAt(LocalDateTime.now());

        FaceEnrollment saved =
                faceEnrollmentRepository.save(enrollment);

        return FaceEnrollmentResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verifyFace(
            FaceVerificationRequestDTO request) {

        FaceEnrollment enrollment =
                faceEnrollmentRepository
                        .findByEmployeeId(request.getEmployeeId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Face enrollment not found"
                                )
                        );

        if (!Boolean.TRUE.equals(enrollment.getActive())) {
            return false;
        }

        /*
         * Actual AWS face matching and final liveness
         * verification will be implemented after the
         * Face Liveness flow is connected to the frontend.
         *
         * Do not trust frontend livenessVerified as final result.
         */
        return false;
    }

    private RekognitionClient getRekognitionClient() {

        RekognitionClient client =
                rekognitionClientProvider.getIfAvailable();

        if (client == null) {
            throw new IllegalStateException(
                    "AWS Rekognition is currently disabled"
            );
        }

        return client;
    }
}