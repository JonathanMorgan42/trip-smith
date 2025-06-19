import { Component, EventEmitter, Inject, Input, OnInit, Output } from '@angular/core';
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
import { DateRangeInputComponent } from '../../date-range-input/date-range-input.component';
import { MatMomentDateModule } from '@angular/material-moment-adapter';
import { MAT_DIALOG_DATA, MatDialogClose } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { TripValidator } from '../trip-validator';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-trip-update',
  imports: [
    FormsModule,
    NgIf,
    ReactiveFormsModule,
    DateRangeInputComponent,
    MatMomentDateModule,
    MatDialogClose,
    MatIcon,
    NgbTooltip,
  ],
  templateUrl: './trip-update.component.html',
  styleUrls: ['./trip-update.component.scss', '../style.scss'],
  standalone: true,
})
export class TripUpdateComponent implements OnInit {
  tripForm: FormGroup;
  isSubmitting = false;

  @Input() trip: TripDto;
  @Output() onNewTrip = new EventEmitter<TripDto>();

  constructor(
    @Inject(MAT_DIALOG_DATA) data: any,
    private fb: FormBuilder,
    private tripService: TripService,
    private route: ActivatedRoute,
    private toastr: ToastrService,
    private readonly errorHandler: HttpErrorHandler,
  ) {
    this.tripForm = this.fb.group(
      {
        name: ['', [Validators.required, Validators.minLength(TripValidator.NAME_MIN_LENGTH)]],
        startDate: ['', [Validators.required]],
        endDate: ['', [Validators.required]],
        owner: [''],
      },
      {},
    );

    this.trip = Object.assign({}, data.trip);
  }

  ngOnInit(): void {
    const input = this.trip.id;
    if (!input || isNaN(input)) {
      this.toastr.error('The id of the trip is malformed');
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
      },
    });
  }

  onSubmit(): void {
    if (this.tripForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;

      this.trip.name = this.tripForm.get('name')?.value;

      this.tripService.updateTrip(this.trip).subscribe({
        next: response => {
          this.onNewTrip.emit(response);
          this.toastr.success('Trip was updated successfully');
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

  get nameErrorMessage(): string | null {
    const nameControl = this.tripForm.get('name');
    if (!nameControl?.touched) {
      return null;
    }
    let err = nameControl.errors ? Object.keys(nameControl.errors)[0] : null;
    if (err === null) {
      return null;
    }

    return TripValidator.getErrorMessage('name', err);
  }

  get dateErrorMessage(): string | null {
    const start = new Date(this.trip.startDate);
    const end = new Date(this.trip.endDate);
    if (!start || !end) {
      if (!!start || !!end) {
        return 'Dates required';
      } else {
        return null;
      }
    }

    return TripValidator.getDateErrorMessage(start, end);
  }

  get validForm(): boolean {
    return (
      !!this.trip.startDate &&
      !!this.trip.endDate &&
      this.tripForm.valid &&
      !this.isSubmitting &&
      this.nameErrorMessage === null &&
      this.dateErrorMessage === null
    );
  }

  protected readonly TripValidator = TripValidator;
}
