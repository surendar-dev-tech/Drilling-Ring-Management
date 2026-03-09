import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { EmployeeService } from '../../../services/employee.service';
import { RigService } from '../../../services/rig.service';
import { Rig } from '../../../models/rig.model';

const ROLES = ['Manager', 'Operator', 'Supervisor'];
const STATUSES = ['Active', 'Inactive'];

@Component({
  selector: 'app-employee-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './employee-form.component.html',
  styleUrls: ['./employee-form.component.css'],
})
export class EmployeeFormComponent implements OnInit {
  form: FormGroup;
  rigs: Rig[] = [];
  saving = false;
  errorMessage = '';
  editingId: number | null = null;
  roles = ROLES;
  statuses = STATUSES;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private route: ActivatedRoute,
    private employeeService: EmployeeService,
    private rigService: RigService,
  ) {
    this.form = this.fb.group({
      employeeName: ['', Validators.required],
      employeeId: [''],
      email: ['', Validators.email],
      mobileNumber: [''],
      role: [null as string | null],
      assignedRigId: [null as number | null],
      joiningDate: [null as string | null],
      status: ['Active'],
    });
  }

  ngOnInit() {
    this.rigService.getAll().subscribe((list) => (this.rigs = list));
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.editingId = +id;
      this.employeeService.getById(this.editingId).subscribe({
        next: (e) =>
          this.form.patchValue({
            employeeName: e.employeeName,
            employeeId: e.employeeId ?? '',
            email: e.email ?? '',
            mobileNumber: e.mobileNumber ?? '',
            role: e.role ?? null,
            assignedRigId: e.assignedRigId ?? null,
            joiningDate: e.joiningDate ?? null,
            status: e.status ?? 'Active',
          }),
        error: () => (this.errorMessage = 'Failed to load employee'),
      });
    }
  }

  onSubmit() {
    if (this.form.invalid) return;
    this.errorMessage = '';
    this.saving = true;
    const raw = this.form.getRawValue();
    const payload = {
      employeeName: raw.employeeName,
      employeeId: raw.employeeId || undefined,
      email: raw.email || undefined,
      mobileNumber: raw.mobileNumber || undefined,
      role: raw.role || undefined,
      assignedRigId: raw.assignedRigId ?? undefined,
      joiningDate: raw.joiningDate || undefined,
      status: raw.status || 'Active',
    };
    const req = this.editingId
      ? this.employeeService.update(this.editingId, payload)
      : this.employeeService.create(payload);
    req.subscribe({
      next: () => this.router.navigate(['/employees']),
      error: (err) => {
        this.errorMessage = err?.error?.error || err?.error?.message || 'Failed to save employee';
        this.saving = false;
      },
    });
  }
}
