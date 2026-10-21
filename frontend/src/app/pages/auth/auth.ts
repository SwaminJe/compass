import { Component } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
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

  constructor(route: ActivatedRoute) {
    if (route.snapshot.queryParamMap.get('tab') === 'signup') {
      this.activeTab = 'signup';
    }
  }
}
