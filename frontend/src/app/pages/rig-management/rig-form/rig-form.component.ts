import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { RigService } from '../../../services/rig.service';

@Component({
  selector: 'app-rig-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './rig-form.component.html',
  styleUrls: ['./rig-form.component.css'],
})
export class RigFormComponent implements OnInit {
  form: FormGroup;
  saving = false;
  errorMessage = '';
  editingId: number | null = null;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private route: ActivatedRoute,
    private rigService: RigService,
  ) {
    this.form = this.fb.group({
      rigNumber: ['', Validators.required],
      location: [''],
    });
  }

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.editingId = +id;
      this.rigService.getById(this.editingId).subscribe({
        next: (r) => this.form.patchValue({ rigNumber: r.rigNumber, location: r.location ?? '' }),
        error: () => (this.errorMessage = 'Failed to load rig'),
      });
    }
  }

  onSubmit() {
    if (this.form.invalid) return;
    this.errorMessage = '';
    this.saving = true;
    const raw = this.form.getRawValue();
    const req = this.editingId
      ? this.rigService.update(this.editingId, { rigNumber: raw.rigNumber, location: raw.location })
      : this.rigService.create({ rigNumber: raw.rigNumber, location: raw.location });
    req.subscribe({
      next: () => this.router.navigate(['/rigs']),
      error: (err) => {
        this.errorMessage = err?.error?.error || err?.error?.message || 'Failed to save rig';
        this.saving = false;
      },
    });
  }
}
