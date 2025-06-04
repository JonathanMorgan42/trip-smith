import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { Location } from '@angular/common';

@Component({
  selector: 'app-auth',
  standalone: false,
  templateUrl: './auth.component.html',
  styleUrl: './auth.component.scss',
})
export class AuthComponent {
  private isLogin_: boolean;
  private isRegister_: boolean;

  constructor(
    private router: Router,
    private location: Location,
  ) {
    this.setType(this.router.url);
    this.location.onUrlChange(url => this.setType(url));
  }

  private setType(url: string) {
    this.isLogin = url.endsWith('/login');
    this.isRegister = url.endsWith('/register');
  }

  get isLogin() {
    return this.isLogin_;
  }

  set isLogin(value: boolean) {
    this.isLogin_ = value;
  }

  get isRegister() {
    return this.isRegister_;
  }

  set isRegister(value: boolean) {
    this.isRegister_ = value;
  }
}
