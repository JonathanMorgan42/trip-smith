import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ToastrService } from 'ngx-toastr';
import {
  FormBuilder,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { TripService } from '../../../services/trip.service';
import { TripDto } from '../../../dtos/TripDto';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';

@Component({
  selector: 'app-trip-update',
  imports: [FormsModule, NgIf, ReactiveFormsModule],
  templateUrl: './trip-update.component.html',
  styleUrl: './trip-update.component.scss',
  standalone: true,
})
export class TripUpdateComponent implements OnInit {
  tripForm: FormGroup;
  trip: TripDto;
  isSubmitting = false;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  returnPath: string = '/trips/list';
  @Input() loadedFromDetails: boolean = false;
  @Output() updateTrip = new EventEmitter();
  @Output() close = new EventEmitter();

  constructor(
    private fb: FormBuilder,
    private tripService: TripService,
    private router: Router,
    private route: ActivatedRoute,
    private toastr: ToastrService,
    private readonly errorHandler: HttpErrorHandler,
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
    if (!input || isNaN(input)) {
      this.toastr.error('The id of the trip is malformed');
      this.redirectTo();
      return;
    }

    this.tripService.getTripById(input).subscribe({
      next: trip => {
        this.tripForm.patchValue({
          name: trip.name,
          startDate: trip.startDate,
          endDate: trip.endDate,
          owner: trip.owner.name,
        });
        this.tripForm.get('owner')?.disable();
        this.trip = trip;
      },
      error: err => {
        this.errorHandler.handleError('Loading trip failed', err);
        this.redirectTo();
      },
    });
  }

  private dateDifferenceValidator(group: FormGroup): { [key: string]: any } | null {
    const start = group.get('startDate')?.value;
    const end = group.get('endDate')?.value;

    if (start && end && new Date(end) < new Date(start)) {
      return { dateInvalid: true };
    }

    const startDate = new Date(start);
    const startTrimmed = new Date(
      startDate.getFullYear(),
      startDate.getMonth(),
      startDate.getDate(),
    );
    const nowDate = new Date(Date.now());
    const nowTrimmed = new Date(nowDate.getFullYear(), nowDate.getMonth(), nowDate.getDate());

    if (startTrimmed < nowTrimmed) {
      return { startInPast: true };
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
          this.toastr.info('Trip was updated successfully');
          this.redirectTo();
        },
        error: error => {
          this.errorHandler.handleError('Trip update failed', error);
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

  private redirectTo() {
    if (!this.loadedFromDetails) {
      this.router.navigate([this.returnPath]);
    } else {
      this.updateTrip.emit();
    }
  }
}
