import {Component, OnInit} from '@angular/core';
import {
  UntypedFormBuilder,
  UntypedFormGroup,
  ReactiveFormsModule
} from "@angular/forms";
import {Router} from "@angular/router";
import {AuthFormModel} from "../../shared/models/auth-form.model";
import {CommonModule} from "@angular/common";
import {RegistrationRequest} from "../../dtos/registration-request";
import {RegisterService} from "../../services/register.service";

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrl: './register.component.scss',
  standalone: false
})
export class RegisterComponent implements OnInit {
  registrationForm: UntypedFormGroup;
  submitted = false;

  constructor(
    private formBuilder: UntypedFormBuilder,
    private registerService: RegisterService,
    private router: Router,
  ) {
    this.registrationForm = AuthFormModel.createRegistration(this.formBuilder);
  }

  ngOnInit(): void {

  }

  onSubmit() {
    this.submitted = true;
    if (this.registrationForm.valid) {
      const authRequest: RegistrationRequest = new RegistrationRequest(
        this.registrationForm.controls.username.value,
        this.registrationForm.controls.email.value,
        this.registrationForm.controls.password.value
      )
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
        console.log(error);
      },
    });
  }

  getErrorMessage(field: string) {
    let error = Object.entries(this.registrationForm.get(field).errors ?? {})
      .find(([k, v]) => v)?.[0];

    if (error === undefined) {
      if (field == 'confirmPassword' && this.registrationForm.errors?.['passwordMismatch']) {
        error = 'passwordMismatch'
      } else {
        return '';
      }
    }

    return AuthFormModel.getErrorMessage(field, error);
  }

  get passwordMismatch() {
    return this.registrationForm.errors?.['passwordMismatch'] === true;
  }
}
