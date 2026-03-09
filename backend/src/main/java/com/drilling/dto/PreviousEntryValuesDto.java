package com.drilling.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreviousEntryValuesDto {

    private Double previousHsd;
    private Double previousUmMeter;
    private Double previousObMeter;
    private Double previousCoalMeter;
    /** Previous day's um_hsd for formula: um_hsd = previous_um_hsd + remaining_hsd */
    private Double previousUmHsd;
    private List<MachinePreviousMeterDto> machineMeters;
}
