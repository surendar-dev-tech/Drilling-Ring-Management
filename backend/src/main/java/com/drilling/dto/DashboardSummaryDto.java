package com.drilling.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryDto {

    private Double totalMeterToday;
    private Double totalDieselConsumed;
    private Integer totalHolesDrilled;
    private Double remainingDiesel;
}
