package com.drilling.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyReportDto {

    private LocalDate date;
    private List<DailyEntryResponseDto> entries;
    private DashboardSummaryDto summary;
}
