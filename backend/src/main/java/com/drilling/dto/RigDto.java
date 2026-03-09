package com.drilling.dto;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RigDto {

    private Long id;
    private String rigNumber;
    private String location;
    private Instant createdAt;
}
