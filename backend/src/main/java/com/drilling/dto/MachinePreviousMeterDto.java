package com.drilling.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachinePreviousMeterDto {

    private Long machineId;
    private Double previousMeter;
}
