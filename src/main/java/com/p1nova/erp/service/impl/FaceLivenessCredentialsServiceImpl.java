package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.FaceLivenessCredentialsResponseDTO;
import com.p1nova.erp.service.FaceLivenessCredentialsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.model.AssumeRoleRequest;
import software.amazon.awssdk.services.sts.model.AssumeRoleResponse;
import software.amazon.awssdk.services.sts.model.Credentials;

@Service
public class FaceLivenessCredentialsServiceImpl
        implements FaceLivenessCredentialsService {

    private final StsClient stsClient;

    @Value("${aws.face-liveness.role-arn}")
    private String roleArn;

    @Value("${aws.region}")
    private String awsRegion;

    public FaceLivenessCredentialsServiceImpl(
            StsClient stsClient) {
        this.stsClient = stsClient;
    }

    @Override
    public FaceLivenessCredentialsResponseDTO getTemporaryCredentials() {

        AssumeRoleRequest request =
                AssumeRoleRequest.builder()
                        .roleArn(roleArn)
                        .roleSessionName(
                                "P1NOVA-FaceLivenessSession"
                        )
                        .durationSeconds(3600)
                        .build();

        AssumeRoleResponse response =
                stsClient.assumeRole(request);

        Credentials credentials =
                response.credentials();

        return new FaceLivenessCredentialsResponseDTO(
                credentials.accessKeyId(),
                credentials.secretAccessKey(),
                credentials.sessionToken(),
                awsRegion
        );
    }
}