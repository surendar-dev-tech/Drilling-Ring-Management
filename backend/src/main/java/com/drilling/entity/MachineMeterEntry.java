package com.drilling.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "machine_meter_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineMeterEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "daily_entry_id", nullable = false)
    private DailyEntry dailyEntry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @Column(name = "previous_meter")
    private Double previousMeter;

    @Column(name = "current_meter")
    private Double currentMeter;

    @Column(name = "running_hours")
    private Double runningHours;

    @Column(name = "diesel_used")
    private Double dieselUsed;
}
