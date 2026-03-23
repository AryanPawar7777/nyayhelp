package com.nyayhelp.authservice.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "lawyers")
public class Lawyer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    private String phone;

    private String specialization;

    private String experience;

    private String location;

    

    @Column(unique = true, nullable = false)
    private String barCouncilId; // verification ID for lawyers
    private String documentUrl;

      @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    private Long verifiedByAdminId; // admin id who verified

    private LocalDateTime verifiedAt; // timestamp




    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id")
    private Role role;
}
