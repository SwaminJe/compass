import { Component, OnInit, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Auth } from '../../services/auth';

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css',
})
export class ForgotPassword implements OnInit {
  email = signal('');
  loading = signal(false);
  errorMessage = signal('');
  sentTo = signal<string | null>(null);

  constructor(
    private authService: Auth,
    private route: ActivatedRoute,
  ) {}

  ngOnInit(): void {
    this.email.set(this.route.snapshot.queryParamMap.get('email') ?? '');
  }

  onSubmit(): void {
    if (this.loading()) {
      return;
    }
    const email = this.email().trim();
    if (!EMAIL_PATTERN.test(email)) {
      this.errorMessage.set('Saisis une adresse e-mail valide.');
      return;
    }
    this.errorMessage.set('');
    this.loading.set(true);
    this.authService.requestPasswordReset(email).subscribe({
      next: () => {
        this.loading.set(false);
        this.sentTo.set(email);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        if (err.status === 400) {
          this.errorMessage.set('Adresse e-mail invalide.');
        } else if (err.status === 429) {
          this.errorMessage.set('Trop de tentatives. Réessaie dans quelques minutes.');
        } else {
          this.errorMessage.set('Une erreur est survenue. Réessaie plus tard.');
        }
      },
    });
  }

  retry(): void {
    this.sentTo.set(null);
  }
}
