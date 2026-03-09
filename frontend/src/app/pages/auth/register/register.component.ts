import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css'],
})
export class RegisterComponent {
  form: FormGroup;
  loading = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private auth: AuthService,
    private router: Router
  ) {
    this.form = this.fb.group({
      companyName: ['', [Validators.required, Validators.maxLength(255)]],
      email: ['', [Validators.required, Validators.email]],
      mobileNumber: ['', Validators.maxLength(20)],
      address: ['', Validators.maxLength(500)],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required],
    });
  }

  onSubmit() {
    if (this.form.invalid) return;
    const raw = this.form.getRawValue();
    if (raw.password !== raw.confirmPassword) {
      this.errorMessage = 'Password and confirm password do not match';
      return;
    }
    this.errorMessage = '';
    this.loading = true;
    this.auth
      .register({
        companyName: raw.companyName,
        email: raw.email,
        mobileNumber: raw.mobileNumber || undefined,
        address: raw.address || undefined,
        password: raw.password,
        confirmPassword: raw.confirmPassword,
      })
      .subscribe({
        next: () => this.router.navigate(['/dashboard']),
        error: (err) => {
          this.errorMessage =
            err?.error?.error ||
            err?.error?.message ||
            err?.message ||
            'Registration failed';
          this.loading = false;
        },
      });
  }
}
