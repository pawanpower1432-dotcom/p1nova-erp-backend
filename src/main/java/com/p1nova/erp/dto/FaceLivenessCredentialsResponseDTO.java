package com.p1nova.erp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FaceLivenessCredentialsResponseDTO {

    private String accessKeyId;
    private String secretAccessKey;
    private String sessionToken;
    private String region;
}