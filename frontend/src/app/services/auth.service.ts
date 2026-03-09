import { Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { ApiService } from './api.service';
import {
  CompanyLoginRequest,
  CompanyRegisterRequest,
  LoginResponse,
  CompanyProfile,
} from '../models/auth.model';

const TOKEN_KEY = 'jwt_token';
const USER_KEY = 'auth_user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(private api: ApiService) {}

  register(data: CompanyRegisterRequest): Observable<LoginResponse> {
    return this.api.post<LoginResponse>('/company/register', data).pipe(
      tap((res) => {
        this.setSession(res);
      })
    );
  }

  login(data: CompanyLoginRequest): Observable<LoginResponse> {
    return this.api.post<LoginResponse>('/company/login', data).pipe(
      tap((res) => {
        this.setSession(res);
      })
    );
  }

  getProfile(): Observable<CompanyProfile> {
    return this.api.get<CompanyProfile>('/company/profile');
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  }

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  getStoredUser(): LoginResponse | null {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as LoginResponse;
    } catch {
      return null;
    }
  }

  private setSession(res: LoginResponse): void {
    localStorage.setItem(TOKEN_KEY, res.token);
    localStorage.setItem(USER_KEY, JSON.stringify(res));
  }
}
