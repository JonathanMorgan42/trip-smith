import { Component, EventEmitter, inject, OnInit, Output } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { LoginRequest } from '../../../dtos/login-request';
import { AuthValidation } from '../auth.validation';
import { HttpStatusCode } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { UserService } from '../../../services/user.service';
import { ToastrService } from 'ngx-toastr';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';
import { CommonModule, Location } from '@angular/common';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss', '../style.scss'],
  standalone: false,
})
export class LoginComponent implements OnInit {
  loginForm: UntypedFormGroup;
  loginFailed = false;
  playShakeAnimation = false;

  constructor(
    private formBuilder: UntypedFormBuilder,
    private userService: UserService,
    private router: Router,
    private location: Location,
    private readonly errorHandler: HttpErrorHandler,
    readonly authValidation: AuthValidation,
  ) {
    this.loginForm = authValidation.createLogin(this.formBuilder);
  }

  ngOnInit() {}

  /**
   * Form validation will start after the method is called, additionally an AuthRequest will be sent
   */
  loginUser() {
    if (this.loginForm.valid) {
      const loginRequest: LoginRequest = new LoginRequest(
        this.loginForm.controls.email.value,
        this.loginForm.controls.password.value,
      );
      this.sendLoginRequest(loginRequest);
    } else {
      console.log('Invalid input');
    }
  }

  private sendLoginRequest(loginRequest: LoginRequest) {
    console.log('Try to authenticate user: ' + loginRequest.email);
    this.playShakeAnimation = false;
    this.userService.loginUser(loginRequest).subscribe({
      next: () => {
        console.log('Successfully logged in user: ' + loginRequest.email);
        this.router.navigate(['/'], { replaceUrl: true });
      },
      error: error => {
        if (error.status === HttpStatusCode.Unauthorized) {
          console.error('Could not log in due to invalid credentials');
          this.loginFailed = true;
          this.playShakeAnimation = true;
        } else {
          this.errorHandler.handleError('Login failed', error);
        }
      },
    });
  }

  get validEmail() {
    return !this.loginForm.get('email').touched || this.loginForm.get('email').valid;
  }

  get validPassword() {
    return !this.loginForm.get('password').touched || this.loginForm.get('password').valid;
  }

  forgotPassword() {
    alert("Then you should've remembered it.");
  }

  onRegister() {
    // quick fix: auth component should not be reloaded, since it resets animation
    this.location.go('/register');
  }
}
