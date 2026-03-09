package com.drilling.dto;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDto {

    private Long id;
    private String employeeName;
    private String employeeId;
    private String email;
    private String mobileNumber;
    private String role;
    private Long assignedRigId;
    private String assignedRigNumber;
    private LocalDate joiningDate;
    private String status;
    private Instant createdAt;
}
