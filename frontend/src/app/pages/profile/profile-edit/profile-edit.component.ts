import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../../../services/api.service';
import { CompanyProfile } from '../../../models/auth.model';

@Component({
  selector: 'app-profile-edit',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './profile-edit.component.html',
  styleUrls: ['./profile-edit.component.css'],
})
export class ProfileEditComponent implements OnInit {
  form: FormGroup;
  loading = true;
  saving = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private api: ApiService,
  ) {
    this.form = this.fb.group({
      companyName: ['', Validators.required],
      email: [{ value: '', disabled: true }],
      mobileNumber: [''],
      address: [''],
      gstNumber: [''],
      contactPerson: [''],
    });
  }

  ngOnInit() {
    this.api.get<CompanyProfile>('/company/profile').subscribe({
      next: (p) => {
        this.form.patchValue({
          companyName: p.companyName,
          email: p.email,
          mobileNumber: p.mobileNumber ?? '',
          address: p.address ?? '',
          gstNumber: p.gstNumber ?? '',
          contactPerson: p.contactPerson ?? '',
        });
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Failed to load profile';
        this.loading = false;
      },
    });
  }

  onSubmit() {
    if (this.form.invalid) return;
    this.errorMessage = '';
    this.saving = true;
    const raw = this.form.getRawValue();
    const payload = {
      id: 0,
      companyName: raw.companyName,
      email: raw.email,
      mobileNumber: raw.mobileNumber || undefined,
      address: raw.address || undefined,
      gstNumber: raw.gstNumber || undefined,
      contactPerson: raw.contactPerson || undefined,
    };
    this.api.put<CompanyProfile>('/company/profile/update', payload).subscribe({
      next: () => this.router.navigate(['/profile']),
      error: (err) => {
        this.errorMessage = err?.error?.error || err?.error?.message || 'Failed to update profile';
        this.saving = false;
      },
    });
  }
}
