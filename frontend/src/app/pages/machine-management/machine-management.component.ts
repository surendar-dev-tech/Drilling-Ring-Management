import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MachineService } from '../../services/machine.service';
import { RigService } from '../../services/rig.service';
import { Machine } from '../../models/machine.model';
import { Rig } from '../../models/rig.model';

@Component({
  selector: 'app-machine-management',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './machine-management.component.html',
  styleUrls: ['./machine-management.component.css'],
})
export class MachineManagementComponent implements OnInit {
  form: FormGroup;
  machines: Machine[] = [];
  rigs: Rig[] = [];
  loading = false;
  saving = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private machineService: MachineService,
    private rigService: RigService,
  ) {
    this.form = this.fb.group({
      machineName: ['', Validators.required],
      rigId: [null as number | null, Validators.required],
      rpm: [null as number | null],
    });
  }

  ngOnInit() {
    this.load();
    this.rigService.getAll().subscribe((list) => (this.rigs = list));
  }

  load() {
    this.loading = true;
    this.machineService.getAll().subscribe({
      next: (list) => {
        this.machines = list;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      },
    });
  }

  onSubmit() {
    if (this.form.invalid) return;
    this.errorMessage = '';
    this.saving = true;
    const raw = this.form.getRawValue();
    this.machineService.create({
        machineName: raw.machineName,
        rigId: Number(raw.rigId),
        rpm: raw.rpm != null && raw.rpm !== '' ? Number(raw.rpm) : undefined,
      }).subscribe({
      next: () => {
        this.form.reset();
        this.load();
        this.saving = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.error || 'Failed to add machine';
        this.saving = false;
      },
    });
  }
}
