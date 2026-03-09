import { DailyEntryResponse } from './daily-entry.model';
import { Rig } from './rig.model';

export interface DashboardSummary {
  totalMeterToday: number;
  totalDieselConsumed: number;
  totalHolesDrilled: number;
  remainingDiesel: number;
}

export interface DailyReport {
  date: string;
  entries: DailyEntryResponse[];
  summary: DashboardSummary;
}

export interface MonthlyReport {
  month: { year: number; month: number };
  entries: DailyEntryResponse[];
  totalMeters: number;
  totalDieselConsumed: number;
  totalHoles: number;
}

export interface RigPerformanceReport {
  rig: Rig;
  recentEntries: DailyEntryResponse[];
  summary: DashboardSummary;
}

export interface DashboardChartDay {
  date: string;
  totalMeter: number;
  dieselConsumed: number;
}

export interface DashboardChartRig {
  rigNumber: string;
  totalMeter: number;
  dieselConsumed: number;
}

export interface DashboardChart {
  dailyProduction: DashboardChartDay[];
  rigPerformance: DashboardChartRig[];
}
