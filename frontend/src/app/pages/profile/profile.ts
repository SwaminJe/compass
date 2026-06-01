import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ProfileService } from '../../services/profile';
import { TokenService } from '../../services/token';
import { UserProfile } from '../../models/profile.models';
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
