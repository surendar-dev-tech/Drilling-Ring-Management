import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { MachineService } from '../../../services/machine.service';
import { RigService } from '../../../services/rig.service';
import { Machine } from '../../../models/machine.model';
import { Rig } from '../../../models/rig.model';

@Component({
  selector: 'app-machine-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './machine-form.component.html',
  styleUrls: ['./machine-form.component.css'],
})
export class MachineFormComponent implements OnInit {
  form: FormGroup;
  rigs: Rig[] = [];
  saving = false;
  errorMessage = '';
  editingId: number | null = null;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private route: ActivatedRoute,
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
    this.rigService.getAll().subscribe((list) => (this.rigs = list));
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.editingId = +id;
      this.machineService.getById(this.editingId).subscribe({
        next: (m) =>
          this.form.patchValue({
            machineName: m.machineName,
            rigId: m.rigId,
            rpm: m.rpm ?? null,
          }),
        error: () => (this.errorMessage = 'Failed to load machine'),
      });
    }
  }

  onSubmit() {
    if (this.form.invalid) return;
    this.errorMessage = '';
    this.saving = true;
    const raw = this.form.getRawValue();
    const payload = {
      machineName: raw.machineName,
      rigId: Number(raw.rigId),
      rpm: raw.rpm != null && raw.rpm !== '' ? Number(raw.rpm) : undefined,
    };
    const req = this.editingId
      ? this.machineService.update(this.editingId, payload)
      : this.machineService.create(payload);
    req.subscribe({
      next: () => this.router.navigate(['/machines']),
      error: (err) => {
        this.errorMessage = err?.error?.error || err?.error?.message || 'Failed to save machine';
        this.saving = false;
      },
    });
  }
}
