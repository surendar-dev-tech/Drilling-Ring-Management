import { DieselCalculation } from './diesel-calculation.model';
import { CumulativeReport } from './cumulative-report.model';

export interface MachinePreviousMeter {
  machineId: number;
  previousMeter: number;
}

export interface PreviousEntryValues {
  previousHsd: number;
  previousUmMeter: number;
  previousObMeter: number;
  previousCoalMeter: number;
  /** Previous day's um_hsd for formula um_hsd = previous_um_hsd + remaining_hsd */
  previousUmHsd?: number;
  machineMeters: MachinePreviousMeter[];
}

export interface MachineMeterRequest {
  machineId: number;
  previousMeter?: number;
  currentMeter?: number;
}

export interface MachineMeterEntryResponse {
  id: number;
  machineId: number;
  machineName: string;
  previousMeter?: number;
  currentMeter?: number;
  runningHours?: number;
  dieselUsed?: number;
}

export interface DailyEntryRequest {
  date: string;
  rigId: number;
  totalHoles?: number;
  totalMeter?: number;
  previousHsd?: number;
  newHsd?: number;
  /** User-entered remaining HSD (e.g. from notebook). */
  remainingHsd?: number;
  todayUmMeter?: number;
  todayOb?: number;
  todayCoal?: number;
  machineMeters?: MachineMeterRequest[];
}

export interface DailyEntryResponse {
  id: number;
  date: string;
  rigId: number;
  rigNumber: string;
  totalHoles?: number;
  totalMeter?: number;
  previousHsd?: number;
  newHsd?: number;
  availableHsd?: number;
  todayUmMeter?: number;
  todayOb?: number;
  todayCoal?: number;
  previousUmMeter?: number;
  previousObMeter?: number;
  previousCoalMeter?: number;
  umMeter?: number;
  obMeter?: number;
  coalMeter?: number;
  consumedHsd?: number;
  remainingHsd?: number;
  /** UM HSD = previous_um_hsd + remaining_hsd (cumulative) */
  umHsd?: number;
  /** Previous day's um_hsd; used on edit form for UM HSD preview */
  previousUmHsd?: number;
  dieselCalculation?: DieselCalculation;
  machineMeterEntries?: MachineMeterEntryResponse[];
  cumulativeReport?: CumulativeReport;
  createdAt: string;
}
