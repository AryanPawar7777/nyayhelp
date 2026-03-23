package com.nyayhelp.authservice.dto;

import lombok.Data;

@Data
public class RegisterClientRequest {
    private String fullName;
    private String email;
    private String password;
    private String phone;
    private String location;
}
