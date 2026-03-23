package com.nyayhelp.lawyerservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterLawyerRequest {

    @NotBlank
    private String fullName;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String phone;

    @NotBlank
    private String specialization;

    private String experience;

    @NotBlank
    private String location;

    @NotBlank
    private String barCouncilId;
}
