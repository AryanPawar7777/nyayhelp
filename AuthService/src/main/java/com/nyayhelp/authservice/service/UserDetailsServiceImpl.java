package com.nyayhelp.authservice.service;

import com.nyayhelp.authservice.model.Admin;
import com.nyayhelp.authservice.model.Client;
import com.nyayhelp.authservice.model.Lawyer;
import com.nyayhelp.authservice.repository.AdminRepository;
import com.nyayhelp.authservice.repository.ClientRepository;
import com.nyayhelp.authservice.repository.LawyerRepository;
import com.nyayhelp.authservice.model.VerificationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final ClientRepository clientRepository;
    private final LawyerRepository lawyerRepository;
    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // 1. Check Admin
        Admin admin = adminRepository.findByEmail(email).orElse(null);
        if (admin != null) {
            GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_ADMIN");
            return new User(admin.getEmail(), admin.getPassword(), Collections.singletonList(authority));
        }

        // 2. Check for Client
        Client client = clientRepository.findByEmail(email).orElse(null);
        if (client != null) {
            GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_CLIENT");
            return new User(client.getEmail(), client.getPassword(), Collections.singletonList(authority));
        }

        // 3. Check for Lawyer
        Lawyer lawyer = lawyerRepository.findByEmail(email).orElse(null);
        if (lawyer != null) {
            // Block login for unverified lawyers
            if (lawyer.getVerificationStatus() != VerificationStatus.APPROVED) {
                throw new UsernameNotFoundException("Lawyer not verified by admin");
            }

            GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_LAWYER");
            return new User(lawyer.getEmail(), lawyer.getPassword(), Collections.singletonList(authority));
        }

        // 4. No user found
        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}
