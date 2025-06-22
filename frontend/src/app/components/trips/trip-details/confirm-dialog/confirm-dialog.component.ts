// src/app/components/trips/trip-details/confirm-dialog/confirm-dialog.component.ts
import { Component, EventEmitter, Input, OnInit, Optional, Output } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { NgbActiveModal, NgbTooltip } from '@ng-bootstrap/ng-bootstrap';
import { TripDto } from '../../../../dtos/TripDto';
import { MatIcon } from '@angular/material/icon';

export interface ConfirmDialogOutput {
  startDate: Date;
  endDate: Date;
}

@Component({
  selector: 'app-confirm-dialog',
  templateUrl: './confirm-dialog.component.html',
  styleUrls: ['./confirm-dialog.component.scss', '../../style.scss'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, NgbTooltip, MatIcon],
})
export class ConfirmDialogComponent implements OnInit {
  @Input() placeName: string = '';
  @Input() trip: TripDto;

  @Output() confirmed = new EventEmitter<ConfirmDialogOutput>();
  @Output() cancelled = new EventEmitter<void>();

  locationForm: FormGroup;
  isRangeMode: boolean = false;
  minDate: Date = new Date(new Date().setHours(0, 0, 0, 0));

  constructor(
    private fb: FormBuilder,
    @Optional() public activeModal?: NgbActiveModal,
  ) {
    this.locationForm = this.fb.group(
      {
        startDate: [
          '',
          [
            Validators.required,
            this.startDateNotInPastValidator.bind(this),
            this.locationToTripStartDateValidator.bind(this),
          ],
        ],
        endDate: [''],
      },
      { validators: this.dateRangeValidator.bind(this) },
    );
  }

  ngOnInit(): void {
    this.updateEndDateValidators();
  }

  private updateEndDateValidators(): void {
    const endDateControl = this.locationForm.get('endDate');
    if (this.isRangeMode) {
      endDateControl?.setValidators([
        Validators.required,
        this.locationToTripEndDateValidator.bind(this),
      ]);
    } else {
      endDateControl?.clearValidators();
    }
    endDateControl?.updateValueAndValidity();
  }

  onConfirm(): void {
    this.locationForm.markAllAsTouched();
    if (this.locationForm.valid) {
      const startDateValue = this.locationForm.value.startDate;
      let endDateValue = this.locationForm.value.endDate;

      if (!this.isRangeMode || !endDateValue) {
        endDateValue = startDateValue;
      }

      const result: ConfirmDialogOutput = {
        startDate: new Date(startDateValue),
        endDate: new Date(endDateValue),
      };

      if (this.activeModal) {
        this.activeModal.close(result);
      } else {
        this.confirmed.emit(result);
      }
    } else {
      console.log('ConfirmDialog Form Invalid:', this.locationForm.errors, this.locationForm.value);
    }
  }

  onCancel(): void {
    if (this.activeModal) {
      this.activeModal.dismiss('cancel');
    } else {
      this.cancelled.emit();
    }
  }

  isInvalid(controlName: string, errorName: string): boolean {
    const control = this.locationForm.get(controlName);
    return !!(control && control.hasError(errorName) && (control.dirty || control.touched));
  }

  get startDateErrorMessage(): string | null {
    if (this.isInvalid('startDate', 'required')) {
      return 'Date is required';
    } else if (this.isInvalid('startDate', 'startInPast')) {
      return 'Date must be in the future';
    } else if (this.isInvalid('startDate', 'startOutOfTripBounds')) {
      return 'Date must be within the trip';
    } else if (this.isInvalid('startDate', 'dateInvalid')) {
      return 'Date is invalid';
    }

    return null;
  }

  get endDateErrorMessage(): string | null {
    if (this.isInvalid('endDate', 'required')) {
      return 'Date is required';
    } else if (this.isInvalid('endDate', 'endOutOfTripBounds')) {
      return 'Date must be within the trip';
    } else if (
      this.isFormGroupError('dateRangeInvalid') &&
      this.locationForm.get('endDate')?.touched
    ) {
      return 'End date must be on or after start date';
    } else if (this.isInvalid('endDate', 'dateInvalid')) {
      return 'Date is invalid';
    }

    return null;
  }

