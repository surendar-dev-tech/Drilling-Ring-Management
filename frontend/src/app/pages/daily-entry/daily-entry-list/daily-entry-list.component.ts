import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { DailyEntryService } from '../../../services/daily-entry.service';
import { DailyEntryResponse } from '../../../models/daily-entry.model';

@Component({
  selector: 'app-daily-entry-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './daily-entry-list.component.html',
  styleUrls: ['./daily-entry-list.component.css'],
})
export class DailyEntryListComponent implements OnInit {
  entries: DailyEntryResponse[] = [];
  loading = false;
  loadError: string | null = null;
  showDeleteConfirm = false;
  entryToDelete: DailyEntryResponse | null = null;

  constructor(
    private dailyEntryService: DailyEntryService,
  ) {}

  ngOnInit() {
    this.loadEntries();
  }

  loadEntries() {
    this.loading = true;
    this.loadError = null;
    this.dailyEntryService.getEntries().subscribe({
      next: (list) => {
        this.entries = list ?? [];
        this.loading = false;
      },
      error: (err) => {
        this.entries = [];
        this.loadError = err?.error?.message || err?.message || 'Failed to load entries. Check that the backend is running (e.g. port 8080).';
        this.loading = false;
      },
    });
  }

  confirmDelete(entry: DailyEntryResponse) {
    this.entryToDelete = entry;
    this.showDeleteConfirm = true;
  }

  cancelDelete() {
    this.showDeleteConfirm = false;
    this.entryToDelete = null;
  }

  deleteEntry() {
    if (!this.entryToDelete) return;
    const id = this.entryToDelete.id;
    this.dailyEntryService.deleteEntry(id).subscribe({
      next: () => {
        this.loadEntries();
        this.cancelDelete();
      },
      error: () => this.cancelDelete(),
    });
  }
}
