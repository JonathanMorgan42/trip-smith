// src/app/components/trips/trip-details/confirm-dialog/confirm-dialog.component.ts
import { Component, EventEmitter, Input, OnInit, Output, Optional } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TripDto } from '../../../../dtos/TripDto';

export interface ConfirmDialogOutput {
  startDate: Date;
  endDate: Date;
}

@Component({
  selector: 'app-confirm-dialog',
  templateUrl: './confirm-dialog.component.html',
  styleUrls: ['./confirm-dialog.component.scss'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
})
export class ConfirmDialogComponent implements OnInit {
  @Input() placeName: string = '';
  @Input() trip: TripDto;

  @Output() confirmed = new EventEmitter<ConfirmDialogOutput>();
  @Output() cancelled = new EventEmitter<void>();

  locationForm: FormGroup;
  isRangeMode: boolean = false;
  minDate: Date = new Date();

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
        endDate: ['', [this.locationToTripEndDateValidator.bind(this)]],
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
      endDateControl?.setValidators([Validators.required]);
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

  private locationToTripStartDateValidator(
    formGroup: FormGroup,
  ): { [key: string]: boolean } | null {
    const startDate = formGroup.get('startDate')?.value;
    if (startDate && startDate !== '') {
      const start = new Date(startDate);
      if (this.trip.startDate && start < this.trip.startDate) {
        return { startBeforeTripStart: true };
      }
    }
    return null;
  }

  private locationToTripEndDateValidator(formGroup: FormGroup): { [key: string]: boolean } | null {
    const endDate = formGroup.get('endDate')?.value;
    if (endDate && endDate !== '') {
      const end = new Date(endDate);
      if (this.trip.endDate && end < this.trip.endDate) {
        return { endAfterTripEnd: true };
      }
    }
    return null;
  }

  get minDateConstraint(): string {
    let result: Date;
    if (!this.trip || !this.trip.startDate) {
      result = this.minDate;
    } else {
      result = this.minDate > this.trip.startDate ? this.minDate : this.trip.startDate;
    }
    return result.toISOString().split('T')[0];
  }

  get maxDateConstraint(): string | null {
    if (!this.trip || !this.trip.startDate) {
      return null;
    }
    return this.trip.endDate.toISOString().split('T')[0];
  }
}
