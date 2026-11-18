import { Routes } from '@angular/router';
import { Auth } from './pages/auth/auth';
import { ForgotPassword } from './pages/forgot-password/forgot-password';
import { Home } from './pages/home/home';
import { Landing } from './pages/landing/landing';
import { ProfileComponent } from './pages/profile/profile';
import { Favorites } from './pages/favorites/favorites';
import { Backoffice } from './pages/backoffice/backoffice';
import { adminGuard } from './guards/admin-guard';
export const routes: Routes = [
  { path: '', component: Landing },
  { path: 'search', component: Home },
  // Old landing URL, kept so existing links still work.
  { path: 'home', redirectTo: '', pathMatch: 'full' },
  { path: 'auth', component: Auth },
  { path: 'forgot', component: ForgotPassword },
  { path: 'profile/:uid', component: ProfileComponent },
  { path: 'favorites', component: Favorites },
  { path: 'backoffice', component: Backoffice, canActivate: [adminGuard] },
];
