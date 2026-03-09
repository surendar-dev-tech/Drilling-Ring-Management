package com.drilling.service;

import com.drilling.entity.DailyEntry;
import com.drilling.entity.Machine;
import com.drilling.entity.MachineMeterEntry;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Implements the exact production and diesel calculations used in the client's manual notebook.
 * All calculations use BigDecimal for precision and follow the documented business rules.
 */
@Service
public class DailyEntryCalculationService {

    /** Scale for meter and HSD values (e.g. 92.8, 376.8). */
    private static final int CALCULATION_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * Calculates all derived fields for a daily entry and its machine meter entries.
     * Populates: running_hours, diesel_used on each MachineMeterEntry;
     * consumed_hsd, remaining_hsd, um_meter, ob_meter, coal_meter, um_hsd on DailyEntry.
     *
     * @param entry the daily entry with machineMeterEntries loaded (each machine must be loaded for multiplier)
     * @param previousUmHsd previous day's um_hsd (production HSD); use BigDecimal.ZERO if no previous entry
     */
    public void calculateDailyEntry(DailyEntry entry, BigDecimal previousUmHsd) {
        List<MachineMeterEntry> meterEntries = entry.getMachineMeterEntries();
        if (meterEntries == null) {
            return;
        }

        // 1 & 2: Running hours = current_meter - previous_meter; diesel_used = running_hours × multiplier
        for (MachineMeterEntry mme : meterEntries) {
            BigDecimal runningHours = calculateRunningHours(mme.getPreviousMeter(), mme.getCurrentMeter());
            mme.setRunningHours(runningHours.doubleValue());

            Machine machine = mme.getMachine();
            BigDecimal multiplier = machine != null && machine.getRpm() != null
                    ? BigDecimal.valueOf(machine.getRpm())
                    : BigDecimal.ZERO;
            BigDecimal dieselUsed = calculateDieselUsed(runningHours, multiplier);
            mme.setDieselUsed(dieselUsed.doubleValue());
        }

        // 3: Total consumed HSD = sum(diesel_used of all machines)
        BigDecimal consumedHsd = calculateConsumedHsd(meterEntries);
        entry.setConsumedHsd(consumedHsd.doubleValue());

        // 4: available_hsd = previous_hsd + new_hsd
        BigDecimal availableHsd = calculateAvailableHsd(entry.getPreviousHsd(), entry.getNewHsd());
        entry.setAvailableHsd(availableHsd.doubleValue());

        // 5: remaining_hsd = user-entered (from request); if not provided, use available - consumed
        BigDecimal remainingHsd = entry.getRemainingHsd() != null
                ? BigDecimal.valueOf(entry.getRemainingHsd())
                : calculateRemainingHsd(availableHsd, consumedHsd);
        if (entry.getRemainingHsd() == null) {
            entry.setRemainingHsd(remainingHsd.doubleValue());
        }
        remainingHsd = remainingHsd.max(BigDecimal.ZERO);

        // 6: UM meter = previous_um_meter + today_um_meter
        BigDecimal umMeter = calculateUmMeter(entry.getPreviousUmMeter(), entry.getTodayUmMeter());
        entry.setUmMeter(umMeter.doubleValue());

        // 7: OB meter = previous_ob_meter + today_ob
        BigDecimal obMeter = calculateObMeter(entry.getPreviousObMeter(), entry.getTodayOb());
        entry.setObMeter(obMeter.doubleValue());

        // 8: Coal meter = previous_coal_meter + today_coal
        BigDecimal coalMeter = calculateCoalMeter(entry.getPreviousCoalMeter(), entry.getTodayCoal());
        entry.setCoalMeter(coalMeter.doubleValue());

        // 9: UM HSD = remaining_hsd - consumed_hsd (e.g. 553.00 - 376.80 = 176.20)
        BigDecimal umHsd = calculateUmHsd(remainingHsd, consumedHsd);
        entry.setUmHsd(umHsd.doubleValue());
    }

