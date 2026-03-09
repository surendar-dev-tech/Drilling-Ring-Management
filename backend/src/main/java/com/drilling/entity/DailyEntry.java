package com.drilling.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "daily_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rig_id", nullable = false)
    private Rig rig;

    @Column(name = "total_holes")
    private Integer totalHoles;

    @Column(name = "total_meter")
    private Double totalMeter;

    @Column(name = "previous_hsd")
    private Double previousHsd;

    @Column(name = "new_hsd")
    private Double newHsd;

    /** available_hsd = previous_hsd + new_hsd (calculated). */
    @Column(name = "available_hsd")
    private Double availableHsd;

    @Column(name = "today_ob")
    private Double todayOb;

    @Column(name = "today_coal")
    private Double todayCoal;

    @Column(name = "previous_um_meter")
    private Double previousUmMeter;

    @Column(name = "today_um_meter")
    private Double todayUmMeter;

    @Column(name = "previous_ob_meter")
    private Double previousObMeter;

    @Column(name = "previous_coal_meter")
    private Double previousCoalMeter;

    @Column(name = "um_meter")
    private Double umMeter;

    @Column(name = "ob_meter")
    private Double obMeter;

    @Column(name = "coal_meter")
    private Double coalMeter;

    @Column(name = "consumed_hsd")
    private Double consumedHsd;

    @Column(name = "remaining_hsd")
    private Double remainingHsd;

    @Column(name = "um_hsd")
    private Double umHsd;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToOne(mappedBy = "dailyEntry", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private DieselCalculation dieselCalculation;

    @OneToMany(mappedBy = "dailyEntry", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id")
    @Builder.Default
    private List<MachineMeterEntry> machineMeterEntries = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
