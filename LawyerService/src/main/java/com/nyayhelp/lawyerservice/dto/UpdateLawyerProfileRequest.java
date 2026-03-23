package com.nyayhelp.lawyerservice.dto;

import lombok.Data;

@Data
public class UpdateLawyerProfileRequest {

    private String fullName;
    private String phone;
    private String specialization;
    private String experience;
    private String location;
}
