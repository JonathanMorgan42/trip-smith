import { Component } from '@angular/core';
import { environment } from '../../../../../environments/environment';
import { Router } from '@angular/router';

@Component({
  selector: 'app-google-login',
  imports: [],
  templateUrl: './google-login.component.html',
  styleUrl: './google-login.component.scss'
})
export class GoogleLoginComponent {
  constructor(private router: Router) {
  }

  login() {
    window.location.href = environment.googleAuthUrl;
  }
}
