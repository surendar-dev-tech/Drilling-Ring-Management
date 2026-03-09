package com.drilling.controller;

import com.drilling.dto.DailyEntryRequestDto;
import com.drilling.dto.DailyEntryResponseDto;
import com.drilling.dto.PreviousEntryValuesDto;
import com.drilling.service.DailyEntryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("daily-entry")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class DailyEntryController {

    private final DailyEntryService dailyEntryService;

    /**
     * Create a daily entry. The service uses {@link com.drilling.service.DailyEntryCalculationService}
     * to compute and persist: running_hours, diesel_used (per machine), consumed_hsd, remaining_hsd,
     * um_meter, ob_meter, coal_meter, um_hsd. Response includes all calculated values.
     *
     * Example: POST /api/daily-entry with body { date, rigId, totalHoles, totalMeter, previousHsd, newHsd,
     * todayOb, todayCoal, machineMeters: [{ machineId, previousMeter, currentMeter }] }
     */
    @PostMapping
    public ResponseEntity<DailyEntryResponseDto> create(@Valid @RequestBody DailyEntryRequestDto request) {
        DailyEntryResponseDto created = dailyEntryService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<DailyEntryResponseDto>> getEntries(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date != null) {
            return ResponseEntity.ok(dailyEntryService.getDailyEntries(date));
        }
        return ResponseEntity.ok(dailyEntryService.getEntries());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DailyEntryResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(dailyEntryService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DailyEntryResponseDto> update(@PathVariable Long id, @Valid @RequestBody DailyEntryRequestDto request) {
        return ResponseEntity.ok(dailyEntryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dailyEntryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/previous/{rigId}")
    public ResponseEntity<PreviousEntryValuesDto> getPreviousValues(@PathVariable Long rigId) {
        return ResponseEntity.ok(dailyEntryService.getPreviousValues(rigId));
    }
}
