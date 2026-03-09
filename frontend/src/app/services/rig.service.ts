import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Rig } from '../models/rig.model';

@Injectable({ providedIn: 'root' })
export class RigService {
  constructor(private api: ApiService) {}

  getAll(): Observable<Rig[]> {
    return this.api.get<Rig[]>('/rigs');
  }

  getById(id: number): Observable<Rig> {
    return this.api.get<Rig>(`/rigs/${id}`);
  }

  create(rig: Partial<Rig>): Observable<Rig> {
    return this.api.post<Rig>('/rigs', rig);
  }

  update(id: number, rig: Partial<Rig>): Observable<Rig> {
    return this.api.put<Rig>(`/rigs/${id}`, rig);
  }

  delete(id: number): Observable<void> {
    return this.api.delete(`/rigs/${id}`);
  }
}
