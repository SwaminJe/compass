import { Component, computed, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { switchMap } from 'rxjs';
import { entityImageUrl } from '../../services/entity-card';
import { EntityBannerInfo, EntityMediaService } from '../../services/entity-media';

// Wide header image of an entity: a photo of the campus / building when one is
// available, otherwise a gradient in the entity color with its logo blown up
// and blurred in the background.
@Component({
  selector: 'app-entity-banner',
  imports: [],
  template: `
    <div class="relative w-full h-full overflow-hidden" [class]="gradientClass()">
      @if (showPhoto()) {
        <img
          [src]="banner()!.url"
          [alt]="'Photo : ' + name()"
          class="absolute inset-0 w-full h-full object-cover"
          (error)="onPhotoError()"
        />
      } @else {
        <div class="absolute inset-0 opacity-25 bg-[radial-gradient(circle,#ffffff_1px,transparent_1px)] bg-size-[18px_18px]"></div>
        @if (logoUrl()) {
          <img
            [src]="logoUrl()"
            alt=""
            aria-hidden="true"
            class="absolute -right-10 top-1/2 -translate-y-1/2 h-[160%] aspect-square object-contain opacity-20 blur-sm rotate-[-8deg]"
          />
        }
      }
      <div class="absolute inset-0 bg-linear-to-t from-black/55 via-black/10 to-transparent"></div>
      @if (showPhoto()) {
        <a
          [href]="banner()!.credit.source"
          target="_blank"
          rel="noopener noreferrer"
          class="absolute bottom-2 right-3 max-w-[60%] truncate text-[10px] text-white/70 hover:text-white"
          [title]="banner()!.credit.author + ' — ' + banner()!.credit.license"
        >
          Photo : {{ banner()!.credit.author }} · {{ banner()!.credit.license }}
        </a>
      }
    </div>
  `,
  host: { class: 'block' },
})
export class EntityBanner {
  readonly image = input<string | null | undefined>(null);
  readonly name = input('');
  readonly isCompany = input(false);

  private media = inject(EntityMediaService);

  // Follows the image input: each new entity looks up its own banner.
  readonly banner = toSignal(
    toObservable(this.image).pipe(switchMap((image) => this.media.banner(image))),
    { initialValue: null as EntityBannerInfo | null },
  );
  private readonly failedUrl = signal<string | null>(null);
  readonly showPhoto = computed(() => {
    const banner = this.banner();
    return !!banner && banner.url !== this.failedUrl();
  });

  readonly logoUrl = computed(() => entityImageUrl(this.image()));

  readonly gradientClass = computed(() =>
    this.isCompany()
      ? 'bg-linear-to-br from-[#0096C7] via-[#0077B6] to-[#03045E]'
      : 'bg-linear-to-br from-[#03045E] via-[#1a1a80] to-[#0096C7]',
  );

  onPhotoError(): void {
    this.failedUrl.set(this.banner()?.url ?? null);
  }
}
