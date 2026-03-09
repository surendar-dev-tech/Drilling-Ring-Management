package com.drilling.service;

import com.drilling.dto.*;
import com.drilling.entity.CumulativeReport;
import com.drilling.entity.DailyEntry;
import com.drilling.entity.DieselCalculation;
import com.drilling.entity.Machine;
import com.drilling.entity.MachineMeterEntry;
import com.drilling.entity.Rig;
import com.drilling.repository.CumulativeReportRepository;
import com.drilling.repository.DailyEntryRepository;
import com.drilling.repository.DieselCalculationRepository;
import com.drilling.repository.MachineRepository;
import com.drilling.repository.MachineMeterEntryRepository;
import com.drilling.repository.RigRepository;
import com.drilling.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DailyEntryService {

    private final DailyEntryRepository dailyEntryRepository;
    private final RigRepository rigRepository;
    private final MachineRepository machineRepository;
    private final MachineMeterEntryRepository machineMeterEntryRepository;
    private final DieselCalculationRepository dieselCalculationRepository;
    private final CumulativeReportRepository cumulativeReportRepository;
    private final DailyEntryCalculationService calculationService;

    private Long currentCompanyId() {
        Long id = SecurityUtils.getCurrentCompanyId();
        if (id == null) throw new RuntimeException("Not authenticated");
        return id;
    }

    @Transactional
    public DailyEntryResponseDto create(DailyEntryRequestDto request) {
        Rig rig = rigRepository.findByIdAndCompanyId(request.getRigId(), currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Rig not found with id: " + request.getRigId()));

        Optional<DailyEntry> existing = dailyEntryRepository.findByRigIdAndDate(rig.getId(), request.getDate());
        if (existing.isPresent()) {
            throw new RuntimeException("Daily entry already exists for rig " + rig.getRigNumber() + " on " + request.getDate());
        }

        DailyEntry entry = mapToEntity(request, rig);

        Optional<DailyEntry> lastOpt = dailyEntryRepository.findTopByRigIdOrderByDateDesc(rig.getId());
        double prevUm = 0, prevOb = 0, prevCoal = 0;
        if (lastOpt.isPresent()) {
            DailyEntry last = lastOpt.get();
            if (last.getUmMeter() != null) {
                prevUm = last.getUmMeter();
                prevOb = nullSafe(last.getObMeter());
                prevCoal = nullSafe(last.getCoalMeter());
            } else {
                Optional<CumulativeReport> crOpt = cumulativeReportRepository.findByRigIdAndReportDate(rig.getId(), last.getDate());
                if (crOpt.isPresent()) {
                    CumulativeReport cr = crOpt.get();
                    prevUm = nullSafe(cr.getUmMeter());
                    prevOb = nullSafe(cr.getObMeter());
                    prevCoal = nullSafe(cr.getCoalMeter());
                }
            }
        }
        entry.setPreviousUmMeter(prevUm);
        entry.setPreviousObMeter(prevOb);
        entry.setPreviousCoalMeter(prevCoal);

        entry = dailyEntryRepository.save(entry);

        List<MachineMeterEntry> meterEntries = new ArrayList<>();
        if (request.getMachineMeters() != null) {
            for (MachineMeterRequestDto dto : request.getMachineMeters()) {
                Machine machine = machineRepository.findById(dto.getMachineId())
                        .orElseThrow(() -> new RuntimeException("Machine not found: " + dto.getMachineId()));
                if (!machine.getRig().getCompany().getId().equals(currentCompanyId())) {
                    throw new RuntimeException("Machine not found: " + dto.getMachineId());
                }
                MachineMeterEntry mme = MachineMeterEntry.builder()
                        .dailyEntry(entry)
                        .machine(machine)
                        .previousMeter(dto.getPreviousMeter())
                        .currentMeter(dto.getCurrentMeter())
                        .build();
                mme = machineMeterEntryRepository.save(mme);
                meterEntries.add(mme);
            }
            entry.getMachineMeterEntries().addAll(meterEntries);
        }

        BigDecimal previousUmHsd = lastOpt
                .filter(e -> e.getUmHsd() != null)
                .map(e -> BigDecimal.valueOf(e.getUmHsd()))
                .orElse(BigDecimal.ZERO);

        calculationService.calculateDailyEntry(entry, previousUmHsd);
        entry = dailyEntryRepository.save(entry);

        double consumedHsd = nullSafe(entry.getConsumedHsd());
        double remainingHsd = nullSafe(entry.getRemainingHsd());
        double umHsd = nullSafe(entry.getUmHsd());

        DieselCalculation calc = DieselCalculation.builder()
                .dailyEntry(entry)
                .consumedHsd(consumedHsd)
                .balanceHsd(remainingHsd)
                .umHsd(umHsd)
                .build();
        calc = dieselCalculationRepository.save(calc);
        entry.setDieselCalculation(calc);

        CumulativeReport report = computeCumulativeReport(entry);
        cumulativeReportRepository.save(report);

        return toResponseDto(entry);
    }

    @Transactional(readOnly = true)
    public DailyEntryResponseDto getById(Long id) {
        DailyEntry entry = dailyEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Daily entry not found with id: " + id));
        if (!entry.getRig().getCompany().getId().equals(currentCompanyId())) {
            throw new RuntimeException("Daily entry not found with id: " + id);
        }
        DailyEntryResponseDto dto = toResponseDto(entry);
        Optional<DailyEntry> prevOpt = dailyEntryRepository.findTopByRigIdAndDateBeforeOrderByDateDesc(entry.getRig().getId(), entry.getDate());
        prevOpt.ifPresent(prev -> dto.setPreviousUmHsd(prev.getUmHsd()));
        return dto;
    }

    @Transactional(readOnly = true)
    public List<DailyEntryResponseDto> getEntries() {
        return dailyEntryRepository.findByRig_Company_IdOrderByDateDesc(currentCompanyId(), Pageable.unpaged()).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DailyEntryResponseDto> getDailyEntries(LocalDate date) {
        return dailyEntryRepository.findByRig_Company_IdAndDate(currentCompanyId(), date).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DailyEntryResponseDto> getEntriesByRig(Long rigId, int limit) {
        rigRepository.findByIdAndCompanyId(rigId, currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Rig not found with id: " + rigId));
        return dailyEntryRepository.findByRigIdOrderByDateDesc(rigId, PageRequest.of(0, limit)).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public DailyEntryResponseDto update(Long id, DailyEntryRequestDto request) {
        DailyEntry entry = dailyEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Daily entry not found with id: " + id));
        if (!entry.getRig().getCompany().getId().equals(currentCompanyId())) {
            throw new RuntimeException("Daily entry not found with id: " + id);
        }
        Rig rig = entry.getRig();
        if (!rig.getId().equals(request.getRigId())) {
            rig = rigRepository.findByIdAndCompanyId(request.getRigId(), currentCompanyId())
                    .orElseThrow(() -> new RuntimeException("Rig not found with id: " + request.getRigId()));
            entry.setRig(rig);
        }
        // Check date uniqueness (excluding this entry)
        Optional<DailyEntry> sameDate = dailyEntryRepository.findByRigIdAndDate(rig.getId(), request.getDate());
        if (sameDate.isPresent() && !sameDate.get().getId().equals(id)) {
            throw new RuntimeException("Daily entry already exists for rig " + rig.getRigNumber() + " on " + request.getDate());
        }
        entry.setDate(request.getDate());
        entry.setTotalHoles(request.getTotalHoles());
        entry.setTotalMeter(request.getTotalMeter());
        entry.setPreviousHsd(request.getPreviousHsd());
        entry.setNewHsd(request.getNewHsd());
        entry.setTodayUmMeter(request.getTodayUmMeter());
        entry.setTodayOb(request.getTodayOb());
        entry.setTodayCoal(request.getTodayCoal());

        // Previous values from the entry before this one by date
        Optional<DailyEntry> prevOpt = dailyEntryRepository.findTopByRigIdAndDateBeforeOrderByDateDesc(rig.getId(), entry.getDate());
        double prevUm = 0, prevOb = 0, prevCoal = 0;
        if (prevOpt.isPresent()) {
            DailyEntry prev = prevOpt.get();
            prevUm = nullSafe(prev.getUmMeter());
            prevOb = nullSafe(prev.getObMeter());
            prevCoal = nullSafe(prev.getCoalMeter());
        }
        entry.setPreviousUmMeter(prevUm);
        entry.setPreviousObMeter(prevOb);
        entry.setPreviousCoalMeter(prevCoal);

        // Replace machine meter entries (orphanRemoval will delete removed entries)
        entry.getMachineMeterEntries().clear();
        entry = dailyEntryRepository.save(entry);

        if (request.getMachineMeters() != null) {
            for (MachineMeterRequestDto dto : request.getMachineMeters()) {
                Machine machine = machineRepository.findById(dto.getMachineId())
                        .orElseThrow(() -> new RuntimeException("Machine not found: " + dto.getMachineId()));
                if (!machine.getRig().getCompany().getId().equals(currentCompanyId())) {
                    throw new RuntimeException("Machine not found: " + dto.getMachineId());
                }
                MachineMeterEntry mme = MachineMeterEntry.builder()
                        .dailyEntry(entry)
                        .machine(machine)
                        .previousMeter(dto.getPreviousMeter())
                        .currentMeter(dto.getCurrentMeter())
                        .build();
                mme = machineMeterEntryRepository.save(mme);
                entry.getMachineMeterEntries().add(mme);
            }
        }

        BigDecimal previousUmHsd = prevOpt
                .filter(e -> e.getUmHsd() != null)
                .map(e -> BigDecimal.valueOf(e.getUmHsd()))
                .orElse(BigDecimal.ZERO);
        calculationService.calculateDailyEntry(entry, previousUmHsd);
        entry = dailyEntryRepository.save(entry);

        DieselCalculation calc = entry.getDieselCalculation();
        if (calc != null) {
            calc.setConsumedHsd(nullSafe(entry.getConsumedHsd()));
            calc.setBalanceHsd(nullSafe(entry.getRemainingHsd()));
            calc.setUmHsd(nullSafe(entry.getUmHsd()));
            dieselCalculationRepository.save(calc);
        } else {
            calc = DieselCalculation.builder()
                    .dailyEntry(entry)
                    .consumedHsd(nullSafe(entry.getConsumedHsd()))
                    .balanceHsd(nullSafe(entry.getRemainingHsd()))
                    .umHsd(nullSafe(entry.getUmHsd()))
                    .build();
            dieselCalculationRepository.save(calc);
            entry.setDieselCalculation(calc);
        }

        Optional<CumulativeReport> reportOpt = cumulativeReportRepository.findByRigIdAndReportDate(rig.getId(), entry.getDate());
        final Rig reportRig = rig;
        final LocalDate reportDate = entry.getDate();
        CumulativeReport report = reportOpt.orElseGet(() -> CumulativeReport.builder().rig(reportRig).reportDate(reportDate).build());
        report.setPreviousUmMeter(entry.getPreviousUmMeter());
        report.setTodayMeter(nullSafe(entry.getTodayUmMeter()));
        report.setUmMeter(nullSafe(entry.getUmMeter()));
        report.setPreviousObMeter(entry.getPreviousObMeter());
        report.setTodayOb(nullSafe(entry.getTodayOb()));
        report.setObMeter(nullSafe(entry.getObMeter()));
        report.setPreviousCoalMeter(entry.getPreviousCoalMeter());
        report.setTodayCoal(nullSafe(entry.getTodayCoal()));
        report.setCoalMeter(nullSafe(entry.getCoalMeter()));
        report.setPreviousCumHsd(previousUmHsd.doubleValue());
        report.setTodayHsd(nullSafe(entry.getPreviousHsd()) + nullSafe(entry.getNewHsd()));
        report.setCumHsd(nullSafe(entry.getUmHsd()));
        cumulativeReportRepository.save(report);

        return toResponseDto(entry);
    }

    @Transactional
    public void delete(Long id) {
        DailyEntry entry = dailyEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Daily entry not found with id: " + id));
        if (!entry.getRig().getCompany().getId().equals(currentCompanyId())) {
            throw new RuntimeException("Daily entry not found with id: " + id);
        }
        Long rigId = entry.getRig().getId();
        LocalDate date = entry.getDate();
        cumulativeReportRepository.findByRigIdAndReportDate(rigId, date).ifPresent(cumulativeReportRepository::delete);
        dailyEntryRepository.delete(entry);
    }

    /**
     * Returns previous values for the next daily entry: last entry's machine current meters
     * become previous, and remaining HSD is the last entry's balance.
     */
    @Transactional(readOnly = true)
    public PreviousEntryValuesDto getPreviousValues(Long rigId) {
        rigRepository.findByIdAndCompanyId(rigId, currentCompanyId())
                .orElseThrow(() -> new RuntimeException("Rig not found with id: " + rigId));
        Optional<DailyEntry> lastOpt = dailyEntryRepository.findTopByRigIdOrderByDateDesc(rigId);
        if (lastOpt.isEmpty()) {
            return PreviousEntryValuesDto.builder()
                    .previousHsd(0.0)
                    .previousUmMeter(0.0)
                    .previousObMeter(0.0)
                    .previousCoalMeter(0.0)
                    .previousUmHsd(0.0)
                    .machineMeters(List.of())
                    .build();
        }
        DailyEntry last = lastOpt.get();
        // previous_hsd = last daily entry's available_hsd (previous_hsd + new_hsd)
        double previousHsd = last.getAvailableHsd() != null
                ? last.getAvailableHsd()
                : (nullSafe(last.getPreviousHsd()) + nullSafe(last.getNewHsd()));
        double prevUm = 0, prevOb = 0, prevCoal = 0;
        if (last.getUmMeter() != null) {
            prevUm = last.getUmMeter();
            prevOb = nullSafe(last.getObMeter());
            prevCoal = nullSafe(last.getCoalMeter());
        } else {
            Optional<CumulativeReport> crOpt = cumulativeReportRepository.findByRigIdAndReportDate(rigId, last.getDate());
            if (crOpt.isPresent()) {
                CumulativeReport cr = crOpt.get();
                prevUm = nullSafe(cr.getUmMeter());
                prevOb = nullSafe(cr.getObMeter());
                prevCoal = nullSafe(cr.getCoalMeter());
            }
        }

        List<MachinePreviousMeterDto> machineMeters = new ArrayList<>();
        for (MachineMeterEntry mme : last.getMachineMeterEntries()) {
            Double current = mme.getCurrentMeter();
            machineMeters.add(MachinePreviousMeterDto.builder()
                    .machineId(mme.getMachine().getId())
                    .previousMeter(current != null ? current : 0.0)
                    .build());
        }

        double previousUmHsd = last.getUmHsd() != null ? last.getUmHsd() : 0.0;
        return PreviousEntryValuesDto.builder()
                .previousHsd(previousHsd)
                .previousUmMeter(prevUm)
                .previousObMeter(prevOb)
                .previousCoalMeter(prevCoal)
                .previousUmHsd(previousUmHsd)
                .machineMeters(machineMeters)
                .build();
    }

    private CumulativeReport computeCumulativeReport(DailyEntry entry) {
        Rig rig = entry.getRig();
        LocalDate reportDate = entry.getDate();

        double todayUmMeter = nullSafe(entry.getTodayUmMeter());
        double todayOb = nullSafe(entry.getTodayOb());
        double todayCoal = nullSafe(entry.getTodayCoal());
        double todayHsd = nullSafe(entry.getPreviousHsd()) + nullSafe(entry.getNewHsd());

        Optional<CumulativeReport> previousOpt = cumulativeReportRepository.findFirstByRigIdAndReportDateBeforeOrderByReportDateDesc(rig.getId(), reportDate);
        double prevUm = 0, prevOb = 0, prevCoal = 0, prevCumHsd = 0;
        if (previousOpt.isPresent()) {
            CumulativeReport prev = previousOpt.get();
            prevUm = nullSafe(prev.getUmMeter());
            prevOb = nullSafe(prev.getObMeter());
            prevCoal = nullSafe(prev.getCoalMeter());
            prevCumHsd = nullSafe(prev.getCumHsd());
        }

        return CumulativeReport.builder()
                .rig(rig)
                .reportDate(reportDate)
                .previousUmMeter(prevUm)
                .todayMeter(todayUmMeter)
                .umMeter(prevUm + todayUmMeter)
                .previousObMeter(prevOb)
                .todayOb(todayOb)
                .obMeter(prevOb + todayOb)
                .previousCoalMeter(prevCoal)
                .todayCoal(todayCoal)
                .coalMeter(prevCoal + todayCoal)
                .previousCumHsd(prevCumHsd)
                .todayHsd(todayHsd)
                .cumHsd(prevCumHsd + todayHsd)
                .build();
    }

    private static double nullSafe(Double v) {
        return v == null ? 0.0 : v;
    }

    private DailyEntry mapToEntity(DailyEntryRequestDto req, Rig rig) {
        return DailyEntry.builder()
                .date(req.getDate())
                .rig(rig)
                .totalHoles(req.getTotalHoles())
                .totalMeter(req.getTotalMeter())
                .previousHsd(req.getPreviousHsd())
                .newHsd(req.getNewHsd())
                .remainingHsd(req.getRemainingHsd())
                .todayUmMeter(req.getTodayUmMeter())
                .todayOb(req.getTodayOb())
                .todayCoal(req.getTodayCoal())
                .build();
    }

    @Transactional(readOnly = true)
    public DailyEntryResponseDto toResponseDto(DailyEntry entry) {
        DieselCalculation calc = entry.getDieselCalculation();
        Optional<CumulativeReport> reportOpt = cumulativeReportRepository.findByRigIdAndReportDate(entry.getRig().getId(), entry.getDate());

        List<MachineMeterEntryResponseDto> meterDtos = entry.getMachineMeterEntries().stream()
                .map(this::toMachineMeterEntryDto)
                .collect(Collectors.toList());

        return DailyEntryResponseDto.builder()
                .id(entry.getId())
                .date(entry.getDate())
                .rigId(entry.getRig().getId())
                .rigNumber(entry.getRig().getRigNumber())
                .totalHoles(entry.getTotalHoles())
                .totalMeter(entry.getTotalMeter())
                .previousHsd(entry.getPreviousHsd())
                .newHsd(entry.getNewHsd())
                .availableHsd(entry.getAvailableHsd())
                .todayOb(entry.getTodayOb())
                .todayCoal(entry.getTodayCoal())
                .previousUmMeter(entry.getPreviousUmMeter())
                .todayUmMeter(entry.getTodayUmMeter())
                .previousObMeter(entry.getPreviousObMeter())
                .previousCoalMeter(entry.getPreviousCoalMeter())
                .umMeter(entry.getUmMeter())
                .obMeter(entry.getObMeter())
                .coalMeter(entry.getCoalMeter())
                .consumedHsd(entry.getConsumedHsd())
                .remainingHsd(entry.getRemainingHsd())
                .umHsd(entry.getUmHsd())
                .dieselCalculation(calc != null ? toDieselCalcDto(calc) : null)
                .machineMeterEntries(meterDtos)
                .cumulativeReport(reportOpt.map(this::toCumulativeReportDto).orElse(null))
                .createdAt(entry.getCreatedAt())
                .build();
    }

    private MachineMeterEntryResponseDto toMachineMeterEntryDto(MachineMeterEntry mme) {
        return MachineMeterEntryResponseDto.builder()
                .id(mme.getId())
                .machineId(mme.getMachine().getId())
                .machineName(mme.getMachine().getMachineName())
                .previousMeter(mme.getPreviousMeter())
                .currentMeter(mme.getCurrentMeter())
                .runningHours(mme.getRunningHours())
                .dieselUsed(mme.getDieselUsed())
                .build();
    }

    private DieselCalculationDto toDieselCalcDto(DieselCalculation c) {
        return DieselCalculationDto.builder()
                .id(c.getId())
                .dailyEntryId(c.getDailyEntry().getId())
                .consumedHsd(c.getConsumedHsd())
                .balanceHsd(c.getBalanceHsd())
                .umHsd(c.getUmHsd())
                .build();
    }

    private CumulativeReportDto toCumulativeReportDto(CumulativeReport r) {
        return CumulativeReportDto.builder()
                .id(r.getId())
                .rigId(r.getRig().getId())
                .reportDate(r.getReportDate())
                .previousUmMeter(r.getPreviousUmMeter())
                .todayMeter(r.getTodayMeter())
                .umMeter(r.getUmMeter())
                .previousObMeter(r.getPreviousObMeter())
                .todayOb(r.getTodayOb())
                .obMeter(r.getObMeter())
                .previousCoalMeter(r.getPreviousCoalMeter())
                .todayCoal(r.getTodayCoal())
                .coalMeter(r.getCoalMeter())
                .previousCumHsd(r.getPreviousCumHsd())
                .todayHsd(r.getTodayHsd())
                .cumHsd(r.getCumHsd())
                .build();
    }
}
