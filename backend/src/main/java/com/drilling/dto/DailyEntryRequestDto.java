package com.drilling.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyEntryRequestDto {

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Rig ID is required")
    private Long rigId;

    private Integer totalHoles;
    private Double totalMeter;
    private Double previousHsd;
    private Double newHsd;
    /** User-entered remaining HSD (e.g. from notebook). */
    private Double remainingHsd;
    private Double todayUmMeter;
    private Double todayOb;
    private Double todayCoal;

    private List<@Valid MachineMeterRequestDto> machineMeters;
}
