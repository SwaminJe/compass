import { Component } from '@angular/core';
import { Login } from '../../components/login/login';
import { Signup } from '../../components/signup/signup';

@Component({
  selector: 'app-auth',
  imports: [Login, Signup],
  templateUrl: './auth.html',
  styleUrl: './auth.css',
})
export class Auth {
  activeTab: 'login' | 'signup' = 'login';
}
