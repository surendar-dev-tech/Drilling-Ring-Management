package com.drilling.config;

import com.drilling.entity.*;
import com.drilling.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Database data initializer for the drilling rig system.
 * Inserts the starting values from the client's notebook so that the next daily entry
 * can auto-populate previous_meter, previous_um_meter, previous_ob_meter, previous_coal_meter, previous_um_hsd.
 *
 * Inserts:
 * - Rig: "Rig 105"
 * - Machines: Hitachi (multiplier 8), Doosan (multiplier 40)
 * - One baseline DailyEntry (2025-11-02) with initial UM/OB/Coal/HSD and zero consumption
 * - MachineMeterEntries for Hitachi and Doosan with previous_meter = current_meter (running_hours = 0, diesel_used = 0)
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class BaselineDataInitializer implements ApplicationRunner {

    private static final String INITIAL_RIG_NUMBER = "Rig 105";
    private static final LocalDate BASELINE_DATE = LocalDate.of(2025, 11, 2);

    // Initial machine meter values (previous = current => running_hours = 0, diesel_used = 0)
    private static final double HITACHI_PREV_METER = 13729.1;
    private static final double HITACHI_CURRENT_METER = 13729.1;
    private static final double DOOSAN_PREV_METER = 5742.0;
    private static final double DOOSAN_CURRENT_METER = 5742.0;

    // Initial daily entry values from client notebook
    private static final double INITIAL_UM_METER = 1625.0;
    private static final double INITIAL_OB_METER = 1625.0;
    private static final double INITIAL_COAL_METER = 257.0;
    private static final double INITIAL_AVAILABLE_HSD = 697.0;
    private static final double INITIAL_UM_HSD = 206.0;

    private final CompanyRepository companyRepository;
    private final RigRepository rigRepository;
    private final MachineRepository machineRepository;
    private final PasswordEncoder passwordEncoder;
    private final DailyEntryRepository dailyEntryRepository;
    private final MachineMeterEntryRepository machineMeterEntryRepository;
    private final DieselCalculationRepository dieselCalculationRepository;
    private final CumulativeReportRepository cumulativeReportRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        try {
            Rig rig = ensureRig();
            List<Machine> machines = ensureMachines(rig);
            ensureBaselineDailyEntry(rig, machines);
        } catch (Exception e) {
            log.warn("Drilling rig data initializer skipped or failed: {}", e.getMessage());
        }
    }

    private Company ensureDefaultCompany() {
        return companyRepository.findByEmail("default@company.local")
                .orElseGet(() -> {
                    Company c = Company.builder()
                            .companyName("Default Company")
                            .email("default@company.local")
                            .password(passwordEncoder.encode("changeme"))
                            .build();
                    c = companyRepository.save(c);
                    log.info("Created default company for baseline data");
                    return c;
                });
    }

    private Rig ensureRig() {
        Company company = ensureDefaultCompany();
        return rigRepository.findByCompanyIdAndRigNumber(company.getId(), INITIAL_RIG_NUMBER)
                .orElseGet(() -> {
                    Rig rig = Rig.builder()
                            .company(company)
                            .rigNumber(INITIAL_RIG_NUMBER)
                            .build();
                    rig = rigRepository.save(rig);
                    log.info("Created initial rig: {}", rig.getRigNumber());
                    return rig;
                });
    }

    private List<Machine> ensureMachines(Rig rig) {
        List<Machine> existing = machineRepository.findByRigId(rig.getId());
        boolean hasHitachi = existing.stream().anyMatch(m -> "Hitachi".equalsIgnoreCase(m.getMachineName()));
        boolean hasDoosan = existing.stream().anyMatch(m -> "Doosan".equalsIgnoreCase(m.getMachineName()));

        if (!hasHitachi) {
            Machine hitachi = Machine.builder()
                    .machineName("Hitachi")
                    .rig(rig)
                    .rpm(8.0)
                    .build();
            machineRepository.save(hitachi);
            existing.add(hitachi);
            log.info("Created machine: Hitachi (multiplier=8) for rig {}", rig.getRigNumber());
        }
        if (!hasDoosan) {
            Machine doosan = Machine.builder()
                    .machineName("Doosan")
                    .rig(rig)
                    .rpm(40.0)
                    .build();
            machineRepository.save(doosan);
            existing.add(doosan);
            log.info("Created machine: Doosan (multiplier=40) for rig {}", rig.getRigNumber());
        }
        return machineRepository.findByRigId(rig.getId());
    }

    private void ensureBaselineDailyEntry(Rig rig, List<Machine> machines) {
        if (dailyEntryRepository.findByRigIdAndDate(rig.getId(), BASELINE_DATE).isPresent()) {
            return;
        }

        // Baseline daily entry: opening balances, zero consumption
        DailyEntry entry = DailyEntry.builder()
                .date(BASELINE_DATE)
                .rig(rig)
                .totalHoles(0)
                .totalMeter(0.0)
                .todayUmMeter(0.0)
                .todayOb(0.0)
                .todayCoal(0.0)
                .previousUmMeter(INITIAL_UM_METER)
                .umMeter(INITIAL_UM_METER)
                .previousObMeter(INITIAL_OB_METER)
                .obMeter(INITIAL_OB_METER)
                .previousCoalMeter(INITIAL_COAL_METER)
                .coalMeter(INITIAL_COAL_METER)
                .availableHsd(INITIAL_AVAILABLE_HSD)
                .consumedHsd(0.0)
                .remainingHsd(INITIAL_AVAILABLE_HSD)
                .umHsd(INITIAL_UM_HSD)
                .build();
        entry = dailyEntryRepository.save(entry);

        DieselCalculation calc = DieselCalculation.builder()
                .dailyEntry(entry)
                .consumedHsd(0.0)
                .balanceHsd(INITIAL_AVAILABLE_HSD)
                .umHsd(INITIAL_UM_HSD)
                .build();
        dieselCalculationRepository.save(calc);
        entry.setDieselCalculation(calc);

        // Machine meter entries: previous = current => running_hours = 0, diesel_used = 0
        for (Machine machine : machines) {
            double prevMeter;
            double currMeter;
            if ("Hitachi".equalsIgnoreCase(machine.getMachineName())) {
                prevMeter = HITACHI_PREV_METER;
                currMeter = HITACHI_CURRENT_METER;
            } else if ("Doosan".equalsIgnoreCase(machine.getMachineName())) {
                prevMeter = DOOSAN_PREV_METER;
                currMeter = DOOSAN_CURRENT_METER;
            } else {
                continue;
            }
            MachineMeterEntry mme = MachineMeterEntry.builder()
                    .dailyEntry(entry)
                    .machine(machine)
                    .previousMeter(prevMeter)
                    .currentMeter(currMeter)
                    .runningHours(0.0)
                    .dieselUsed(0.0)
                    .build();
            machineMeterEntryRepository.save(mme);
        }

        CumulativeReport report = CumulativeReport.builder()
                .rig(rig)
                .reportDate(BASELINE_DATE)
                .previousUmMeter(INITIAL_UM_METER)
                .todayMeter(0.0)
                .umMeter(INITIAL_UM_METER)
                .previousObMeter(INITIAL_OB_METER)
                .todayOb(0.0)
                .obMeter(INITIAL_OB_METER)
                .previousCoalMeter(INITIAL_COAL_METER)
                .todayCoal(0.0)
                .coalMeter(INITIAL_COAL_METER)
                .previousCumHsd(INITIAL_UM_HSD)
                .todayHsd(0.0)
                .cumHsd(INITIAL_UM_HSD)
                .build();
        cumulativeReportRepository.save(report);

        log.info("Created baseline daily entry for rig {} on {} (um_meter={}, ob_meter={}, coal_meter={}, available_hsd={}, um_hsd={})",
                rig.getRigNumber(), BASELINE_DATE, INITIAL_UM_METER, INITIAL_OB_METER, INITIAL_COAL_METER, INITIAL_AVAILABLE_HSD, INITIAL_UM_HSD);
    }
}
