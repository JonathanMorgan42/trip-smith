import {
  AbstractControl,
  UntypedFormBuilder,
  UntypedFormGroup,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AuthValidation {
  private readonly requirements = {
    NAME_MIN_LENGTH: 2,
    NAME_MAX_LENGTH: 128,
    NAME_PATTERN: /^[A-Za-zÀ-ÖØ-öø-ÿ]+((\. |[ '.-])[A-Za-zÀ-ÖØ-öø-ÿ]+)*$/,
    EMAIL_MAX_LENGTH: 128,
    EMAIL_PATTERN: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
    PASSWORD_MIN_LENGTH: 8,
    PASSWORD_MAX_LENGTH: 128,
    PASSWORD_PATTERN: /^[a-zA-Z0-9!@#$%^&*()_+\-=\[\]{}|;:,.<>? "']*$/,
    PASSWORD_STRENGTH: {
      noUppercase: /[A-Z]/,
      noLowercase: /[a-z]/,
      noNumeric: /[0-9]/,
      noSpecial: /[^a-zA-Z0-9]/,
    },
  };

  private readonly validationMessages = {
    name: {
      required: 'Name is required',
      minlength: `Name must be at least ${this.requirements.NAME_MIN_LENGTH} characters long`,
      maxlength: `Name cannot be more than ${this.requirements.NAME_MAX_LENGTH} characters long`,
      pattern: 'Please enter a valid Name',
    },
    email: {
      required: 'Email is required',
      maxlength: `Email cannot be more than ${this.requirements.EMAIL_MAX_LENGTH} characters long`,
      pattern: 'Please enter a valid email address',
      exists: 'Email already exists',
    },
    password: {
      required: 'Password is required',
      minlength: `Password must be at least ${this.requirements.PASSWORD_MIN_LENGTH} characters long`,
      maxlength: `Password cannot be more than ${this.requirements.PASSWORD_MAX_LENGTH} characters long`,
      noUppercase: `Password must contain at least one uppercase letter.`,
      noLowercase: `Password must contain at least one lowercase letter.`,
      noNumeric: `Password must contain at least one numeric character.`,
      pattern: 'Please type in a valid password',
      noSpecial: `Password must contain at least one special character.`,
    },
    confirmPassword: {
      required: 'Please confirm your password',
      passwordMismatch: 'Passwords do not match',
    },
  };

  public createRegistration(formBuilder: UntypedFormBuilder): UntypedFormGroup {
    return formBuilder.group(
      {
        name: [
          '',
          [
            Validators.required,
            Validators.minLength(this.requirements.NAME_MIN_LENGTH),
            Validators.maxLength(this.requirements.NAME_MAX_LENGTH),
            Validators.pattern(this.requirements.NAME_PATTERN),
          ],
        ],
        email: [
          '',
          [
            Validators.required,
            Validators.pattern(this.requirements.EMAIL_PATTERN),
            Validators.maxLength(this.requirements.EMAIL_MAX_LENGTH),
          ],
        ],
        password: [
          '',
          [
            a => {
              console.log('a', a);
              return Validators.required(a);
            },
            Validators.minLength(this.requirements.PASSWORD_MIN_LENGTH),
            Validators.maxLength(this.requirements.PASSWORD_MAX_LENGTH),
            Validators.pattern(this.requirements.PASSWORD_PATTERN),
            (control: AbstractControl) => this.passwordStrengthValidator(control),
          ],
        ],
        confirmPassword: ['', [Validators.required]],
      },
      { validators: (control: AbstractControl) => this.passwordMatchValidator(control) },
    );
  }

  public createLogin(formBuilder: UntypedFormBuilder): UntypedFormGroup {
    return formBuilder.group({
      email: [
        '',
        [
          Validators.required,
          Validators.pattern(this.requirements.EMAIL_PATTERN),
          Validators.maxLength(this.requirements.EMAIL_MAX_LENGTH),
        ],
      ],
      password: ['', [Validators.required]],
    });
  }

  public createForgotPassword(formBuilder: UntypedFormBuilder): UntypedFormGroup {
    return formBuilder.group({
      email: [
        '',
        [
          Validators.required,
          Validators.pattern(this.requirements.EMAIL_PATTERN),
          Validators.maxLength(this.requirements.EMAIL_MAX_LENGTH),
        ],
      ],
    });
  }

  public createPasswordReset(formBuilder: UntypedFormBuilder): UntypedFormGroup {
    return formBuilder.group(
      {
        password: [
          '',
          [
            Validators.required,
            Validators.minLength(this.requirements.PASSWORD_MIN_LENGTH),
            Validators.maxLength(this.requirements.PASSWORD_MAX_LENGTH),
            Validators.pattern(this.requirements.PASSWORD_PATTERN),
            (control: AbstractControl) => this.passwordStrengthValidator(control),
          ],
        ],
        confirmPassword: ['', [Validators.required]],
      },
      { validators: (control: AbstractControl) => this.passwordMatchValidator(control) },
    );
  }

  private passwordStrengthValidator(control: AbstractControl): ValidationErrors | null {
    const password = control.value;

    if (!password) {
      return null;
    }

    const errors: ValidationErrors = {};

    for (const [key, pattern] of Object.entries(this.requirements.PASSWORD_STRENGTH)) {
      if (!pattern.test(password)) {
        errors[key] = true;
      }
    }

    return Object.keys(errors).length ? errors : null;
  }

  private passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
    const password = control.get('password');
    const confirmPassword = control.get('confirmPassword');

    if (password?.pristine || confirmPassword?.pristine) {
      return null;
    }

    return password && confirmPassword && password.value !== confirmPassword.value
      ? { passwordMismatch: true }
      : null;
  }

  public getErrorMessage(field: string, error: string): string {
    return this.validationMessages[field]?.[error] || 'Invalid value';
  }

  public get emailMaxLength() {
    return this.requirements.EMAIL_MAX_LENGTH;
  }

  public get nameMaxLength() {
    return this.requirements.NAME_MAX_LENGTH;
  }

  public get passwordMaxLength() {
    return this.requirements.PASSWORD_MAX_LENGTH;
  }
}
