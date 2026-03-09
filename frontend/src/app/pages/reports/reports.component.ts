import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReportService } from '../../services/report.service';
import { RigService } from '../../services/rig.service';
import { DailyReport, MonthlyReport, RigPerformanceReport } from '../../models/report.model';
import { Rig } from '../../models/rig.model';

type Tab = 'daily' | 'monthly' | 'rig';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reports.component.html',
  styleUrls: ['./reports.component.css'],
})
export class ReportsComponent implements OnInit {
  tab: Tab = 'daily';
  dailyDate: string;
  dailyReport: DailyReport | null = null;
  dailyLoading = false;
  monthYear = new Date().getFullYear();
  monthMonth = new Date().getMonth() + 1;
  monthlyReport: MonthlyReport | null = null;
  monthlyLoading = false;
  rigs: Rig[] = [];
  selectedRigId: number | null = null;
  rigReport: RigPerformanceReport | null = null;
  rigLoading = false;

  constructor(
    private reportService: ReportService,
    private rigService: RigService,
  ) {
    this.dailyDate = new Date().toISOString().slice(0, 10);
  }

  ngOnInit() {
    this.rigService.getAll().subscribe((list) => (this.rigs = list));
    this.loadDaily();
  }

  loadDaily() {
    this.dailyLoading = true;
    this.reportService.getDailyReport(this.dailyDate).subscribe({
      next: (r) => {
        this.dailyReport = r;
        this.dailyLoading = false;
      },
      error: () => {
        this.dailyLoading = false;
      },
    });
  }

  loadMonthly() {
    this.monthlyLoading = true;
    this.reportService.getMonthlyReport(this.monthYear, this.monthMonth).subscribe({
      next: (r) => {
        this.monthlyReport = r;
        this.monthlyLoading = false;
      },
      error: () => {
        this.monthlyLoading = false;
      },
    });
  }

  loadRigReport() {
    if (this.selectedRigId == null) {
      this.rigReport = null;
      return;
    }
    this.rigLoading = true;
    this.reportService.getRigReport(this.selectedRigId).subscribe({
      next: (r) => {
        this.rigReport = r;
        this.rigLoading = false;
      },
      error: () => {
        this.rigLoading = false;
      },
    });
  }

  setTab(t: Tab) {
    this.tab = t;
    if (t === 'monthly') this.loadMonthly();
  }
}
