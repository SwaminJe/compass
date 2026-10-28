import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SchoolCardResponse {
  id: string;
  name: string;
  image: string;
  city: string;
  domains: string[];
  keyPoints: string[];
  description: string;
  ratingAvg: number;
  reviewCount: number;
  ratingCourses: number;
  ratingJobMarket: number;
  ratingTeaching: number;
  ratingWorkload: number;
  ratingFaculty: number;
}

export interface CompanyCardResponse {
  id: string;
  name: string;
  image: string;
  city: string;
  sector: string;
  keyPoints: string[];
  description: string;
  ratingAvg: number;
  reviewCount: number;
  ratingAtmosphere: number;
  ratingSupervision: number;
  ratingTasks: number;
}

// Backend stores paths like "public/entityavatar/epita.png"; Angular serves
// the contents of frontend/public at the site root, so strip that prefix.
export function entityImageUrl(image: string | null | undefined): string | null {
  if (!image) {
    return null;
  }
  return image.startsWith('public/') ? `/${image.slice('public/'.length)}` : image;
}

@Injectable({
  providedIn: 'root',
})
export class EntityCardService {
  private baseUrl = environment.api.core;

  constructor(private http: HttpClient) {}

  getSchoolCard(id: string): Observable<SchoolCardResponse> {
    return this.http.get<SchoolCardResponse>(`${this.baseUrl}/schools/${id}/card`);
  }

  getCompanyCard(id: string): Observable<CompanyCardResponse> {
    return this.http.get<CompanyCardResponse>(`${this.baseUrl}/companies/${id}/card`);
  }
}
