import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { RigService } from '../../../services/rig.service';
import { DailyEntryService } from '../../../services/daily-entry.service';
import { MachineService } from '../../../services/machine.service';
import { Rig } from '../../../models/rig.model';
import { Machine } from '../../../models/machine.model';
import { DailyEntryResponse } from '../../../models/daily-entry.model';

@Component({
  selector: 'app-daily-entry-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './daily-entry-form.component.html',
  styleUrls: ['./daily-entry-form.component.css'],
})
export class DailyEntryFormComponent implements OnInit {
  form: FormGroup;
  rigs: Rig[] = [];
  machines: Machine[] = [];
  saving = false;
  errorMessage = '';
  editingId: number | null = null;
  /** Previous day's um_hsd for UM HSD preview (from getPreviousValues or loaded entry). */
  previousUmHsd: number | null = null;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private route: ActivatedRoute,
    private rigService: RigService,
    private dailyEntryService: DailyEntryService,
    private machineService: MachineService,
  ) {
    const today = new Date().toISOString().slice(0, 10);
    this.form = this.fb.group({
      date: [today, Validators.required],
      rigId: [null as number | null, Validators.required],
      totalHoles: [null as number | null],
      totalMeter: [null as number | null],
      previousHsd: [null as number | null],
      newHsd: [null as number | null],
      remainingHsd: [null as number | null],
      previousUmMeter: [null as number | null],
      todayUmMeter: [null as number | null],
      previousObMeter: [null as number | null],
      todayOb: [null as number | null],
      previousCoalMeter: [null as number | null],
      todayCoal: [null as number | null],
      machineMeters: this.fb.array([]),
    });
  }

  get machineMetersArray(): FormArray {
    return this.form.get('machineMeters') as FormArray;
  }

  get availableHsdDisplay(): string {
    const prev = this.form?.get('previousHsd')?.value;
    const newH = this.form?.get('newHsd')?.value;
    if (prev == null && newH == null) return '';
    const sum = (Number(prev) || 0) + (Number(newH) || 0);
    return sum.toFixed(2);
  }

  /** Consumed HSD = sum over machines of (current_meter - previous_meter) × rpm. */
  get consumedHsdFromMeters(): number {
    let sum = 0;
    const arr = this.machineMetersArray;
    const machineList = this.machines;
    for (let i = 0; i < arr.length && i < machineList.length; i++) {
      const c = arr.at(i).value;
      const prev = Number(c?.previousMeter) || 0;
      const curr = Number(c?.currentMeter) || 0;
      const running = Math.max(0, curr - prev);
      const rpm = machineList[i]?.rpm ?? 0;
      sum += running * rpm;
    }
    return sum;
  }

  /** UM HSD = Remaining HSD - Consumed HSD (e.g. 553.00 - 376.80 = 176.20). Updates when Remaining HSD or machine meters change. */
  get umHsdDisplay(): string {
    const remaining = this.form?.get('remainingHsd')?.value;
    if (remaining == null || remaining === '') return '';
    const consumed = this.consumedHsdFromMeters;
    const um = Math.max(0, (Number(remaining) || 0) - consumed);
    return um.toFixed(2);
  }

  ngOnInit() {
    this.rigService.getAll().subscribe((list) => (this.rigs = list));
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.editingId = +id;
      this.dailyEntryService.getEntryById(this.editingId).subscribe({
        next: (full) => this.patchFormWithEntry(full),
        error: () => (this.errorMessage = 'Failed to load entry'),
      });
    } else {
      this.form.get('rigId')?.valueChanges.subscribe((rigId) => this.onRigChange(rigId));
    }
  }

  private patchFormWithEntry(full: DailyEntryResponse) {
    this.previousUmHsd = full.previousUmHsd ?? null;
    this.form.patchValue({
      date: full.date,
      rigId: full.rigId,
      totalHoles: full.totalHoles ?? null,
      totalMeter: full.totalMeter ?? null,
      previousHsd: full.previousHsd ?? null,
      newHsd: full.newHsd ?? null,
      remainingHsd: full.remainingHsd ?? null,
      previousUmMeter: full.previousUmMeter ?? null,
      todayUmMeter: full.todayUmMeter ?? null,
      previousObMeter: full.previousObMeter ?? null,
      todayOb: full.todayOb ?? null,
      previousCoalMeter: full.previousCoalMeter ?? null,
      todayCoal: full.todayCoal ?? null,
    });
    this.machineService.getByRigId(full.rigId).subscribe({
      next: (list) => {
        this.machines = list;
        this.buildMachineMetersForm(list);
        const meters = full.machineMeterEntries ?? [];
        const arr = this.machineMetersArray;
        meters.forEach((m) => {
          const idx = this.machines.findIndex((x) => x.id === m.machineId);
          if (idx >= 0 && idx < arr.length) {
            arr.at(idx).patchValue({
              previousMeter: m.previousMeter ?? null,
              currentMeter: m.currentMeter ?? null,
            });
          }
        });
      },
    });
    this.form.get('rigId')?.valueChanges.subscribe((rigId) => this.onRigChange(rigId));
  }

  onRigChange(rigId: number | string | null) {
    if (rigId == null || rigId === '') {
      this.machines = [];
      this.clearMachineMeters();
      this.previousUmHsd = null;
      this.form.patchValue({
        previousHsd: null,
        previousUmMeter: null,
        previousObMeter: null,
        previousCoalMeter: null,
      });
      return;
    }
    const id = Number(rigId);
    if (Number.isNaN(id)) return;

    this.machineService.getByRigId(id).subscribe({
      next: (list) => {
        this.machines = list;
        this.buildMachineMetersForm(list);
        if (!this.editingId) {
          this.dailyEntryService.getPreviousValues(id).subscribe({
            next: (prev) => {
              this.previousUmHsd = prev.previousUmHsd ?? null;
              this.form.patchValue({
                previousHsd: prev.previousHsd,
                previousUmMeter: prev.previousUmMeter,
                previousObMeter: prev.previousObMeter,
                previousCoalMeter: prev.previousCoalMeter,
              });
              const arr = this.machineMetersArray;
              prev.machineMeters.forEach((pm) => {
                const idx = this.machines.findIndex((m) => m.id === pm.machineId);
                if (idx >= 0 && idx < arr.length) {
                  arr.at(idx).patchValue({ previousMeter: pm.previousMeter });
                }
              });
            },
            error: () => {
              this.form.patchValue({
                previousHsd: 0,
                previousUmMeter: 0,
                previousObMeter: 0,
                previousCoalMeter: 0,
              });
              this.machineMetersArray.controls.forEach((c) => c.patchValue({ previousMeter: 0 }));
            },
          });
        }
      },
      error: () => {
        this.machines = [];
        this.clearMachineMeters();
      },
    });
  }

  private buildMachineMetersForm(machineList: Machine[]) {
    this.clearMachineMeters();
    machineList.forEach((m) => {
      this.machineMetersArray.push(
        this.fb.group({
          machineId: [m.id],
          previousMeter: [null as number | null],
          currentMeter: [null as number | null],
        })
      );
    });
  }

  private clearMachineMeters() {
    while (this.machineMetersArray.length) {
      this.machineMetersArray.removeAt(0);
    }
  }

  onSubmit() {
    if (this.form.invalid) return;
    this.errorMessage = '';
    this.saving = true;
    const raw = this.form.getRawValue();
    const machineMeters = this.machineMetersArray.controls.map((c) => {
      const v = c.value;
      return {
        machineId: v.machineId,
        previousMeter: v.previousMeter ?? undefined,
        currentMeter: v.currentMeter ?? undefined,
      };
    });
    const payload = {
      date: raw.date,
      rigId: Number(raw.rigId),
      totalHoles: raw.totalHoles ?? undefined,
      totalMeter: raw.totalMeter ?? undefined,
      previousHsd: raw.previousHsd ?? undefined,
      newHsd: raw.newHsd ?? undefined,
      remainingHsd: raw.remainingHsd ?? undefined,
      todayUmMeter: raw.todayUmMeter ?? undefined,
      todayOb: raw.todayOb ?? undefined,
      todayCoal: raw.todayCoal ?? undefined,
      machineMeters,
    };

    const req = this.editingId
      ? this.dailyEntryService.updateEntry(this.editingId, payload)
      : this.dailyEntryService.createEntry(payload);

    req.subscribe({
      next: () => this.router.navigate(['/daily-entry']),
      error: (err) => {
        this.errorMessage = err?.error?.error || err?.error?.message || 'Failed to save entry';
        this.saving = false;
      },
    });
  }
}
