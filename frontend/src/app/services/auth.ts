import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface LoginResponse {
  token: string;
  refreshToken: string;
  uid: string;
  email: string;
  displayName: string;
  role: string;
}

@Injectable({
  providedIn: 'root',
})
export class Auth {
  private baseUrl = `${environment.api.auth}/users`;

  constructor(private http: HttpClient) {}

  login(email: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/login`, { email, password });
  }

  register(displayName: string, email: string, password: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/register`, { displayName, email, password });
  }

  // Firebase emails the reset link. Answers 204 whether or not the address has an account.
  requestPasswordReset(email: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/reset-password`, { email });
  }
}
