import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MachineService } from '../../../services/machine.service';
import { Machine } from '../../../models/machine.model';

@Component({
  selector: 'app-machine-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './machine-list.component.html',
  styleUrls: ['./machine-list.component.css'],
})
export class MachineListComponent implements OnInit {
  machines: Machine[] = [];
  loading = false;
  loadError: string | null = null;
  showDeleteConfirm = false;
  machineToDelete: Machine | null = null;

  constructor(private machineService: MachineService) {}

  ngOnInit() {
    this.loadMachines();
  }

  loadMachines() {
    this.loading = true;
    this.loadError = null;
    this.machineService.getAll().subscribe({
      next: (list) => {
        this.machines = list ?? [];
        this.loading = false;
      },
      error: (err) => {
        this.machines = [];
        this.loadError = err?.error?.message || err?.message || 'Failed to load machines.';
        this.loading = false;
      },
    });
  }

  confirmDelete(machine: Machine) {
    this.machineToDelete = machine;
    this.showDeleteConfirm = true;
  }

  cancelDelete() {
    this.showDeleteConfirm = false;
    this.machineToDelete = null;
  }

  deleteMachine() {
    if (!this.machineToDelete) return;
    const id = this.machineToDelete.id;
    this.machineService.delete(id).subscribe({
      next: () => {
        this.loadMachines();
        this.cancelDelete();
      },
      error: () => this.cancelDelete(),
    });
  }
}
