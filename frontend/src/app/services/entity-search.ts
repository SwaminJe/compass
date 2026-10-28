import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface RatingFilter {
  field: string;
  matchType: 'exact' | 'sup' | 'inf' | 'range';
  value: number;
  max?: number;
}

export interface SearchRequest {
  name?: string;
  cities?: string[];
  tags?: string[];
  type?: string;
  ratings?: RatingFilter[];
}

export interface SearchResultItem {
  id: string;
  type: string;
}

export interface SearchFacetsResponse {
  cities: string[];
  tags: string[];
}

export interface PagedSearchResponse {
  items: SearchResultItem[];
  hasNext: boolean;
  totalCount: number;
}

@Injectable({
  providedIn: 'root',
})
export class EntitySearchService {
  private baseUrl = environment.api.core;

  constructor(private http: HttpClient) {}

  search(request: SearchRequest, page: number, size: number): Observable<PagedSearchResponse> {
    return this.http.post<PagedSearchResponse>(`${this.baseUrl}/search`, request, {
      params: { page, size },
    });
  }

  getFacets(type?: string): Observable<SearchFacetsResponse> {
    return this.http.get<SearchFacetsResponse>(`${this.baseUrl}/search/facets`, {
      params: type ? { type } : {},
    });
  }
}
