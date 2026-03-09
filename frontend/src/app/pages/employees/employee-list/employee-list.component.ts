import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { EmployeeService } from '../../../services/employee.service';
import { Employee } from '../../../models/employee.model';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './employee-list.component.html',
  styleUrls: ['./employee-list.component.css'],
})
export class EmployeeListComponent implements OnInit {
  employees: Employee[] = [];
  loading = false;
  loadError: string | null = null;
  searchQuery = '';
  showDeleteConfirm = false;
  employeeToDelete: Employee | null = null;

  constructor(private employeeService: EmployeeService) {}

  ngOnInit() {
    this.load();
  }

  load() {
    this.loading = true;
    this.loadError = null;
    const q = this.searchQuery.trim() || undefined;
    this.employeeService.getAll(q).subscribe({
      next: (list) => {
        this.employees = list ?? [];
        this.loading = false;
      },
      error: (err) => {
        this.employees = [];
        this.loadError = err?.error?.error || err?.message || 'Failed to load employees';
        this.loading = false;
      },
    });
  }

  onSearch() {
    this.load();
  }

  confirmDelete(emp: Employee) {
    this.employeeToDelete = emp;
    this.showDeleteConfirm = true;
  }

  cancelDelete() {
    this.showDeleteConfirm = false;
    this.employeeToDelete = null;
  }

  deleteEmployee() {
    if (!this.employeeToDelete) return;
    this.employeeService.delete(this.employeeToDelete.id).subscribe({
      next: () => {
        this.load();
        this.cancelDelete();
      },
      error: () => this.cancelDelete(),
    });
  }
}
