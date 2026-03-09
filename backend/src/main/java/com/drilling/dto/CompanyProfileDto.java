package com.drilling.dto;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyProfileDto {

    private Long id;
    private String companyName;
    private String email;
    private String mobileNumber;
    private String address;
    private String gstNumber;
    private String contactPerson;
    private String logoPath;
    private Instant createdAt;
}
