import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { TripService } from '../../../services/trip.service';
import { TripCreateDto } from '../../../dtos/TripCreateDto';
import { ToastrService } from 'ngx-toastr';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';

@Component({
  selector: 'app-create-trips',
  templateUrl: './trip-create.component.html',
  styleUrl: './trip-create.component.scss',
  standalone: false,
})
export class TripCreateComponent implements OnInit {
  tripForm: FormGroup;
  isSubmitting = false;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  constructor(
    private fb: FormBuilder,
    private tripService: TripService,
    private router: Router,
    private toastr: ToastrService,
    private errorHandler: HttpErrorHandler,
  ) {
    this.tripForm = this.fb.group(
      {
        name: ['', [Validators.required, Validators.minLength(3)]],
        startDate: ['', [Validators.required]],
        endDate: ['', [Validators.required]],
      },
      { validators: this.dateDifferenceValidator },
    );
  }

  ngOnInit(): void {}

  private dateDifferenceValidator(group: FormGroup): { [key: string]: any } | null {
    const start = group.get('startDate')?.value;
    const end = group.get('endDate')?.value;

    if (start && end && new Date(end) < new Date(start)) {
      return { dateInvalid: true };
    }

    if (new Date(start) < new Date(Date.now())) {
      return { startInPast: true };
    }
    return null;
  }

  onSubmit(): void {
    if (this.tripForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;
      this.errorMessage = null;
      this.successMessage = null;

      const tripData: TripCreateDto = {
        name: this.tripForm.get('name')?.value,
        startDate: this.tripForm.get('startDate')?.value,
        endDate: this.tripForm.get('endDate')?.value,
      };

      this.tripService.createTrip(tripData).subscribe({
        next: response => {
          this.router.navigate(['/trips/list']);
        },
        error: error => {
          this.errorHandler.handleError('Trip creation failed', error);
          this.isSubmitting = false;
        },
      });
    } else {
      this.markFormGroupTouched(this.tripForm);
    }
  }

  private markFormGroupTouched(formGroup: FormGroup) {
    Object.values(formGroup.controls).forEach(control => {
      control.markAsTouched();
      if (control instanceof FormGroup) {
        this.markFormGroupTouched(control);
      }
    });
  }
}
