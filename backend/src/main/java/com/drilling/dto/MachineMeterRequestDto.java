package com.drilling.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineMeterRequestDto {

    private Long machineId;
    private Double previousMeter;
    private Double currentMeter;
}
