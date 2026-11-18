import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TokenService } from './token';

export interface LoginResponse {
  token: string;
  refreshToken: string;
  uid: string;
  email: string;
  displayName: string;
  role: string;
}

export interface CurrentUser {
  uid: string;
  role: string;
}

@Injectable({
  providedIn: 'root',
})
export class Auth {
  private baseUrl = `${environment.api.auth}/users`;

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
  ) {}

  login(email: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/login`, { email, password });
  }

  me(): Observable<CurrentUser> {
    const token = this.tokenService.getToken();
    const headers = token
      ? new HttpHeaders({ Authorization: `Bearer ${token}` })
      : new HttpHeaders();
    return this.http.get<CurrentUser>(`${this.baseUrl}/me`, { headers });
  }

  register(displayName: string, email: string, password: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/register`, { displayName, email, password });
  }

  // Firebase emails the reset link. Answers 204 whether or not the address has an account.
  requestPasswordReset(email: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/reset-password`, { email });
  }
}
