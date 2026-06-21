import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SendsInternsResponse {
  id: number;
  schoolId: number;
  schoolName: string;
  companyId: number;
  companyName: string;
  weight: number;
}

export interface SchoolResponse {
  id: number;
  name: string;
  ratingAvg: number;
  reviewCount: number;
}

export interface CompanyResponse {
  id: number;
  name: string;
  ratingAvg: number;
  reviewCount: number;
}

@Injectable({
  providedIn: 'root',
})
export class GraphEntityService {
  private baseUrl = 'http://localhost:8081';

  constructor(private http: HttpClient) {}

  getSchoolLinks(schoolId: number): Observable<SendsInternsResponse[]> {
    return this.http.get<SendsInternsResponse[]>(
      `${this.baseUrl}/sends-interns/school/${schoolId}`,
    );
  }

  getCompanyLinks(companyId: number): Observable<SendsInternsResponse[]> {
    return this.http.get<SendsInternsResponse[]>(
      `${this.baseUrl}/sends-interns/company/${companyId}`,
    );
  }

  getSchool(id: number): Observable<SchoolResponse> {
    return this.http.get<SchoolResponse>(`${this.baseUrl}/schools/${id}`);
  }

  getCompany(id: number): Observable<CompanyResponse> {
    return this.http.get<CompanyResponse>(`${this.baseUrl}/companies/${id}`);
  }
}
