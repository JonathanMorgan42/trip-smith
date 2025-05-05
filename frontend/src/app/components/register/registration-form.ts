import {AbstractControl, UntypedFormBuilder, UntypedFormGroup, ValidationErrors, Validators} from "@angular/forms";

export class RegistrationForm {
  private static requirements = {
    USERNAME_MIN_LENGTH: 3,
    USERNAME_MAX_LENGTH: 20,
    PASSWORD_MIN_LENGTH: 8,
    PASSWORD_MAX_LENGTH: 128,
    EMAIL_MAX_LENGTH: 64,
    USERNAME_PATTERN: /^[a-z]([_-]?[a-zA-Z0-9]+)*$/,
    PASSWORD_PATTERN: /^[a-zA-Z0-9!@#$%^&*()_+\-=\[\]{}|;:,.<>? "']*$/,
    EMAIL_PATTERN: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
    PASSWORD_STRENGTH: {
      noUppercase: /[A-Z]/,
      noLowercase: /[a-z]/,
      noNumeric: /[0-9]/,
      noSpecial: /[^a-zA-Z0-9]/
    }
  }

  private static validationMessages = {
    username: {
      required: 'Username is required',
      minlength: `'Username must be at least ${this.requirements.USERNAME_MIN_LENGTH} characters long'`,
      maxlength: `Username cannot be more than ${this.requirements.USERNAME_MAX_LENGTH} characters long`,
      pattern: 'Please enter a valid username'
    },
    email: {
      required: 'Email is required',
      maxlength: `Email cannot be more than ${this.requirements.EMAIL_MAX_LENGTH} characters long`,
      pattern: 'Please enter a valid email address'
    },
    password: {
      required: 'Password is required',
      minlength: `Password must be at least ${this.requirements.PASSWORD_MIN_LENGTH} characters long`,
      maxlength: `Password cannot be more than ${this.requirements.PASSWORD_MAX_LENGTH} characters long`,
      noUppercase: 'Password must contain at least one uppercase letter',
      noLowercase: 'Password must contain at least one lowercase letter',
      noNumeric: 'Password must contain at least one number',
      pattern: 'Please type in a valid password',
      noSpecial: 'Password must contain at least one special character'
    },
    confirmPassword: {
      required: 'Please confirm your password',
      passwordMismatch: 'Passwords do not match'
    }
  };

  static create(formBuilder: UntypedFormBuilder): UntypedFormGroup {
    return formBuilder.group({
      username: ['', [
        Validators.required,
        Validators.minLength(RegistrationForm.requirements.USERNAME_MIN_LENGTH),
        Validators.maxLength(RegistrationForm.requirements.USERNAME_MAX_LENGTH),
        Validators.pattern(RegistrationForm.requirements.USERNAME_PATTERN)
      ]],
      email: ['', [
        Validators.required,
        Validators.pattern(RegistrationForm.requirements.EMAIL_PATTERN),
        Validators.maxLength(RegistrationForm.requirements.EMAIL_MAX_LENGTH),
      ]],
      password: ['', [
        Validators.required,
        Validators.minLength(RegistrationForm.requirements.PASSWORD_MIN_LENGTH),
        Validators.maxLength(RegistrationForm.requirements.PASSWORD_MAX_LENGTH),
        Validators.pattern(RegistrationForm.requirements.PASSWORD_PATTERN),
        RegistrationForm.passwordStrengthValidator
      ]],
      confirmPassword: ['', [Validators.required]]
    }, {validators: RegistrationForm.passwordMatchValidator});
  }

  private static passwordStrengthValidator(control: AbstractControl): ValidationErrors | null {
    const password = control.value;

    if (!password) {
      return null;
    }

    const errors: ValidationErrors = {};

    for (const [key, pattern] of Object.entries(RegistrationForm.requirements.PASSWORD_STRENGTH)) {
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

    return password && confirmPassword && password.value !== confirmPassword.value ?
      { passwordMismatch: true } : null;
  }

  public static getErrorMessage(field: string, error: string): string {
    return RegistrationForm.validationMessages[field]?.[error] || 'Invalid value';
  }
}
