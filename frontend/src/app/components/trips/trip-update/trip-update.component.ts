import { Component, OnInit } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { TripService } from '../../../services/tripService';
import { TripDto } from '../../../dtos/TripDto';

@Component({
  selector: 'app-trip-update',
  imports: [FormsModule, NgIf, ReactiveFormsModule],
  templateUrl: './trip-update.component.html',
  styleUrl: './trip-update.component.scss',
})
export class TripUpdateComponent implements OnInit {
  tripForm: FormGroup;
  trip: TripDto;
  isSubmitting = false;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  constructor(
    private fb: FormBuilder,
    private tripService: TripService,
    private router: Router,
    private route: ActivatedRoute,
  ) {
    this.tripForm = this.fb.group(
      {
        name: ['', [Validators.required, Validators.minLength(3)]],
        startDate: ['', [Validators.required]],
        endDate: ['', [Validators.required]],
        owner: [''],
      },
      { validators: this.dateDifferenceValidator },
    );
  }

  ngOnInit(): void {
    const input = Number(this.route.snapshot.paramMap.get('id'));
    if (!input) {
      //TODO: Reroute to list trip page, with banner
      this.router.navigate(['/trips/list']);
    }

    this.tripService.getTripById(input).subscribe({
      next: trip => {
        this.tripForm.patchValue({
          name: trip.name,
          startDate: trip.startDate,
          endDate: trip.endDate,
          owner: trip.ownerName,
        });
        this.tripForm.get('owner')?.disable();
        this.trip = trip;
      },
      error: err => {
        console.log(`error: ${err}`);
        this.router.navigate(['/trips/list']);
      }, //TODO: Reroute to list trip page, with banner
    });
  }

  private dateDifferenceValidator(group: FormGroup): { [key: string]: any } | null {
    const start = group.get('startDate')?.value;
    const end = group.get('endDate')?.value;

    if (start && end && new Date(end) <= new Date(start)) {
      return { dateInvalid: true };
    }
    return null;
  }

  onSubmit(): void {
    if (this.tripForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;
      this.errorMessage = null;
      this.successMessage = null;

      this.trip.name = this.tripForm.get('name')?.value;
      this.trip.startDate = this.tripForm.get('startDate')?.value;
      this.trip.endDate = this.tripForm.get('endDate')?.value;

      this.tripService.updateTrip(this.trip).subscribe({
        next: response => {
          this.router.navigate(['/trips/list']);
        },
        error: error => {
          this.errorMessage = error;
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
