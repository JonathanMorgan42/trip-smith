import { Component, OnInit } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';
import { AuthValidation } from '../auth.validation';
import { RegistrationRequest } from '../../../dtos/registration-request';
import { UserService } from '../../../services/user.service';
import { Router } from '@angular/router';
import { HttpStatusCode } from '@angular/common/http';
import { ToastrService } from 'ngx-toastr';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';
import { Location } from '@angular/common';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.scss', '../style.scss'],
  standalone: false,
})
export class RegisterComponent implements OnInit {
  registrationForm: UntypedFormGroup;
  submitted = false;
  private _serverErrors = {};

  constructor(
    private formBuilder: UntypedFormBuilder,
    private userService: UserService,
    private readonly router: Router,
    private location: Location,
    private toastr: ToastrService,
    private readonly errorHandler: HttpErrorHandler,
    readonly authValidation: AuthValidation,
  ) {
    this.registrationForm = authValidation.createRegistration(this.formBuilder);
  }

  get serverErrors(): any {
    return this._serverErrors;
  }

  set serverErrors(value: any) {
    this._serverErrors = value;
  }

  ngOnInit(): void {}

  onSubmit() {
    this.submitted = true;
    if (this.registrationForm.valid) {
      const authRequest: RegistrationRequest = {
        name: this.registrationForm.controls.name.value,
        email: this.registrationForm.controls.email.value,
        password: this.registrationForm.controls.password.value,
      };
      this.registerUser(authRequest);
    } else {
      console.log('Invalid input');
    }
  }

  private registerUser(registerRequest: RegistrationRequest) {
    console.log('Try to register user: ' + registerRequest.email);
    this.userService.registerUser(registerRequest).subscribe({
      next: () => {
        console.log('Successfully registered user: ' + registerRequest.email);
        this.router.navigate(['/'], { replaceUrl: true });
      },
      error: error => {
        console.error('Could not log in due to:');
        console.error(error);
        if ([HttpStatusCode.UnprocessableEntity, HttpStatusCode.Conflict].includes(error.status)) {
          this.serverErrors = error.error.detail;
        } else {
          this.errorHandler.handleError('Registration failed', error);
        }
      },
    });
  }

  getErrorMessage(field: string) {
    let error = Object.entries(this.registrationForm.get(field).errors ?? {}).find(
      ([k, v]) => v,
    )?.[0];

    if (error === undefined) {
      if (field == 'confirmPassword' && this.registrationForm.errors?.['passwordMismatch']) {
        error = 'passwordMismatch';
      } else if (this.serverErrors[field] !== undefined) {
        return this.serverErrors[field];
      } else {
        return '';
      }
    }

    return this.authValidation.getErrorMessage(field, error);
  }

  validInput(field: string) {
    if (field == 'confirmPassword' && this.registrationForm.errors?.['passwordMismatch']) {
      return false;
    }

    if (this.registrationForm.get(field).untouched) {
      return true;
    }

    let errors = this.registrationForm.get(field).errors;
    if (errors && errors.length !== 0) {
      return false;
    }

    let serverErrors = this.serverErrors[field];
    return !(serverErrors && serverErrors.length !== 0);
  }

  onLogin() {
    // quick fix: auth component should not be reloaded, since it resets animation
    this.location.go('/login');
  }
}
