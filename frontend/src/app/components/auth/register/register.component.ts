import { Component, OnInit } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthFormModel } from '../../../shared/models/auth-form.model';
import { CommonModule } from '@angular/common';
import { RegistrationRequest } from '../../../dtos/registration-request';
import { RegisterService } from '../../../services/register.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrl: './register.component.scss',
  standalone: false,
})
export class RegisterComponent implements OnInit {
  registrationForm: UntypedFormGroup;
  submitted = false;
  private _serverErrors = {};

  constructor(
    private formBuilder: UntypedFormBuilder,
    private registerService: RegisterService,
    private router: Router,
  ) {
    this.registrationForm = AuthFormModel.createRegistration(this.formBuilder);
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
      const authRequest: RegistrationRequest = new RegistrationRequest(
        this.registrationForm.controls.username.value,
        this.registrationForm.controls.email.value,
        this.registrationForm.controls.password.value,
      );
      this.registerUser(authRequest);
    } else {
      console.log('Invalid input');
    }
  }

  private registerUser(registerRequest: RegistrationRequest) {
    console.log('Try to register user: ' + registerRequest.email);
    this.registerService.registerUser(registerRequest).subscribe({
      next: () => {
        console.log('Successfully registered user: ' + registerRequest.email);
      },
      error: error => {
        console.log('Could not log in due to:');
        console.log(error.error);
        this.serverErrors = JSON.parse(error.error);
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

    return AuthFormModel.getErrorMessage(field, error);
  }

  validInput(field: string) {
    if (field == 'confirmPassword' && this.registrationForm.errors?.['passwordMismatch']) {
      return false;
    }

    if (this.registrationForm.get(field).untouched) {
      return true;
    }

    let errors = this.registrationForm.get(field).errors;
    if (errors !== undefined && errors !== null && errors.length !== 0) {
      return false;
    }

    let serverErrors = this.serverErrors[field];
    if (serverErrors !== undefined && serverErrors !== null && serverErrors.length !== 0) {
      return false;
    }

    return true;
  }

  get passwordMismatch() {
    return this.registrationForm.errors?.['passwordMismatch'] === true;
  }

  protected readonly AuthFormModel = AuthFormModel;
}
