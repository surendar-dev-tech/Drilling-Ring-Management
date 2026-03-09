import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Machine } from '../models/machine.model';

@Injectable({ providedIn: 'root' })
export class MachineService {
  constructor(private api: ApiService) {}

  getAll(): Observable<Machine[]> {
    return this.api.get<Machine[]>('/machines');
  }

  getByRigId(rigId: number): Observable<Machine[]> {
    return this.api.get<Machine[]>(`/machines/rig/${rigId}`);
  }

  getById(id: number): Observable<Machine> {
    return this.api.get<Machine>(`/machines/${id}`);
  }

  create(machine: Partial<Machine>): Observable<Machine> {
    return this.api.post<Machine>('/machines', machine);
  }

  update(id: number, machine: Partial<Machine>): Observable<Machine> {
    return this.api.put<Machine>(`/machines/${id}`, machine);
  }

  delete(id: number): Observable<void> {
    return this.api.delete(`/machines/${id}`);
  }
}
