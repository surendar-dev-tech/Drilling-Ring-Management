package com.drilling.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DieselCalculationDto {

    private Long id;
    private Long dailyEntryId;
    private Double consumedHsd;
    private Double balanceHsd;
    private Double umHsd;
}
