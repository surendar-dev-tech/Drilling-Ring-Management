import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DailyEntryService } from '../../../services/daily-entry.service';
import { DailyEntryResponse } from '../../../models/daily-entry.model';

@Component({
  selector: 'app-daily-entry-view',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './daily-entry-view.component.html',
  styleUrls: ['./daily-entry-view.component.css'],
})
export class DailyEntryViewComponent implements OnInit {
  entry: DailyEntryResponse | null = null;
  loading = true;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private dailyEntryService: DailyEntryService,
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.loading = false;
      return;
    }
    this.dailyEntryService.getEntryById(+id).subscribe({
      next: (e) => {
        this.entry = e;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Entry not found';
        this.loading = false;
      },
    });
  }

  formatNum(value: number | undefined | null): string {
    if (value == null) return '—';
    return value.toFixed(2);
  }
}
