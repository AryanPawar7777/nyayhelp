package com.nyayhelp.lawyerservice.dto;

import com.nyayhelp.lawyerservice.model.VerificationStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LawyerResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String specialization;
    private String experience;
    private String location;
    private String barCouncilId;
    private Boolean verified;
    private VerificationStatus verificationStatus;
    private String documentUrl;
}