    /**
     * 1. Machine running hours = current_meter − previous_meter (never negative).
     * Example: 13740.7 − 13729.1 = 11.6
     * If previous_meter is null, returns ZERO to avoid incorrectly using current_meter as running hours.
     */
    public BigDecimal calculateRunningHours(Double previousMeter, Double currentMeter) {
        if (previousMeter == null && currentMeter == null) {
            return BigDecimal.ZERO;
        }
        if (previousMeter == null) {
            return BigDecimal.ZERO.setScale(CALCULATION_SCALE, ROUNDING_MODE);
        }
        BigDecimal prev = BigDecimal.valueOf(previousMeter);
        BigDecimal curr = toBigDecimal(currentMeter);
        BigDecimal running = curr.subtract(prev).setScale(CALCULATION_SCALE, ROUNDING_MODE);
        return running.max(BigDecimal.ZERO);
    }

    /**
     * 2. Machine diesel usage = running_hours × machine_multiplier (>= 0)
     * Example: Hitachi 11.6 × 8 = 92.8; Doosan 7.1 × 40 = 284
     */
    public BigDecimal calculateDieselUsed(BigDecimal runningHours, BigDecimal machineMultiplier) {
        BigDecimal diesel = runningHours.multiply(machineMultiplier).setScale(CALCULATION_SCALE, ROUNDING_MODE);
        return diesel.max(BigDecimal.ZERO);
    }

    /**
     * 3. Total diesel consumed = sum(diesel_used of all machines)
     * Example: 92.8 + 284 = 376.8
     */
    public BigDecimal calculateConsumedHsd(List<MachineMeterEntry> meterEntries) {
        BigDecimal sum = BigDecimal.ZERO;
        for (MachineMeterEntry mme : meterEntries) {
            sum = sum.add(toBigDecimal(mme.getDieselUsed()));
        }
        return sum.setScale(CALCULATION_SCALE, ROUNDING_MODE);
    }

    /**
     * 4. Available HSD = previous_hsd + new_hsd
     * Example: 697 + 390 = 1087
     */
    public BigDecimal calculateAvailableHsd(Double previousHsd, Double newHsd) {
        return toBigDecimal(previousHsd).add(toBigDecimal(newHsd)).setScale(CALCULATION_SCALE, ROUNDING_MODE);
    }

    /**
     * 5. Remaining HSD = available_hsd − consumed_hsd, never negative.
     * Example: 1087 − 376.8 = 710.2
     */
    public BigDecimal calculateRemainingHsd(BigDecimal availableHsd, BigDecimal consumedHsd) {
        BigDecimal remaining = availableHsd.subtract(consumedHsd).setScale(CALCULATION_SCALE, ROUNDING_MODE);
        return remaining.max(BigDecimal.ZERO);
    }

    /**
     * 6. UM meter = previous_um_meter + today_um_meter
     * Example: 1625 + 738 = 2363
     */
    public BigDecimal calculateUmMeter(Double previousUmMeter, Double todayUmMeter) {
        return toBigDecimal(previousUmMeter).add(toBigDecimal(todayUmMeter)).setScale(CALCULATION_SCALE, ROUNDING_MODE);
    }

    /**
     * 7. OB meter = previous_ob_meter + today_ob
     * Example: 2504 + 438 = 2942
     */
    public BigDecimal calculateObMeter(Double previousObMeter, Double todayOb) {
        return toBigDecimal(previousObMeter).add(toBigDecimal(todayOb)).setScale(CALCULATION_SCALE, ROUNDING_MODE);
    }

    /**
     * 8. Coal meter = previous_coal_meter + today_coal
     * Example: 257 + 281 = 538
     */
    public BigDecimal calculateCoalMeter(Double previousCoalMeter, Double todayCoal) {
        return toBigDecimal(previousCoalMeter).add(toBigDecimal(todayCoal)).setScale(CALCULATION_SCALE, ROUNDING_MODE);
    }

    /**
     * 9. UM HSD = remaining_hsd − consumed_hsd
     * Example: 553.00 − 376.80 = 176.20
     */
    public BigDecimal calculateUmHsd(BigDecimal remainingHsd, BigDecimal consumedHsd) {
        BigDecimal um = remainingHsd.subtract(consumedHsd).setScale(CALCULATION_SCALE, ROUNDING_MODE);
        return um.max(BigDecimal.ZERO);
    }

    private static BigDecimal toBigDecimal(Double value) {
        return value == null ? BigDecimal.ZERO : BigDecimal.valueOf(value);
    }
}
