import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TokenService } from './token';
import { CreateSchoolReviewRequest, CreateInternshipReviewRequest } from '../models/review-request.models';

export interface ReviewCardResponse {
  id: string;
  title: string;
  ratingGlobal: number;
  displayName: string;
  type: string;
}

export interface PagedReviewResponse {
  items: ReviewCardResponse[];
  hasNext: boolean;
}

export interface ReviewDetailResponse {
  id: string;
  title: string;
  displayName: string;
  type: string;
  dateStart: string;
  dateEnd: string;
  ratingGlobal: number;
  content: string;
  createdAt: string;
  schoolId?: string;
  schoolName?: string;
  program?: string;
  ratingCourses?: number;
  ratingJobMarket?: number;
  ratingTeaching?: number;
  ratingWorkload?: number;
  ratingFaculty?: number;
  companyId?: string;
  companyName?: string;
  position?: string;
  internshipType?: string;
  durationWeeks?: number;
  searchDurationWeeks?: number;
  ratingAtmosphere?: number;
  ratingSupervision?: number;
  ratingTasks?: number;
  salaryRange?: string;
}

@Injectable({
  providedIn: 'root',
})
export class ReviewService {
  private baseUrl = environment.api.core;

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
  ) {}

  private authHeaders(): HttpHeaders {
    const token = this.tokenService.getToken();
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }

  createSchoolReview(body: CreateSchoolReviewRequest): Observable<string> {
    return this.http.post<string>(`${this.baseUrl}/reviews/school`, body, {
      headers: this.authHeaders(),
    });
  }

  createInternshipReview(body: CreateInternshipReviewRequest): Observable<string> {
    return this.http.post<string>(`${this.baseUrl}/reviews/internship`, body, {
      headers: this.authHeaders(),
    });
  }

  updateReviewStatus(id: string, status: string): Observable<void> {
    return this.http.patch<void>(
      `${this.baseUrl}/reviews/${id}`,
      { status },
      { headers: this.authHeaders() },
    );
  }

  getSchoolReviews(schoolId: string, page: number, size: number): Observable<PagedReviewResponse> {
    return this.http.get<PagedReviewResponse>(`${this.baseUrl}/reviews/school/${schoolId}`, {
      params: { page: `${page}`, size: `${size}` },
    });
  }

  getCompanyReviews(companyId: string, page: number, size: number): Observable<PagedReviewResponse> {
    return this.http.get<PagedReviewResponse>(`${this.baseUrl}/reviews/company/${companyId}`, {
      params: { page: `${page}`, size: `${size}` },
    });
  }

  getReviewDetail(id: string): Observable<ReviewDetailResponse> {
    return this.http.get<ReviewDetailResponse>(`${this.baseUrl}/reviews/${id}`);
  }
}
