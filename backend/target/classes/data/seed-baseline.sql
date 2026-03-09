-- =============================================================================
-- Baseline seed data for Drilling Rig System (Rig ID = 1)
-- Opening balance before the first daily entry.
--
-- Run once (e.g. after schema is created). Safe to re-run; skips existing rows.
--
-- From project root:
--   mysql -u root -p drilling_rig_db < backend/src/main/resources/data/seed-baseline.sql
-- Or from backend folder:
--   mysql -u root -p drilling_rig_db < src/main/resources/data/seed-baseline.sql
-- =============================================================================

-- 1. Rig (ensure rig id=1 exists)
INSERT IGNORE INTO rigs (id, rig_number, location, created_at)
VALUES (1, 'RIG-01', 'Site 1', CURRENT_TIMESTAMP);

-- 2. Machines for rig_id = 1 (Hitachi, Doosan) – skip if already present
INSERT INTO machines (machine_name, rig_id, rpm, created_at)
SELECT 'Hitachi', 1, 8, CURRENT_TIMESTAMP
FROM (SELECT 1) _one
WHERE NOT EXISTS (SELECT 1 FROM machines WHERE rig_id = 1 AND machine_name = 'Hitachi');

INSERT INTO machines (machine_name, rig_id, rpm, created_at)
SELECT 'Doosan', 1, 40, CURRENT_TIMESTAMP
FROM (SELECT 1) _one
WHERE NOT EXISTS (SELECT 1 FROM machines WHERE rig_id = 1 AND machine_name = 'Doosan');

-- 3. Baseline daily entry (opening balance; one row per rig for baseline date)
--    Use a fixed baseline date so the first real daily entry loads this as "previous"
SET @baseline_date = '2025-01-01';

INSERT INTO daily_entries (
    date, rig_id,
    total_holes, total_meter,
    previous_hsd, new_hsd,
    today_ob, today_coal,
    previous_um_meter, previous_ob_meter, previous_coal_meter,
    um_meter, ob_meter, coal_meter,
    consumed_hsd, remaining_hsd, um_hsd,
    created_at
)
SELECT @baseline_date, 1,
       0, 0,
       697, 0,
       0, 0,
       0, 0, 0,
       1625, 1625, 0,
       0, 697, 206,
       CURRENT_TIMESTAMP
FROM (SELECT 1) _one
WHERE NOT EXISTS (SELECT 1 FROM daily_entries WHERE rig_id = 1 AND date = @baseline_date);

SET @daily_entry_id = (SELECT id FROM daily_entries WHERE rig_id = 1 AND date = @baseline_date LIMIT 1);

-- 4. Diesel calculation for baseline entry (balance = opening HSD)
INSERT INTO diesel_calculations (daily_entry_id, consumed_hsd, balance_hsd, um_hsd)
SELECT @daily_entry_id, 0, 697, 206
FROM (SELECT 1) _one
WHERE @daily_entry_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM diesel_calculations WHERE daily_entry_id = @daily_entry_id);

-- 5. Machine meter entries (opening meter = previous = current; no running, no diesel)
--    Hitachi: previous_meter = current_meter = 13729.1
--    Doosan:  previous_meter = current_meter = 5742.0
SET @hitachi_id = (SELECT id FROM machines WHERE rig_id = 1 AND machine_name = 'Hitachi' LIMIT 1);
SET @doosan_id  = (SELECT id FROM machines WHERE rig_id = 1 AND machine_name = 'Doosan'  LIMIT 1);

INSERT INTO machine_meter_entries (daily_entry_id, machine_id, previous_meter, current_meter, running_hours, diesel_used)
SELECT @daily_entry_id, @hitachi_id, 13729.1, 13729.1, 0, 0
FROM (SELECT 1) _one
WHERE @daily_entry_id IS NOT NULL AND @hitachi_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM machine_meter_entries
    WHERE daily_entry_id = @daily_entry_id AND machine_id = @hitachi_id
  );

INSERT INTO machine_meter_entries (daily_entry_id, machine_id, previous_meter, current_meter, running_hours, diesel_used)
SELECT @daily_entry_id, @doosan_id, 5742.0, 5742.0, 0, 0
FROM (SELECT 1) _one
WHERE @daily_entry_id IS NOT NULL AND @doosan_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM machine_meter_entries
    WHERE daily_entry_id = @daily_entry_id AND machine_id = @doosan_id
  );

-- 6. Cumulative report snapshot for baseline date (optional, for reporting consistency)
INSERT INTO cumulative_reports (
    rig_id, report_date,
    previous_um_meter, today_meter, um_meter,
    previous_ob_meter, today_ob, ob_meter,
    previous_coal_meter, today_coal, coal_meter,
    previous_cum_hsd, today_hsd, cum_hsd
)
SELECT 1, @baseline_date,
       0, 0, 1625,
       0, 0, 1625,
       0, 0, 0,
       0, 697, 206
FROM (SELECT 1) _one
WHERE NOT EXISTS (SELECT 1 FROM cumulative_reports WHERE rig_id = 1 AND report_date = @baseline_date);

-- =============================================================================
-- Summary of baseline values (for reference):
--   Rig ID = 1
--   Hitachi: previous_meter = current_meter = 13729.1  (multiplier 8)
--   Doosan:  previous_meter = current_meter = 5742.0   (multiplier 40)
--   previous_hsd (opening balance) = 697
--   previous_um_meter = 1625, previous_ob_meter = 1625
--   cum_hsd = 206.000
-- The first real daily entry will load these as "previous" values.
-- =============================================================================
