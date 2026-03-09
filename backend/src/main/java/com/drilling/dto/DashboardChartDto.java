package com.drilling.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardChartDto {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DayPoint {
        private LocalDate date;
        private double totalMeter;
        private double dieselConsumed;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RigPoint {
        private String rigNumber;
        private double totalMeter;
        private double dieselConsumed;
    }

    private List<DayPoint> dailyProduction;
    private List<RigPoint> rigPerformance;
}
