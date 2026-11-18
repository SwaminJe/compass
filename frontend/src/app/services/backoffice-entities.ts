import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Observable, catchError, forkJoin, map, of, switchMap } from 'rxjs';
import { environment } from '../../environments/environment';
import { TokenService } from './token';
import { EntitySearchService } from './entity-search';
import { CompanyCardResponse, EntityCardService, SchoolCardResponse } from './entity-card';

export interface SchoolAdminRecord {
  type: 'SCHOOL';
  id: string;
  name: string;
  city: string;
  domains: string[];
  description: string;
  keyPoints: string[];
  image: string | null;
}

export interface CompanyAdminRecord {
  type: 'COMPANY';
  id: string;
  name: string;
  city: string;
  sector: string;
  siren: string;
  description: string;
  keyPoints: string[];
  image: string | null;
  validated: boolean;
}

export type AdminEntityRecord = SchoolAdminRecord | CompanyAdminRecord;

export type AdminEntityInput = Omit<SchoolAdminRecord, 'id'> | Omit<CompanyAdminRecord, 'id'>;

export interface AdminEntityPage {
  items: AdminEntityRecord[];
  totalCount: number;
}

interface SchoolRequestDto {
  name: string;
  image: string | null;
  city: string;
  domains: string[];
  description: string;
  keyPoints: string[];
}

interface CompanyRequestDto {
  name: string;
  image: string | null;
  city: string;
  sector: string;
  siren: string | null;
  description: string;
  keyPoints: string[];
}

export function adminErrorMessage(err: unknown, fallback: string): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'Le serveur ne repond pas.';
    }
    if (err.status === 401) {
      return 'Session expiree, reconnecte-toi.';
    }
    if (err.status === 403) {
      return 'Acces refuse : role admin requis.';
    }
    if (err.status === 404) {
      return "Cet element n'existe plus.";
    }
  }
  return fallback;
}

@Injectable({
  providedIn: 'root',
})
export class BackofficeEntitiesService {
  private baseUrl = environment.api.core;

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
    private searchService: EntitySearchService,
    private cardService: EntityCardService,
  ) {}

  list(search: string, page: number, size: number): Observable<AdminEntityPage> {
    const name = search.trim();
    return this.searchService.search(name ? { name } : {}, page, size).pipe(
      switchMap((result) => {
        if (result.items.length === 0) {
          return of({ items: [], totalCount: result.totalCount });
        }
        const records$ = result.items.map((item) => this.loadRecord(item.id, item.type));
        return forkJoin(records$).pipe(
          map((records) => ({
            items: records.filter((r): r is AdminEntityRecord => r !== null),
            totalCount: result.totalCount,
          })),
        );
      }),
    );
  }

  add(record: AdminEntityInput): Observable<void> {
    return this.http
      .post(`${this.baseUrl}/${this.resourcePath(record.type)}`, this.toDto(record), {
        headers: this.authHeaders(),
      })
      .pipe(map(() => undefined));
  }

  update(id: string, record: AdminEntityInput): Observable<void> {
    return this.http
      .patch(`${this.baseUrl}/${this.resourcePath(record.type)}/${id}`, this.toDto(record), {
        headers: this.authHeaders(),
      })
      .pipe(map(() => undefined));
  }

  remove(record: AdminEntityRecord): Observable<void> {
    return this.http.delete<void>(
      `${this.baseUrl}/${this.resourcePath(record.type)}/${record.id}`,
      {
        headers: this.authHeaders(),
      },
    );
  }

  private loadRecord(id: string, type: string): Observable<AdminEntityRecord | null> {
    const record$: Observable<AdminEntityRecord> =
      type === 'COMPANY'
        ? this.cardService.getCompanyCard(id).pipe(map((card) => this.fromCompanyCard(card)))
        : this.cardService.getSchoolCard(id).pipe(map((card) => this.fromSchoolCard(card)));
    return record$.pipe(catchError(() => of(null)));
  }

  private fromSchoolCard(card: SchoolCardResponse): SchoolAdminRecord {
    return {
      type: 'SCHOOL',
      id: card.id,
      name: card.name,
      city: card.city,
      domains: card.domains ?? [],
      description: card.description ?? '',
      keyPoints: card.keyPoints ?? [],
      image: card.image ?? null,
    };
  }

  private fromCompanyCard(card: CompanyCardResponse): CompanyAdminRecord {
    return {
      type: 'COMPANY',
      id: card.id,
      name: card.name,
      city: card.city,
      sector: card.sector ?? '',
      siren: '',
      description: card.description ?? '',
      keyPoints: card.keyPoints ?? [],
      image: card.image ?? null,
      validated: true,
    };
  }

  private toDto(record: AdminEntityInput): SchoolRequestDto | CompanyRequestDto {
    if (record.type === 'SCHOOL') {
      return {
        name: record.name,
        image: record.image ?? '',
        city: record.city,
        domains: record.domains,
        description: record.description,
        keyPoints: record.keyPoints,
      };
    }
    return {
      name: record.name,
      image: record.image ?? '',
      city: record.city,
      sector: record.sector,
      siren: record.siren || null,
      description: record.description,
      keyPoints: record.keyPoints,
    };
  }

  private resourcePath(type: AdminEntityRecord['type']): string {
    return type === 'COMPANY' ? 'companies' : 'schools';
  }

  private authHeaders(): HttpHeaders {
    const token = this.tokenService.getToken();
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }
}
