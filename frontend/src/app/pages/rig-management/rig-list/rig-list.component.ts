import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { RigService } from '../../../services/rig.service';
import { Rig } from '../../../models/rig.model';

@Component({
  selector: 'app-rig-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './rig-list.component.html',
  styleUrls: ['./rig-list.component.css'],
})
export class RigListComponent implements OnInit {
  rigs: Rig[] = [];
  loading = false;
  loadError: string | null = null;
  showDeleteConfirm = false;
  rigToDelete: Rig | null = null;

  constructor(private rigService: RigService) {}

  ngOnInit() {
    this.loadRigs();
  }

  loadRigs() {
    this.loading = true;
    this.loadError = null;
    this.rigService.getAll().subscribe({
      next: (list) => {
        this.rigs = list ?? [];
        this.loading = false;
      },
      error: (err) => {
        this.rigs = [];
        this.loadError = err?.error?.message || err?.message || 'Failed to load rigs.';
        this.loading = false;
      },
    });
  }

  confirmDelete(rig: Rig) {
    this.rigToDelete = rig;
    this.showDeleteConfirm = true;
  }

  cancelDelete() {
    this.showDeleteConfirm = false;
    this.rigToDelete = null;
  }

  deleteRig() {
    if (!this.rigToDelete) return;
    const id = this.rigToDelete.id;
    this.rigService.delete(id).subscribe({
      next: () => {
        this.loadRigs();
        this.cancelDelete();
      },
      error: () => this.cancelDelete(),
    });
  }
}
