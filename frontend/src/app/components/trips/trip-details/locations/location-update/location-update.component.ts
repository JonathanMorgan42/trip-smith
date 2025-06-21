import { Component, EventEmitter, Inject, Input, OnInit, Output } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { LocationService } from '../../../../../services/location.service';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { HttpErrorHandler } from '../../../../../shared/http-error-handler.service';
import { TripDto } from '../../../../../dtos/TripDto';
import { DateRangeInputComponent } from '../../../../date-range-input/date-range-input.component';
import { MAT_DIALOG_DATA, MatDialogClose } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { TripValidator } from '../../../trip-validator';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap';
import { DateFormat } from '../../../../../shared/format-date';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-location-update',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    DateRangeInputComponent,
    MatDialogClose,
    MatIcon,
    NgbTooltip,
    NgIf,
  ],
  templateUrl: './location-update.component.html',
  styleUrls: ['./location-update.component.scss', '../../../style.scss'],
})
export class LocationUpdateComponent implements OnInit {
  startDate: Date;
  endDate: Date;
  title: string;
  startDateRange: boolean;

  locationForm: FormGroup;
  location: LocationDto;
  isSubmitting = false;
  @Input() includeName = false;
  @Input() trip: TripDto;
  @Output() onUpdate = new EventEmitter<LocationDto>();

  position = { x: 200, y: 200 };

  constructor(
    @Inject(MAT_DIALOG_DATA) data: any,
    private fb: FormBuilder,
    private locationService: LocationService,
    private toastr: ToastrService,
    private readonly errorHandler: HttpErrorHandler,
  ) {
    this.startDate = data.location.startDate;
    this.endDate = data.location.endDate;
    this.location = data.location;
    this.trip = data.trip;
    this.title = data.title;
    this.startDateRange = this.startDate != this.endDate;

    this.includeName = !!data.includeName;
    this.locationForm = this.fb.group(
      {
        ...(this.includeName
          ? { name: [this.location.locationName || '', [Validators.required]] }
          : {}),
        startDate: ['', []],
        endDate: ['', []],
      },
      {},
    );
  }

  ngOnInit() {}

  onSubmit() {
    if (this.validForm && !this.isSubmitting) {
      this.isSubmitting = true;

      if (this.includeName) {
        this.location.locationName = this.locationForm.get('name')?.value;
      }

      this.location.startDate = DateFormat.formatYYYYMMDD(this.startDate);
      this.location.endDate = DateFormat.formatYYYYMMDD(this.endDate);

      this.locationService.updateLocation(this.location.id, this.location).subscribe({
        next: response => {
          this.toastr.success('Location was updated successfully');
          this.onUpdate.emit();
        },
        error: error => {
          this.errorHandler.handleError('Location update failed', error);
          this.isSubmitting = false;
        },
      });
    }
  }

  get dateErrorMessage(): string | null {
    let start = new Date(this.startDate);
    let end = new Date(this.endDate);

    let validator = TripValidator.getDateErrorMessage(start, end);
    if (validator !== null) {
      return validator;
    }

    if (start < new Date(this.trip.startDate)) {
      return "Start date cannot be before trip's start date";
    } else if (end > new Date(this.trip.endDate)) {
      return "End date cannot be after trip's end date";
    }

    return null;
  }

  get dateWarningMessage(): string | null {
    let start = new Date(this.startDate);
    let end = new Date(this.endDate);

    if (this.location.children && this.location.children.length > 0) {
      let min = this.location.children
        .map(child => this.getEarliestDate(child))
        .reduce((a, b) => (a < b ? a : b));

      if (min < start) {
        return "Warning: This location contains a location which start date is before this location's start date.";
      }

      let max = this.location.children
        .map(child => this.getLatestDate(child))
        .reduce((a, b) => (a > b ? a : b));

      if (max > end) {
        return "Warning: This location contains a location which end date is after this location's start date.";
      }
    }

    return null;
  }

  private getEarliestDate(location: LocationDto): Date {
    if (!location.children) {
      return new Date(location.startDate);
    }

    return location.children
      .map(child => this.getEarliestDate(child))
      .reduce((a, b) => (a < b ? a : b), new Date(location.startDate));
  }

  private getLatestDate(location: LocationDto): Date {
    if (!location.children) {
      return new Date(location.endDate);
    }

    return location.children
      .map(child => this.getLatestDate(child))
      .reduce((a, b) => (a > b ? a : b), new Date(location.endDate));
  }

  get validForm(): boolean {
    return (
      !!this.startDate &&
      !!this.endDate &&
      this.locationForm.valid &&
      !this.isSubmitting &&
      this.dateErrorMessage === null
    );
  }
}
