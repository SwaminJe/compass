import { Component, Input } from '@angular/core';

const STAR_POINTS =
  '12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2';

// Read-only 5-star rating, filled to the nearest half star.
@Component({
  selector: 'app-star-display',
  imports: [],
  template: `
    <span class="inline-flex items-center gap-0.5" [attr.aria-label]="label" role="img">
      @for (fill of fills; track $index) {
        <svg [attr.width]="size" [attr.height]="size" viewBox="0 0 24 24" aria-hidden="true">
          <defs>
            <clipPath [attr.id]="clipId($index)">
              <rect x="0" y="0" [attr.width]="24 * fill" height="24" />
            </clipPath>
          </defs>
          <polygon [attr.points]="points" fill="none" stroke="#FFD166" stroke-width="2" stroke-linejoin="round" />
          <polygon
            [attr.points]="points"
            fill="#FFD166"
            stroke="#FFD166"
            stroke-width="2"
            stroke-linejoin="round"
            [attr.clip-path]="'url(#' + clipId($index) + ')'"
          />
        </svg>
      }
    </span>
  `,
})
export class StarDisplay {
  private static nextId = 0;
  private readonly uid = `star-${StarDisplay.nextId++}`;

  @Input() rating: number | null | undefined = 0;
  @Input() size = 14;

  readonly points = STAR_POINTS;

  get fills(): number[] {
    const rounded = Math.round((this.rating ?? 0) * 2) / 2;
    return [0, 1, 2, 3, 4].map((i) => Math.max(0, Math.min(1, rounded - i)));
  }

  get label(): string {
    return `${(this.rating ?? 0).toFixed(1)} sur 5`;
  }

  clipId(index: number): string {
    return `${this.uid}-${index}`;
  }
}
