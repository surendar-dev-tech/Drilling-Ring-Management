# Customer Daily Report vs Application – Analysis

## What the customer does manually (from handwritten reports)

| Step | Customer action | Example (from images) |
|------|-----------------|------------------------|
| 1 | Rig + Date | Rig 105, 03/4/20 or 04/01/25 |
| 2 | Per machine: Previous meter, Current meter | Hitachi 13729.1 → 13740.7; Doosan 5742.0 → 5749.1 |
| 3 | Running hours (current − previous) | Hitachi 11.6 h; Doosan 7.1 h |
| 4 | HSD stock | Previous HSD 697, New HSD 390 → **Total available 1087** |
| 5 | Daily totals | Total hole 159, Total meter 738 |
| 6 | Per-machine HSD | Hitachi: 11.6×**8** = 92.8; Doosan: 7.1×**40** = 284 |
| 7 | Consumed HSD | Sum of machine HSD (e.g. 376.8 or 298.4) |
| 8 | Remaining HSD | Total available − Consumed (or derived) |
| 9 | Cumulative | Cum meter (prev + today), OB, Coal, Cum HSD |

Key: each machine has a **consumption factor** (8 for Hitachi, 40 for Doosan) used as **running_hours × factor = diesel used**.

---

## What the application already has

| Area | Status |
|------|--------|
| Rig + Date, Total holes/meter, Previous/New HSD, Today OB/Coal | ✅ In Daily Entry |
| Dynamic machines per rig (Hitachi, Doosan, etc.) | ✅ FormArray from GET /api/machines/rig/{rigId} |
| Previous meter/HSD from last record | ✅ GET /api/daily-entry/previous/{rigId}, readonly fields |
| Running hours = current − previous | ✅ Backend in machine_meter_entries |
| diesel_used = running_hours × factor | ✅ Backend uses Machine.rpm |
| Consumed / Balance / UM HSD | ✅ DieselCalculation |
| Cumulative (um_meter, ob_meter, coal_meter, cum_hsd) | ✅ CumulativeReport |

---

## Gaps and next moves

1. **Machine consumption factor (RPM)**  
   Backend has `Machine.rpm`, but the **Machine Management** form does not expose it. Operators cannot set 8 or 40 per machine.  
   **Next move:** Add “HSD consumption factor (per hour)” to Add Machine form and to the machines table; ensure Angular Machine model and API include `rpm`.

2. **Result card wording and totals**  
   The handwritten report emphasizes “Total HSD available” and “Remaining HSD”. The app shows “Balance HSD” but not “Total available”.  
   **Next move:** On the Daily Entry result card, show **Total HSD available** (previous + new) and label **Remaining HSD** clearly; optionally show cumulative section (Cum meter, OB, Coal, Cum HSD) when available.

3. **Live Total HSD on the form**  
   On paper, operators see Previous HSD + New HSD = Total available before consumption.  
   **Next move:** On the Daily Entry form, show a read-only line “Total HSD available: …” computed from previousHsd + newHsd when both are filled.

These changes align the app with the customer’s manual process and complete the implementation for daily reporting.

---

## Implemented (next moves completed)

1. **Machine Management**
   - Added **HSD consumption factor (per hour)** field to Add Machine form (maps to `rpm`; e.g. 8 for Hitachi, 40 for Doosan).
   - Machines table now shows **HSD factor** column.
   - Angular `Machine` model and create payload include `rpm`.

2. **Daily Entry form**
   - **Total HSD available** is shown live when Previous HSD and/or New HSD are entered (previous + new).

3. **Daily Entry result card (after save)**
   - **Total HSD available** (previous + new) and **Remaining HSD** (balance) are shown with clear labels.
   - **Cumulative section** added: Cum meter, OB, Coal, Cum HSD from `cumulativeReport` when present.
