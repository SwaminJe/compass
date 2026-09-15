import { Routes } from '@angular/router';
import { Auth } from './pages/auth/auth';
import { Home } from './pages/home/home';
import { Landing } from './pages/landing/landing';
import { ProfileComponent } from './pages/profile/profile';
export const routes: Routes = [
  { path: '', component: Home },
  { path: 'home', component: Landing },
  { path: 'auth', component: Auth },
  { path: 'profile/:uid', component: ProfileComponent },
];
