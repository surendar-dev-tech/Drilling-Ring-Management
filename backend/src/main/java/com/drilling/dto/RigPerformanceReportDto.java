package com.drilling.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RigPerformanceReportDto {

    private RigDto rig;
    private List<DailyEntryResponseDto> recentEntries;
    private DashboardSummaryDto summary;
}
