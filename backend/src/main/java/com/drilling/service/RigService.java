package com.drilling.service;

import com.drilling.dto.RigDto;
import com.drilling.entity.Company;
import com.drilling.entity.Rig;
import com.drilling.repository.CompanyRepository;
import com.drilling.repository.RigRepository;
import com.drilling.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RigService {

    private final RigRepository rigRepository;
    private final CompanyRepository companyRepository;

    private Long currentCompanyId() {
        Long id = SecurityUtils.getCurrentCompanyId();
        if (id == null) throw new RuntimeException("Not authenticated");
        return id;
    }

    @Transactional(readOnly = true)
    public List<RigDto> findAll() {
        return rigRepository.findByCompanyId(currentCompanyId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RigDto findById(Long id) {
        Rig rig = rigRepository.findByIdAndCompanyId(id, currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Rig not found with id: " + id));
        return toDto(rig);
    }

    @Transactional
    public RigDto create(RigDto dto) {
        Long companyId = currentCompanyId();
        if (rigRepository.existsByCompanyIdAndRigNumber(companyId, dto.getRigNumber())) {
            throw new RuntimeException("Rig number already exists: " + dto.getRigNumber());
        }
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        Rig rig = Rig.builder()
                .company(company)
                .rigNumber(dto.getRigNumber())
                .location(dto.getLocation())
                .build();
        rig = rigRepository.save(rig);
        return toDto(rig);
    }

    @Transactional
    public RigDto update(Long id, RigDto dto) {
        Rig rig = rigRepository.findByIdAndCompanyId(id, currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Rig not found with id: " + id));
        if (rigRepository.existsByCompanyIdAndRigNumber(rig.getCompany().getId(), dto.getRigNumber())
                && !rig.getRigNumber().equals(dto.getRigNumber())) {
            throw new RuntimeException("Rig number already exists: " + dto.getRigNumber());
        }
        rig.setRigNumber(dto.getRigNumber());
        rig.setLocation(dto.getLocation());
        rig = rigRepository.save(rig);
        return toDto(rig);
    }

    @Transactional
    public void delete(Long id) {
        Rig rig = rigRepository.findByIdAndCompanyId(id, currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Rig not found with id: " + id));
        rigRepository.delete(rig);
    }

    private RigDto toDto(Rig rig) {
        return RigDto.builder()
                .id(rig.getId())
                .rigNumber(rig.getRigNumber())
                .location(rig.getLocation())
                .createdAt(rig.getCreatedAt())
                .build();
    }
}
