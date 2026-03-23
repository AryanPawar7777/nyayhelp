package com.nyayhelp.authservice.dto;

import lombok.Data;

@Data
public class RegisterLawyerRequest {
    private String fullName;
    private String email;
    private String password;
    private String phone;
    private String specialization;
    private String experience;
    private String location;
    private String barCouncilId;
}
