import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface SearchResponse {
  id: string;
  name: string;
  ratingAvg: number;
  reviewCount: number;
  type: string;
}

export enum SearchType {
  ALL = 'ALL',
  COMPANY = 'COMPANY',
  SCHOOL = 'SCHOOL',
}

@Injectable({
  providedIn: 'root',
})
export class SearchService {
  private baseUrl = environment.apiGraph;

  constructor(private http: HttpClient) {}

  search(name: string, type: SearchType = SearchType.ALL): Observable<SearchResponse[]> {
    return this.http.get<SearchResponse[]>(`${this.baseUrl}/search`, {
      params: {
        name,
        type,
      },
    });
  }
}
