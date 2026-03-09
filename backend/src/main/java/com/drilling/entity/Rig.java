package com.drilling.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rigs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "rig_number", nullable = false)
    private String rigNumber;

    @Column(name = "location")
    private String location;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "rig", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Machine> machines = new ArrayList<>();

    @OneToMany(mappedBy = "rig", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DailyEntry> dailyEntries = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
