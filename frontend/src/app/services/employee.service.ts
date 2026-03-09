import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Employee } from '../models/employee.model';

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  constructor(private api: ApiService) {}

  getAll(query?: string): Observable<Employee[]> {
    const params = query ? { q: query } : undefined;
    return this.api.get<Employee[]>('/employees', params);
  }

  getById(id: number): Observable<Employee> {
    return this.api.get<Employee>(`/employees/${id}`);
  }

  create(employee: Partial<Employee>): Observable<Employee> {
    return this.api.post<Employee>('/employees', employee);
  }

  update(id: number, employee: Partial<Employee>): Observable<Employee> {
    return this.api.put<Employee>(`/employees/${id}`, employee);
  }

  delete(id: number): Observable<void> {
    return this.api.delete(`/employees/${id}`);
  }
}
