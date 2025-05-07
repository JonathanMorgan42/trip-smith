import {
  AbstractControl,
  UntypedFormBuilder,
  UntypedFormGroup,
  ValidationErrors,
  Validators,
} from '@angular/forms';

export class AuthFormModel {
  private static requirements = {
    USERNAME_MIN_LENGTH: 3,
    USERNAME_MAX_LENGTH: 20,
    USERNAME_PATTERN: /^[a-z]([_-]?[a-zA-Z0-9]+)*$/,
    EMAIL_MAX_LENGTH: 64,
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

  private static validationMessages = {
    username: {
      required: 'Username is required',
      minlength: `Username must be at least ${this.requirements.USERNAME_MIN_LENGTH} characters long`,
      maxlength: `Username cannot be more than ${this.requirements.USERNAME_MAX_LENGTH} characters long`,
      pattern: 'Please enter a valid username',
    },
    email: {
      required: 'Email is required',
      maxlength: `Email cannot be more than ${this.requirements.EMAIL_MAX_LENGTH} characters long`,
      pattern: 'Please enter a valid email address',
    },
    password: {
      required: 'Password is required',
      minlength: `Password must be at least ${this.requirements.PASSWORD_MIN_LENGTH} characters long`,
      maxlength: `Password cannot be more than ${this.requirements.PASSWORD_MAX_LENGTH} characters long`,
      noUppercase: 'Password must contain at least one uppercase letter',
      noLowercase: 'Password must contain at least one lowercase letter',
      noNumeric: 'Password must contain at least one number',
      pattern: 'Please type in a valid password',
      noSpecial: 'Password must contain at least one special character',
    },
    confirmPassword: {
      required: 'Please confirm your password',
      passwordMismatch: 'Passwords do not match',
    },
  };

  static createRegistration(formBuilder: UntypedFormBuilder): UntypedFormGroup {
    return formBuilder.group(
      {
        username: [
          '',
          [
            Validators.required,
            Validators.minLength(AuthFormModel.requirements.USERNAME_MIN_LENGTH),
            Validators.maxLength(AuthFormModel.requirements.USERNAME_MAX_LENGTH),
            Validators.pattern(AuthFormModel.requirements.USERNAME_PATTERN),
          ],
        ],
        email: [
          '',
          [
            Validators.required,
            Validators.pattern(AuthFormModel.requirements.EMAIL_PATTERN),
            Validators.maxLength(AuthFormModel.requirements.EMAIL_MAX_LENGTH),
          ],
        ],
        password: [
          '',
          [
            Validators.required,
            Validators.minLength(AuthFormModel.requirements.PASSWORD_MIN_LENGTH),
            Validators.maxLength(AuthFormModel.requirements.PASSWORD_MAX_LENGTH),
            Validators.pattern(AuthFormModel.requirements.PASSWORD_PATTERN),
            AuthFormModel.passwordStrengthValidator,
          ],
        ],
        confirmPassword: ['', [Validators.required]],
      },
      { validators: AuthFormModel.passwordMatchValidator },
    );
  }

  static createLogin(formBuilder: UntypedFormBuilder): UntypedFormGroup {
    return formBuilder.group({
      email: [
        '',
        [
          Validators.required,
          Validators.pattern(AuthFormModel.requirements.EMAIL_PATTERN),
          Validators.maxLength(AuthFormModel.requirements.EMAIL_MAX_LENGTH),
        ],
      ],
      password: ['', [Validators.required]],
    });
  }

  private static passwordStrengthValidator(control: AbstractControl): ValidationErrors | null {
    const password = control.value;

    if (!password) {
      return null;
    }

    const errors: ValidationErrors = {};

    for (const [key, pattern] of Object.entries(AuthFormModel.requirements.PASSWORD_STRENGTH)) {
      if (!pattern.test(password)) {
        errors[key] = true;
      }
    }

    return Object.keys(errors).length ? errors : null;
  }

  private static passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
    const password = control.get('password');
    const confirmPassword = control.get('confirmPassword');

    if (password?.pristine || confirmPassword?.pristine) {
      return null;
    }

    return password && confirmPassword && password.value !== confirmPassword.value
      ? { passwordMismatch: true }
      : null;
  }

  public static getErrorMessage(field: string, error: string): string {
    return AuthFormModel.validationMessages[field]?.[error] || 'Invalid value';
  }

  public static get emailMaxLength() {
    return AuthFormModel.requirements.EMAIL_MAX_LENGTH;
  }

  public static get usernameMaxLength() {
    return AuthFormModel.requirements.USERNAME_MAX_LENGTH;
  }

  public static get passwordMaxLength() {
    return AuthFormModel.requirements.PASSWORD_MAX_LENGTH;
  }
}
