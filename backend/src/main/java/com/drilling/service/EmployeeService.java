package com.drilling.service;

import com.drilling.dto.EmployeeDto;
import com.drilling.entity.Company;
import com.drilling.entity.Employee;
import com.drilling.entity.Rig;
import com.drilling.repository.CompanyRepository;
import com.drilling.repository.EmployeeRepository;
import com.drilling.repository.RigRepository;
import com.drilling.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final CompanyRepository companyRepository;
    private final RigRepository rigRepository;

    private Long currentCompanyId() {
        Long id = SecurityUtils.getCurrentCompanyId();
        if (id == null) throw new RuntimeException("Not authenticated");
        return id;
    }

    @Transactional(readOnly = true)
    public List<EmployeeDto> findAll() {
        return employeeRepository.findByCompanyIdOrderByEmployeeName(currentCompanyId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeDto> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        return employeeRepository.searchByCompanyId(currentCompanyId(), query.trim()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EmployeeDto findById(Long id) {
        Employee e = employeeRepository.findByIdAndCompanyId(id, currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        return toDto(e);
    }

    @Transactional
    public EmployeeDto create(EmployeeDto dto) {
        Company company = companyRepository.findById(currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));
        if (dto.getEmployeeId() != null && !dto.getEmployeeId().isBlank()
                && employeeRepository.existsByCompanyIdAndEmployeeId(currentCompanyId(), dto.getEmployeeId())) {
            throw new RuntimeException("Employee ID already exists: " + dto.getEmployeeId());
        }
        Rig assignedRig = null;
        if (dto.getAssignedRigId() != null) {
            assignedRig = rigRepository.findByIdAndCompanyId(dto.getAssignedRigId(), currentCompanyId())
                    .orElse(null);
        }
        Employee emp = Employee.builder()
                .company(company)
                .employeeName(dto.getEmployeeName())
                .employeeId(dto.getEmployeeId())
                .email(dto.getEmail())
                .mobileNumber(dto.getMobileNumber())
                .role(dto.getRole())
                .assignedRig(assignedRig)
                .joiningDate(dto.getJoiningDate())
                .status(dto.getStatus() != null ? dto.getStatus() : "Active")
                .build();
        emp = employeeRepository.save(emp);
        return toDto(emp);
    }

    @Transactional
    public EmployeeDto update(Long id, EmployeeDto dto) {
        Employee emp = employeeRepository.findByIdAndCompanyId(id, currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        if (dto.getEmployeeId() != null && !dto.getEmployeeId().isBlank()
                && !dto.getEmployeeId().equals(emp.getEmployeeId())
                && employeeRepository.existsByCompanyIdAndEmployeeId(currentCompanyId(), dto.getEmployeeId())) {
            throw new RuntimeException("Employee ID already exists: " + dto.getEmployeeId());
        }
        Rig assignedRig = null;
        if (dto.getAssignedRigId() != null) {
            assignedRig = rigRepository.findByIdAndCompanyId(dto.getAssignedRigId(), currentCompanyId())
                    .orElse(null);
        }
        emp.setEmployeeName(dto.getEmployeeName());
        emp.setEmployeeId(dto.getEmployeeId());
        emp.setEmail(dto.getEmail());
        emp.setMobileNumber(dto.getMobileNumber());
        emp.setRole(dto.getRole());
        emp.setAssignedRig(assignedRig);
        emp.setJoiningDate(dto.getJoiningDate());
        emp.setStatus(dto.getStatus() != null ? dto.getStatus() : emp.getStatus());
        emp = employeeRepository.save(emp);
        return toDto(emp);
    }

    @Transactional
    public void delete(Long id) {
        Employee emp = employeeRepository.findByIdAndCompanyId(id, currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        employeeRepository.delete(emp);
    }

    private EmployeeDto toDto(Employee e) {
        return EmployeeDto.builder()
                .id(e.getId())
                .employeeName(e.getEmployeeName())
                .employeeId(e.getEmployeeId())
                .email(e.getEmail())
                .mobileNumber(e.getMobileNumber())
                .role(e.getRole())
                .assignedRigId(e.getAssignedRig() != null ? e.getAssignedRig().getId() : null)
                .assignedRigNumber(e.getAssignedRig() != null ? e.getAssignedRig().getRigNumber() : null)
                .joiningDate(e.getJoiningDate())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
