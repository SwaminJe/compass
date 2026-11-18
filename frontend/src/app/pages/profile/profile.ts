import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ProfileService } from '../../services/profile';
import { TokenService } from '../../services/token';
import { HttpErrorResponse } from '@angular/common/http';
import { ProfileUpdate, UserProfile } from '../../models/profile.models';
import { ProfileHeaderComponent } from './components/profile-header/profile-header';
import { TimelineSectionComponent } from './components/timeline-section/timeline-section';
import { ReviewCardComponent } from './components/review-card/review-card';
import { ForumCardComponent } from './components/forum-card/forum-card';
import { Header } from '../../components/header/header';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    CommonModule,
    Header,
    ProfileHeaderComponent,
    TimelineSectionComponent,
    ReviewCardComponent,
    ForumCardComponent,
  ],
  templateUrl: './profile.html',
  styleUrl: './profile.css',
})
export class ProfileComponent implements OnInit {
  profile = signal<UserProfile | null>(null);
  isOwner = signal(false);
  error = signal(false);
  editing = signal(false);
  saving = signal(false);
  saveError = signal<string | null>(null);

  constructor(
    private route: ActivatedRoute,
    private profileService: ProfileService,
    private tokenService: TokenService,
  ) {}

  ngOnInit(): void {
    const uid = this.route.snapshot.paramMap.get('uid') ?? '';
    this.isOwner.set(this.tokenService.getUid() === uid);
    this.profileService.getProfile(uid).subscribe({
      next: (data) => {
        this.profile.set(data);
      },
      error: () => {
        this.error.set(true);
      },
    });
  }

  onEditStart(): void {
    this.saveError.set(null);
    this.editing.set(true);
  }

  onEditCancel(): void {
    this.editing.set(false);
    this.saveError.set(null);
  }

  onSaveProfile(update: ProfileUpdate): void {
    if (!this.profile() || this.saving()) return;
    this.saving.set(true);
    this.saveError.set(null);
    this.profileService.updateMyProfile(update).subscribe({
      next: (account) => {
        this.profile.update((p) =>
          p
            ? {
                ...p,
                displayName: account.displayName,
                profilePicture: account.profilePicture,
                description: account.description,
                birthDate: account.birthDate,
                gender: account.gender,
                currentJobPosition: account.currentJobPosition,
              }
            : p,
        );
        this.saving.set(false);
        this.editing.set(false);
      },
      error: (err: unknown) => {
        this.saving.set(false);
        this.saveError.set(
          err instanceof HttpErrorResponse && err.status === 400
            ? 'Certaines informations sont invalides. Vérifiez le formulaire.'
            : "Impossible d'enregistrer le profil. Réessayez plus tard.",
        );
      },
    });
  }

  onToggleReviewAnonymous(reviewId: string): void {
    if (!this.profile()) return;
    this.profileService.toggleReviewAnonymous(this.profile()!.uid, reviewId).subscribe({
      next: () => {
        const p = this.profile()!;
        const reviews = p.reviews.map((r) =>
          r.id === reviewId ? { ...r, anonymous: !r.anonymous } : r,
        );
        this.profile.set({ ...p, reviews });
      },
    });
  }

  onDeleteReview(reviewId: string): void {
    if (!this.profile()) return;
    this.profileService.deleteReview(this.profile()!.uid, reviewId).subscribe({
      next: () => {
        const p = this.profile()!;
        this.profile.set({ ...p, reviews: p.reviews.filter((r) => r.id !== reviewId) });
      },
    });
  }

  onToggleMessageAnonymous(messageId: string): void {
    if (!this.profile()) return;
    this.profileService.toggleMessageAnonymous(this.profile()!.uid, messageId).subscribe({
      next: () => {
        const p = this.profile()!;
        const messages = p.messages.map((m) =>
          m.id === messageId ? { ...m, anonymous: !m.anonymous } : m,
        );
        this.profile.set({ ...p, messages });
      },
    });
  }

  onDeleteMessage(messageId: string): void {
    if (!this.profile()) return;
    this.profileService.deleteMessage(this.profile()!.uid, messageId).subscribe({
      next: () => {
        const p = this.profile()!;
        this.profile.set({ ...p, messages: p.messages.filter((m) => m.id !== messageId) });
      },
    });
  }
}
