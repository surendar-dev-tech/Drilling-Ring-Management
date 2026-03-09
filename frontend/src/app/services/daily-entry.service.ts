import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { DailyEntryRequest, DailyEntryResponse, PreviousEntryValues } from '../models/daily-entry.model';

@Injectable({ providedIn: 'root' })
export class DailyEntryService {
  constructor(private api: ApiService) {}

  getEntries(): Observable<DailyEntryResponse[]> {
    return this.api.get<DailyEntryResponse[]>('/daily-entry');
  }

  getEntryById(id: number): Observable<DailyEntryResponse> {
    return this.api.get<DailyEntryResponse>(`/daily-entry/${id}`);
  }

  createEntry(request: DailyEntryRequest): Observable<DailyEntryResponse> {
    return this.api.post<DailyEntryResponse>('/daily-entry', request);
  }

  updateEntry(id: number, request: DailyEntryRequest): Observable<DailyEntryResponse> {
    return this.api.put<DailyEntryResponse>(`/daily-entry/${id}`, request);
  }

  deleteEntry(id: number): Observable<void> {
    return this.api.delete(`/daily-entry/${id}`);
  }

  getByDate(date: string): Observable<DailyEntryResponse[]> {
    return this.api.get<DailyEntryResponse[]>('/daily-entry', { date });
  }

  getPreviousValues(rigId: number): Observable<PreviousEntryValues> {
    return this.api.get<PreviousEntryValues>(`/daily-entry/previous/${rigId}`);
  }
}
