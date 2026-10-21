import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../../services/auth';
import { TokenService } from '../../services/token';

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
  ) {}

  onLogin(): void {
    if (this.loading()) return;
    this.errorMessage.set('');
    this.loading.set(true);
    this.authService.login(this.email(), this.password()).subscribe({
      next: (response) => {
        this.tokenService.setToken(response.token);
        this.tokenService.setRefreshToken(response.refreshToken);
        this.tokenService.setUid(response.uid);
        this.router.navigate(['/']);
      },
      error: (err) => {
        this.loading.set(false);
        if (err.status === 401) {
          this.errorMessage.set('Email ou mot de passe incorrect.');
        } else {
          this.errorMessage.set('Une erreur est survenue. Réessaie plus tard.');
        }
      },
    });
  }
}
