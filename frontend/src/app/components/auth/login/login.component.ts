import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthRequest } from '../../../dtos/auth-request';
import { AuthFormModel } from '../../../shared/models/auth-form.model';
import { HttpStatusCode } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { UserService } from '../../../services/user.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss'],
  standalone: false,
})
export class LoginComponent implements OnInit {
  loginForm: UntypedFormGroup;
  loginFailed = false;
  errorMessage: string | null = null;
  @Output() onRegister = new EventEmitter<void>();

  constructor(
    private formBuilder: UntypedFormBuilder,
    private userService: UserService,
    private router: Router,
  ) {
    this.loginForm = AuthFormModel.createLogin(this.formBuilder);
  }

  ngOnInit() {}

  /**
   * Form validation will start after the method is called, additionally an AuthRequest will be sent
   */
  loginUser() {
    if (this.loginForm.valid) {
      this.errorMessage = null;
      const authRequest: AuthRequest = new AuthRequest(
        this.loginForm.controls.email.value,
        this.loginForm.controls.password.value,
      );
      this.authenticateUser(authRequest);
    } else {
      console.log('Invalid input');
    }
  }

  /**
   * Send authentication data to the authService. If the authentication was successfully, the user will be forwarded to the message page
   *
   * @param authRequest authentication data from the user login form
   */
  authenticateUser(authRequest: AuthRequest) {
    console.log('Try to authenticate user: ' + authRequest.email);
    this.userService.loginUser(authRequest).subscribe({
      next: () => {
        console.log('Successfully logged in user: ' + authRequest.email);
        this.router.navigate(['/'], { replaceUrl: true });
      },
      error: error => {
        console.log('Could not log in due to:');
        console.log(error);

        if (error.status === HttpStatusCode.Unauthorized) {
          this.loginFailed = true;
        } else {
          if (typeof error.error === 'object') {
            this.errorMessage = error.error.error;
          } else {
            this.errorMessage = error.error;
          }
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

  loginWithGoogle(): void {
    window.location.href = environment.googleAuthUrl;
  }

  protected readonly AuthFormModel = AuthFormModel;
}
