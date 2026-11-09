import { Component, computed, input, signal } from '@angular/core';
import { entityImageUrl } from '../../services/entity-card';

// Entity logo. Falls back to the entity initials, colored by type, when there
// is no logo or the file fails to load.
@Component({
  selector: 'app-entity-avatar',
  imports: [],
  template: `
    @if (showImage()) {
      <img
        [src]="src()"
        [alt]="name()"
        class="w-full h-full rounded-full object-contain bg-white"
        (error)="failedSrc.set(src())"
      />
    } @else {
      <span
        class="flex items-center justify-center w-full h-full rounded-full text-white font-semibold select-none"
        [class]="isCompany() ? 'bg-[#0096C7]' : 'bg-[#03045E]'"
        [style.font-size]="fontSize()"
        [attr.aria-label]="name()"
      >
        {{ initials() }}
      </span>
    }
  `,
  host: {
    class: 'block shrink-0 rounded-full overflow-hidden',
  },
})
export class EntityAvatar {
  readonly image = input<string | null | undefined>(null);
  readonly name = input('');
  readonly isCompany = input(false);
  // Used to scale the initials; the host size is set by the parent's classes.
  readonly size = input(40);

  // Derived from the input, so the logo always follows the latest value.
  readonly src = computed(() => entityImageUrl(this.image()));
  // Remembers which URL failed: a new image gets its own chance to load.
  readonly failedSrc = signal<string | null>(null);
  readonly showImage = computed(() => !!this.src() && this.src() !== this.failedSrc());

  readonly initials = computed(() => {
    const words = (this.name() || '?')
      .replace(/[^\p{L}\p{N}\s-]/gu, ' ')
      .split(/[\s-]+/)
      .filter(Boolean);
    if (words.length === 1) {
      return words[0].slice(0, 2).toUpperCase();
    }
    return (words[0].charAt(0) + words[1].charAt(0)).toUpperCase();
  });

  readonly fontSize = computed(() => `${Math.round(this.size() * 0.38)}px`);
}
