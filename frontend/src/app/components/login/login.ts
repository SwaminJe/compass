import { Component, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Auth } from '../../services/auth';
import { TokenService } from '../../services/token';

const BANNED_MESSAGE = 'Ton compte a été suspendu.';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  email = signal('');
  password = signal('');
  errorMessage = signal('');
  loading = signal(false);

  constructor(
    private authService: Auth,
    private tokenService: TokenService,
    private router: Router,
    route: ActivatedRoute,
  ) {
    route.queryParamMap.pipe(takeUntilDestroyed()).subscribe((params) => {
      if (params.get('banned')) {
        this.errorMessage.set(BANNED_MESSAGE);
      }
    });
  }

  onLogin(): void {
    if (this.loading()) return;
    this.errorMessage.set('');
    this.loading.set(true);
    this.authService.login(this.email(), this.password()).subscribe({
      next: (response) => {
        this.tokenService.setSession(response);
        this.router.navigate(['/search']);
      },
      error: (err) => {
        this.loading.set(false);
        if (err.status === 403) {
          this.errorMessage.set(BANNED_MESSAGE);
        } else if (err.status === 401) {
          this.errorMessage.set('Email ou mot de passe incorrect.');
        } else {
          this.errorMessage.set('Une erreur est survenue. Réessaie plus tard.');
        }
      },
    });
  }
}
