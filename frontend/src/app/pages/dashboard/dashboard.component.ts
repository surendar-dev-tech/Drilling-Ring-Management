import { Component, OnInit, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReportService } from '../../services/report.service';
import { DashboardSummary, DashboardChart } from '../../models/report.model';
import { Chart } from 'chart.js/auto';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css'],
})
export class DashboardComponent implements OnInit, AfterViewInit, OnDestroy {
  @ViewChild('chartProduction') chartProductionRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('chartDiesel') chartDieselRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('chartRig') chartRigRef!: ElementRef<HTMLCanvasElement>;

  selectedDate: string;
  summary: DashboardSummary | null = null;
  entries: Array<{ id: number; rigNumber: string; totalMeter?: number; totalHoles?: number; dieselCalculation?: { consumedHsd?: number; balanceHsd?: number } }> = [];
  loading = false;
  chartData: DashboardChart | null = null;
  charts: Chart[] = [];

  constructor(private reportService: ReportService) {
    this.selectedDate = new Date().toISOString().slice(0, 10);
  }

  ngOnInit() {
    this.load();
    this.loadChartData();
  }

  ngAfterViewInit() {
    // Charts are drawn after chartData is loaded in loadChartData
  }

  onDateChange(event: Event) {
    const input = event.target as HTMLInputElement;
    this.selectedDate = input.value;
    this.load();
  }

  load() {
    this.loading = true;
    this.reportService.getDailyReport(this.selectedDate).subscribe({
      next: (report) => {
        this.summary = report.summary;
        this.entries = report.entries;
        this.loading = false;
      },
      error: () => {
        this.summary = null;
        this.entries = [];
        this.loading = false;
      },
    });
  }

  loadChartData() {
    this.reportService.getDashboardChart(7).subscribe({
      next: (data) => {
        this.chartData = data;
        setTimeout(() => this.drawCharts(), 100);
      },
      error: () => (this.chartData = null),
    });
  }

  private drawCharts() {
    this.destroyCharts();
    if (!this.chartData) return;

    const daily = this.chartData.dailyProduction || [];
    const rigs = this.chartData.rigPerformance || [];
    const labels = daily.map((d) => d.date.slice(0, 10));
    const meterData = daily.map((d) => d.totalMeter);
    const dieselData = daily.map((d) => d.dieselConsumed);
    const rigLabels = rigs.map((r) => r.rigNumber);
    const rigMeterData = rigs.map((r) => r.totalMeter);

    if (this.chartProductionRef?.nativeElement) {
      const ch = new Chart(this.chartProductionRef.nativeElement, {
        type: 'bar',
        data: {
          labels,
          datasets: [{ label: 'Total Meter', data: meterData, backgroundColor: 'rgba(56, 189, 248, 0.7)' }],
        },
        options: { responsive: true, maintainAspectRatio: false, plugins: { title: { display: true, text: 'Daily Production (Meter)' } } },
      });
      this.charts.push(ch);
    }
    if (this.chartDieselRef?.nativeElement) {
      const ch = new Chart(this.chartDieselRef.nativeElement, {
        type: 'line',
        data: {
          labels,
          datasets: [{ label: 'Diesel Consumed', data: dieselData, borderColor: '#38bdf8', fill: true, tension: 0.3 }],
        },
        options: { responsive: true, maintainAspectRatio: false, plugins: { title: { display: true, text: 'Diesel Consumption' } } },
      });
      this.charts.push(ch);
    }
    if (this.chartRigRef?.nativeElement) {
      const ch = new Chart(this.chartRigRef.nativeElement, {
        type: 'bar',
        data: {
          labels: rigLabels,
          datasets: [{ label: 'Total Meter', data: rigMeterData, backgroundColor: 'rgba(34, 197, 94, 0.7)' }],
        },
        options: { responsive: true, maintainAspectRatio: false, plugins: { title: { display: true, text: 'Rig Performance' } } },
      });
      this.charts.push(ch);
    }
  }

  private destroyCharts() {
    this.charts.forEach((c) => c.destroy());
    this.charts = [];
  }

  ngOnDestroy() {
    this.destroyCharts();
  }
}
