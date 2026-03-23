package com.nyayhelp.lawyerservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lawyer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String barCouncilId;
    private String email;
    private String fullName;
    private String phone;
    private String specialization;
    private String experience;
    private String location;
    private String password;
    private String documentUrl;

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus;

    private Boolean verified;
    private LocalDateTime verifiedAt;
    private Long verifiedByAdminId;
}
