import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  signal,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  CompanyEntry,
  Gender,
  PROFILE_DESCRIPTION_MAX_LENGTH,
  PROFILE_JOB_POSITION_MAX_LENGTH,
  ProfileUpdate,
  SchoolEntry,
  UserProfile,
} from '../../../../models/profile.models';
import { resizeProfilePicture } from './resize-image';

const GENDER_LABELS: Record<Gender, string> = {
  homme: 'Homme',
  femme: 'Femme',
  autre: 'Autre',
};

@Component({
  selector: 'app-profile-header',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile-header.html',
  styleUrl: './profile-header.css',
})
export class ProfileHeaderComponent implements OnChanges {
  @Input({ required: true }) profile!: UserProfile;
  @Input() isOwner = false;
  @Input() editing = false;
  @Input() saving = false;
  @Input() errorMessage: string | null = null;

  @Output() editStart = new EventEmitter<void>();
  @Output() editCancel = new EventEmitter<void>();
  @Output() save = new EventEmitter<ProfileUpdate>();

  readonly descriptionMax = PROFILE_DESCRIPTION_MAX_LENGTH;
  readonly jobPositionMax = PROFILE_JOB_POSITION_MAX_LENGTH;
  readonly genderOptions = Object.entries(GENDER_LABELS) as [Gender, string][];
  readonly today = new Date().toISOString().slice(0, 10);

  // Edit form state, filled from the profile when edit mode opens.
  displayName = signal('');
  currentJobPosition = signal('');
  gender = signal<Gender | ''>('');
  birthDate = signal('');
  description = signal('');
  profilePicture = signal<string | null>(null);
  pictureError = signal<string | null>(null);
  processingPicture = signal(false);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['editing'] && this.editing) {
      this.populateForm();
    }
  }

  get schools(): SchoolEntry[] {
    return this.profile.schools;
  }

  get companies(): CompanyEntry[] {
    return this.profile.companies;
  }

  get currentSchool(): SchoolEntry | null {
    return this.schools[0] ?? null;
  }

  get currentCompany(): CompanyEntry | null {
    return this.companies[0] ?? null;
  }

  get initials(): string {
    const name = this.editing ? this.displayName() : this.profile.displayName;
    return (name ?? '')
      .split(' ')
      .filter((word) => word.length > 0)
      .map((word) => word[0])
      .join('')
      .toUpperCase()
      .slice(0, 2);
  }

  /** Picture shown in the avatar: the pending one while editing. */
  get avatarPicture(): string | null {
    return this.editing ? this.profilePicture() : this.profile.profilePicture;
  }

  get genderLabel(): string | null {
    return this.profile.gender ? GENDER_LABELS[this.profile.gender] : null;
  }

  get age(): number | null {
    const birthDate = this.profile.birthDate;
    if (!birthDate) return null;
    const [year, month, day] = birthDate.split('-').map(Number);
    if (!year || !month || !day) return null;
    const now = new Date();
    let age = now.getFullYear() - year;
    if (now.getMonth() + 1 < month || (now.getMonth() + 1 === month && now.getDate() < day)) {
      age--;
    }
    return age >= 0 ? age : null;
  }

  get canSave(): boolean {
    return (
      this.displayName().trim().length > 0 &&
      this.description().length <= this.descriptionMax &&
      this.currentJobPosition().length <= this.jobPositionMax &&
      (!this.birthDate() || this.birthDate() <= this.today) &&
      !this.processingPicture()
    );
  }

  async onPictureSelected(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';
    if (!file) return;

    this.pictureError.set(null);
    this.processingPicture.set(true);
    try {
      this.profilePicture.set(await resizeProfilePicture(file));
    } catch (err) {
      this.pictureError.set(err instanceof Error ? err.message : "Impossible de lire l'image.");
    } finally {
      this.processingPicture.set(false);
    }
  }

  removePicture(): void {
    this.profilePicture.set(null);
    this.pictureError.set(null);
  }

  onCancel(): void {
    this.editCancel.emit();
  }

  onSave(): void {
    if (!this.canSave || this.saving) return;

    const update: ProfileUpdate = {
      description: this.description().trim(),
      birthDate: this.birthDate(),
      gender: this.gender(),
      currentJobPosition: this.currentJobPosition().trim(),
    };
    const displayName = this.displayName().trim();
    if (displayName !== this.profile.displayName) {
      update.displayName = displayName;
    }
    // Only send the picture when it changed: it can weigh up to 200 KB.
    const picture = this.profilePicture();
    if (picture !== this.profile.profilePicture) {
      update.profilePicture = picture ?? '';
    }
    this.save.emit(update);
  }

  private populateForm(): void {
    this.displayName.set(this.profile.displayName ?? '');
    this.currentJobPosition.set(this.profile.currentJobPosition ?? '');
    this.gender.set(this.profile.gender ?? '');
    this.birthDate.set(this.profile.birthDate ?? '');
    this.description.set(this.profile.description ?? '');
    this.profilePicture.set(this.profile.profilePicture);
    this.pictureError.set(null);
  }
}
