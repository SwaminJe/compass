import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../../services/auth';
import { TokenService } from '../../services/token';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './signup.html',
  styleUrl: './signup.css',
})
export class Signup {
  name = signal('');
  email = signal('');
  password = signal('');
  confirmPassword = signal('');
  errorMessage = signal('');
  loading = signal(false);

  constructor(
    private authService: Auth,
    private tokenService: TokenService,
    private router: Router,
  ) {}

  onSignup(): void {
    if (this.loading()) return;
    this.errorMessage.set('');
    if (this.password() !== this.confirmPassword()) {
      this.errorMessage.set('Les mots de passe ne correspondent pas.');
      return;
    }
    this.loading.set(true);
    this.authService.register(this.name(), this.email(), this.password()).subscribe({
      next: () => {
        this.authService.login(this.email(), this.password()).subscribe({
          next: (response) => {
            this.tokenService.setToken(response.token);
            this.tokenService.setRefreshToken(response.refreshToken);
            this.tokenService.setUid(response.uid);
            this.router.navigate(['/']);
          },
          error: () => {
            this.loading.set(false);
            this.errorMessage.set('Compte créé. Connecte-toi.');
          },
        });
      },
      error: (err) => {
        this.loading.set(false);
        if (err.status === 400) {
          this.errorMessage.set(
            'Email déjà utilisé ou mot de passe trop court (6 caractères min).',
          );
        } else {
          this.errorMessage.set('Une erreur est survenue. Réessaie plus tard.');
        }
      },
    });
  }
}
