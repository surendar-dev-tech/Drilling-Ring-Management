package com.drilling.dto;

import lombok.*;

import java.time.YearMonth;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyReportDto {

    private YearMonth month;
    private List<DailyEntryResponseDto> entries;
    private Double totalMeters;
    private Double totalDieselConsumed;
    private Integer totalHoles;
}
