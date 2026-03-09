package com.drilling.service;

import com.drilling.dto.CompanyProfileDto;
import com.drilling.dto.CompanyRegisterRequestDto;
import com.drilling.entity.Company;
import com.drilling.repository.CompanyRepository;
import com.drilling.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String ROLE_COMPANY_ADMIN = "ROLE_COMPANY_ADMIN";

    @Transactional
    public Company register(CompanyRegisterRequestDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new RuntimeException("Password and confirm password do not match");
        }
        if (companyRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already registered: " + dto.getEmail());
        }
        Company company = Company.builder()
                .companyName(dto.getCompanyName())
                .email(dto.getEmail())
                .mobileNumber(dto.getMobileNumber())
                .address(dto.getAddress())
                .password(passwordEncoder.encode(dto.getPassword()))
                .build();
        return companyRepository.save(company);
    }

    @Transactional(readOnly = true)
    public Company findByEmail(String email) {
        return companyRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Company not found with email: " + email));
    }

    @Transactional(readOnly = true)
    public Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public CompanyProfileDto getCurrentCompanyProfile() {
        Long companyId = SecurityUtils.getCurrentCompanyId();
        if (companyId == null) {
            throw new RuntimeException("Not authenticated");
        }
        Company company = findById(companyId);
        return CompanyProfileDto.builder()
                .id(company.getId())
                .companyName(company.getCompanyName())
                .email(company.getEmail())
                .mobileNumber(company.getMobileNumber())
                .address(company.getAddress())
                .gstNumber(company.getGstNumber())
                .contactPerson(company.getContactPerson())
                .logoPath(company.getLogoPath())
                .createdAt(company.getCreatedAt())
                .build();
    }

    @Transactional
    public CompanyProfileDto updateProfile(CompanyProfileDto dto) {
        Company company = findById(SecurityUtils.getCurrentCompanyId());
        company.setCompanyName(dto.getCompanyName());
        company.setMobileNumber(dto.getMobileNumber());
        company.setAddress(dto.getAddress());
        company.setGstNumber(dto.getGstNumber());
        company.setContactPerson(dto.getContactPerson());
        if (dto.getLogoPath() != null) {
            company.setLogoPath(dto.getLogoPath());
        }
        company = companyRepository.save(company);
        return getCurrentCompanyProfile();
    }
}
