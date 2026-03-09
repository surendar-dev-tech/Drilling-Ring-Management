import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RigService } from '../../services/rig.service';
import { Rig } from '../../models/rig.model';

@Component({
  selector: 'app-rig-management',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './rig-management.component.html',
  styleUrls: ['./rig-management.component.css'],
})
export class RigManagementComponent implements OnInit {
  form: FormGroup;
  rigs: Rig[] = [];
  loading = false;
  saving = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private rigService: RigService,
  ) {
    this.form = this.fb.group({
      rigNumber: ['', Validators.required],
      location: [''],
    });
  }

  ngOnInit() {
    this.load();
  }

  load() {
    this.loading = true;
    this.rigService.getAll().subscribe({
      next: (list) => {
        this.rigs = list;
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
    this.rigService.create(this.form.getRawValue()).subscribe({
      next: () => {
        this.form.reset();
        this.load();
        this.saving = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.error || 'Failed to add rig';
        this.saving = false;
      },
    });
  }
}
