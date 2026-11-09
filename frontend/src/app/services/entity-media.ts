import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, map, of, shareReplay } from 'rxjs';

export interface BannerCredit {
  author: string;
  license: string;
  source: string;
}

export interface EntityBannerInfo {
  url: string;
  credit: BannerCredit;
}

// Banner photos live in public/entitybanner/<slug>.jpg, where <slug> is the
// logo file name without its extension (public/entityavatar/epita.jpeg -> epita).
// credits.json lists the available photos with their author and licence
// (Wikimedia Commons), so an entity without a photo never triggers a 404.
export function entitySlug(image: string | null | undefined): string | null {
  if (!image) {
    return null;
  }
  const file = image.split('/').pop() ?? '';
  const slug = file.replace(/\.[a-z0-9]+$/i, '').toLowerCase();
  return slug || null;
}

@Injectable({
  providedIn: 'root',
})
export class EntityMediaService {
  private readonly credits$: Observable<Record<string, BannerCredit>>;

  constructor(http: HttpClient) {
    this.credits$ = http.get<Record<string, BannerCredit>>('/entitybanner/credits.json').pipe(
      catchError(() => of({})),
      shareReplay(1),
    );
  }

  banner(image: string | null | undefined): Observable<EntityBannerInfo | null> {
    const slug = entitySlug(image);
    if (!slug) {
      return of(null);
    }
    return this.credits$.pipe(
      map((credits) => {
        const credit = credits[slug];
        return credit ? { url: `/entitybanner/${slug}.jpg`, credit } : null;
      }),
    );
  }
}
