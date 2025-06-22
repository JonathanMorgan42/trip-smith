import { Component } from '@angular/core';
import { ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';
import { UserService } from '../../../services/user.service';
import { Router } from '@angular/router';
import { CommonModule, Location } from '@angular/common';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';
import { AuthValidation } from '../auth.validation';
import { UserPasswordResetRequestDto } from '../../../dtos/UserPasswordResetRequestDto';
import { NgbTooltipModule } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-forgot-password',
  imports: [CommonModule, ReactiveFormsModule, NgbTooltipModule],
  templateUrl: './forgot-password.component.html',
  styleUrls: ['./forgot-password.component.scss', '../style.scss'],
  standalone: true,
})
export class ForgotPasswordComponent {
  forgotPasswordForm: UntypedFormGroup;
  requestFailed = false;
  requestSent = false;
  requestSending = false;
  playShakeAnimation = false;

  constructor(
    private formBuilder: UntypedFormBuilder,
    private userService: UserService,
    private router: Router,
    private location: Location,
    private readonly errorHandler: HttpErrorHandler,
    readonly authValidation: AuthValidation,
  ) {
    this.forgotPasswordForm = authValidation.createForgotPassword(this.formBuilder);
  }

  sendResetRequest() {
    if (this.forgotPasswordForm.valid) {
      const resetRequest: UserPasswordResetRequestDto = {
        email: this.forgotPasswordForm.controls.email.value,
      };
      this.sendPasswordResetRequest(resetRequest);
    } else {
      console.log('Invalid input');
    }
  }

  private sendPasswordResetRequest(resetRequest: UserPasswordResetRequestDto) {
    console.log('Try to send password reset request for: ' + resetRequest.email);
    this.playShakeAnimation = false;
    this.requestSending = true;
    this.userService.requestPasswordReset(resetRequest).subscribe({
      next: () => {
        console.log('Successfully sent password reset request for: ' + resetRequest.email);
        this.requestSending = false;
        this.requestSent = true;
      },
      error: error => {
        this.requestSending = false;
        this.errorHandler.handleError('Password reset request failed', error);
      },
    });
  }

  get validEmail() {
    return (
      !this.forgotPasswordForm.get('email')?.touched || this.forgotPasswordForm.get('email')?.valid
    );
  }

  backToLogin() {
    this.location.go('/login');
  }

  tryAgain() {
    this.requestSent = false;
    this.requestFailed = false;
    this.forgotPasswordForm.reset();
  }
}