  isFormGroupError(errorName: string): boolean {
    return !!(this.locationForm.hasError(errorName) && this.locationForm.touched);
  }

  onStartDateChange(): void {
    this.locationForm.get('endDate')?.updateValueAndValidity();
    this.locationForm.updateValueAndValidity();
  }

  toggleDateMode(): void {
    this.isRangeMode = !this.isRangeMode;
    this.updateEndDateValidators();
    if (!this.isRangeMode) {
      this.locationForm.get('endDate')?.setValue('');
      const endDateErrors = this.locationForm.get('endDate')?.errors;
      if (endDateErrors && (endDateErrors['required'] || endDateErrors['dateInvalid'])) {
        delete endDateErrors['required'];
        delete endDateErrors['dateInvalid'];
        delete endDateErrors['endOutOfTripBounds'];
        if (Object.keys(endDateErrors).length === 0) {
          this.locationForm.get('endDate')?.setErrors(null);
        } else {
          this.locationForm.get('endDate')?.setErrors(endDateErrors);
        }
      }
    }
    this.locationForm.updateValueAndValidity();
  }

  private startDateNotInPastValidator(control: any): { [key: string]: boolean } | null {
    if (control.value) {
      const selectedDate = new Date(control.value);
      selectedDate.setHours(0, 0, 0, 0);
      const today = new Date(this.minDate);
      console.log('today', today);
      if (selectedDate < today) {
        return { startInPast: true };
      }
    }
    return null;
  }

  private dateRangeValidator(formGroup: FormGroup): { [key: string]: boolean } | null {
    const startDate = formGroup.get('startDate')?.value;
    const endDate = formGroup.get('endDate')?.value;
    if (this.isRangeMode && startDate && endDate) {
      const d1 = new Date(startDate);
      const d2 = new Date(endDate);
      if (d2 < d1) {
        formGroup
          .get('endDate')
          ?.setErrors({ ...(formGroup.get('endDate')?.errors || {}), dateInvalid: true });
        return { dateRangeInvalid: true };
      } else {
        const endDateErrors = formGroup.get('endDate')?.errors;
        if (endDateErrors && endDateErrors['dateInvalid']) {
          delete endDateErrors['dateInvalid'];
          if (Object.keys(endDateErrors).length === 0) {
            formGroup.get('endDate')?.setErrors(null);
          } else {
            formGroup.get('endDate')?.setErrors(endDateErrors);
          }
        }
      }
    }
    return null;
  }

  private locationToTripStartDateValidator(control: any): { [key: string]: boolean } | null {
    const startDate = control?.value;
    if (startDate && startDate !== '') {
      const start = new Date(startDate);
      const tripStart = new Date(this.trip.startDate);
      const tripEnd = new Date(this.trip.endDate);
      if ((tripStart && start < tripStart) || (tripEnd && start > tripEnd)) {
        return { startOutOfTripBounds: true };
      }
    }
    return null;
  }

  private locationToTripEndDateValidator(control: any): { [key: string]: boolean } | null {
    const endDate = control?.value;
    if (endDate && endDate !== '') {
      const end = new Date(endDate);
      const tripStart = new Date(this.trip.startDate);
      const tripEnd = new Date(this.trip.endDate);
      if ((tripStart && end < tripStart) || (tripEnd && end > tripEnd)) {
        return { endOutOfTripBounds: true };
      }
    }
    return null;
  }

  get minDateConstraint(): string {
    let result: Date;
    if (!this.trip || !this.trip.startDate) {
      result = this.minDate;
    } else {
      const start = new Date(this.trip.startDate);
      result = this.minDate > start ? this.minDate : start;
    }
    return result.toISOString().split('T')[0];
  }

  get maxDateConstraint(): string | null {
    if (!this.trip || !this.trip.endDate) {
      return null;
    }
    const end = new Date(this.trip.endDate);
    return end.toISOString().split('T')[0];
  }
}
