import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { DailyReport, DashboardChart, MonthlyReport, RigPerformanceReport } from '../models/report.model';

@Injectable({ providedIn: 'root' })
export class ReportService {
  constructor(private api: ApiService) {}

  getDailyReport(date: string): Observable<DailyReport> {
    return this.api.get<DailyReport>('/reports/daily', { date });
  }

  getMonthlyReport(year: number, month: number): Observable<MonthlyReport> {
    return this.api.get<MonthlyReport>('/reports/monthly', { year, month });
  }

  getRigReport(rigId: number, limit = 30): Observable<RigPerformanceReport> {
    return this.api.get<RigPerformanceReport>(`/reports/rig/${rigId}`, { limit });
  }

  getDashboardChart(days = 7): Observable<DashboardChart> {
    return this.api.get<DashboardChart>('/reports/dashboard-chart', { days });
  }
}
