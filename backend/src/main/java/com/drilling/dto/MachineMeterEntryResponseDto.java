package com.drilling.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineMeterEntryResponseDto {

    private Long id;
    private Long machineId;
    private String machineName;
    private Double previousMeter;
    private Double currentMeter;
    private Double runningHours;
    private Double dieselUsed;
}
