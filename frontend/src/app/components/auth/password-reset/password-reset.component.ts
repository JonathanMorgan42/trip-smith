import { Component, OnInit } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { UserService } from '../../../services/user.service';
import { UserPasswordResetDto } from '../../../dtos/UserPasswordResetDto';
import { AuthValidation } from '../auth.validation';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';
import { HttpStatusCode } from '@angular/common/http';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-password-reset',
  templateUrl: './password-reset.component.html',
  styleUrls: ['./password-reset.component.scss', '../style.scss'],
  standalone: false,
})
export class PasswordResetComponent implements OnInit {
  resetPasswordForm: UntypedFormGroup;
  token: string | null = null;
  resetFailed = false;
  playShakeAnimation = false;
  submitted = false;

  constructor(
    private formBuilder: UntypedFormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private userService: UserService,
    private readonly errorHandler: HttpErrorHandler,
    private toastr: ToastrService,
    readonly authValidation: AuthValidation,
  ) {
    this.resetPasswordForm = authValidation.createPasswordReset(this.formBuilder);
  }

  ngOnInit(): void {
    this.token = this.route.snapshot.queryParams['token'];

    if (!this.token) {
      console.error('No reset token provided');
      this.router.navigate(['/login']);
    }
  }

  /**
   * Form validation will start after the method is called, additionally a password reset request will be sent
   */
  resetPassword() {
    this.submitted = true;
    if (this.resetPasswordForm.valid && this.token) {
      const resetDto: UserPasswordResetDto = {
        token: this.token,
        password: this.resetPasswordForm.controls.password.value,
      };
      this.sendPasswordResetRequest(resetDto);
    } else {
      console.log('Invalid input');
    }
  }

  private sendPasswordResetRequest(resetDto: UserPasswordResetDto) {
    console.log('Try to reset password with token');
    this.playShakeAnimation = false;
    this.userService.resetPassword(resetDto).subscribe({
      next: () => {
        console.log('Successfully reset password');
        this.toastr.success(
          'Your password has been successfully reset. You can now log in with your new password.',
          'Password Reset Successful!',
        );
        setTimeout(() => {
          this.router.navigate(['/login'], { replaceUrl: true });
        }, 0);
      },
      error: error => {
        if (
          error.status === HttpStatusCode.BadRequest ||
          error.status === HttpStatusCode.NotFound
        ) {
          console.error('Could not reset password due to invalid or expired token');
          this.resetFailed = true;
          this.playShakeAnimation = true;
        } else {
          this.errorHandler.handleError('Password reset failed', error);
        }
      },
    });
  }

  getErrorMessage(field: string) {
    let error = Object.entries(this.resetPasswordForm.get(field)?.errors ?? {}).find(
      ([k, v]) => v,
    )?.[0];

    if (error === undefined) {
      if (field == 'confirmPassword' && this.resetPasswordForm.errors?.['passwordMismatch']) {
        error = 'passwordMismatch';
      } else {
        return '';
      }
    }

    return this.authValidation.getErrorMessage(field, error);
  }

  validInput(field: string) {
    if (field == 'confirmPassword' && this.resetPasswordForm.errors?.['passwordMismatch']) {
      return false;
    }

    if (this.resetPasswordForm.get(field)?.untouched) {
      return true;
    }

    let errors = this.resetPasswordForm.get(field)?.errors;
    if (errors && Object.keys(errors).length !== 0) {
      return false;
    }

    return true;
  }

  backToLogin() {
    this.router.navigate(['/login']);
  }
}
