import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SendsInternsResponse {
  id: string;
  schoolId: string;
  schoolName: string;
  companyId: string;
  companyName: string;
  weight: number;
}

export interface SchoolResponse {
  id: string;
  name: string;
  ratingAvg: number;
  reviewCount: number;
}

export interface CompanyResponse {
  id: string;
  name: string;
  ratingAvg: number;
  reviewCount: number;
}

@Injectable({
  providedIn: 'root',
})
export class GraphEntityService {
  private baseUrl = environment.api.graph;

  constructor(private http: HttpClient) {}

  getSchoolLinks(schoolId: string): Observable<SendsInternsResponse[]> {
    return this.http.get<SendsInternsResponse[]>(
      `${this.baseUrl}/sends-interns/school/${schoolId}`,
    );
  }

  getCompanyLinks(companyId: string): Observable<SendsInternsResponse[]> {
    return this.http.get<SendsInternsResponse[]>(
      `${this.baseUrl}/sends-interns/company/${companyId}`,
    );
  }

  getSchool(id: string): Observable<SchoolResponse> {
    return this.http.get<SchoolResponse>(`${this.baseUrl}/schools/${id}`);
  }

  getCompany(id: string): Observable<CompanyResponse> {
    return this.http.get<CompanyResponse>(`${this.baseUrl}/companies/${id}`);
  }

  getAllSchools(): Observable<SchoolResponse[]> {
    return this.http.get<SchoolResponse[]>(`${this.baseUrl}/schools`);
  }

  getAllCompanies(): Observable<CompanyResponse[]> {
    return this.http.get<CompanyResponse[]>(`${this.baseUrl}/companies`);
  }
}
