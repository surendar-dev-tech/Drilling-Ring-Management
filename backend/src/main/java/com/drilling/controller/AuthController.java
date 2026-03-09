package com.drilling.controller;

import com.drilling.dto.*;
import com.drilling.entity.Company;
import com.drilling.security.JwtUtil;
import com.drilling.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/company")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final CompanyService companyService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private static final String ROLE_COMPANY_ADMIN = "ROLE_COMPANY_ADMIN";

    @PostMapping("/register")
    public ResponseEntity<LoginResponseDto> register(@Valid @RequestBody CompanyRegisterRequestDto dto) {
        Company company = companyService.register(dto);
        String token = jwtUtil.generateToken(company.getId(), company.getEmail(), List.of(ROLE_COMPANY_ADMIN));
        LoginResponseDto response = LoginResponseDto.builder()
                .token(token)
                .email(company.getEmail())
                .companyId(company.getId())
                .companyName(company.getCompanyName())
                .role(ROLE_COMPANY_ADMIN)
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody CompanyLoginRequestDto dto) {
        Company company = companyService.findByEmail(dto.getEmail());
        if (!passwordEncoder.matches(dto.getPassword(), company.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(company.getId(), company.getEmail(), List.of(ROLE_COMPANY_ADMIN));
        LoginResponseDto response = LoginResponseDto.builder()
                .token(token)
                .email(company.getEmail())
                .companyId(company.getId())
                .companyName(company.getCompanyName())
                .role(ROLE_COMPANY_ADMIN)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<CompanyProfileDto> getProfile() {
        return ResponseEntity.ok(companyService.getCurrentCompanyProfile());
    }

    @PutMapping("/profile/update")
    public ResponseEntity<CompanyProfileDto> updateProfile(@Valid @RequestBody CompanyProfileDto dto) {
        return ResponseEntity.ok(companyService.updateProfile(dto));
    }
}
