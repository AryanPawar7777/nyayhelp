package com.nyayhelp.lawyerservice.dto;

import com.nyayhelp.lawyerservice.model.VerificationStatus;
import lombok.Data;

@Data
public class UpdateVerificationStatusRequest {
    private VerificationStatus verificationStatus;
    private Long adminId;
}
