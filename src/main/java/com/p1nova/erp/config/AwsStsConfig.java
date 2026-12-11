package com.p1nova.erp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sts.StsClient;

@Configuration
public class AwsStsConfig {

    @Value("${aws.region}")
    private String awsRegion;

    @Bean
    public StsClient stsClient() {

        return StsClient.builder()
                .region(Region.of(awsRegion))
                .build();
    }
}