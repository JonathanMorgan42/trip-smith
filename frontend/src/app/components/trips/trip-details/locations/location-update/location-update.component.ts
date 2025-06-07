import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { NgIf, NgStyle } from '@angular/common';
import { LocationService } from '../../../../../services/location.service';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { LocationType } from '../../../../../dtos/LocationType';
import { HttpErrorHandler } from '../../../../../shared/http-error-handler.service';
import { TripDto } from '../../../../../dtos/TripDto';

@Component({
  selector: 'app-location-update',
  imports: [FormsModule, NgIf, ReactiveFormsModule, NgStyle],
  templateUrl: './location-update.component.html',
  styleUrl: './location-update.component.scss',
})
export class LocationUpdateComponent implements OnInit {
  locationForm: FormGroup;
  @Input() location!: LocationDto;
  isSubmitting = false;
  errorMessage: string | null = null;
  successMessage: string | null = null;
  @Input() title!: string;
  @Input() trip: TripDto;

  @Output() updateLocation = new EventEmitter();
  @Output() close = new EventEmitter();

  isDragging = false;
  offsetX = 0;
  offsetY = 0;
  position = { x: 200, y: 200 };
  readonly onMouseMoveBound = this.onMouseMove.bind(this);
  readonly onMouseUpBound = this.onMouseUp.bind(this);

  constructor(
    private fb: FormBuilder,
    private locationService: LocationService,
    private toastr: ToastrService,
    private readonly errorHandler: HttpErrorHandler,
  ) {
    this.locationForm = this.fb.group(
      {
        name: [''],
        startDate: [
          '',
          [
            Validators.required,
            this.locationToTripStartDateValidator.bind(this),
            this.startDateIncludesChildrenValidator,
          ],
        ],
        endDate: [
          '',
          [
            Validators.required,
            this.locationToTripEndDateValidator.bind(this),
            this.endDateIncludesChildrenValidator,
          ],
        ],
      },
      { validators: this.dateDifferenceValidator },
    );
  }

  ngOnInit() {
    this.locationForm.patchValue({
      name: this.location.locationName,
      startDate: this.location.startDate,
      endDate: this.location.endDate,
    });
  }

  onMouseDown(event: MouseEvent): void {
    const target = event.target as HTMLElement;
    if (target.classList.contains('not-draggable')) {
      return;
    }
    this.isDragging = true;
    this.offsetX = event.clientX - this.position.x;
    this.offsetY = event.clientY - this.position.y;

    document.addEventListener('mousemove', this.onMouseMoveBound);
    document.addEventListener('mouseup', this.onMouseUpBound);
  }

  onMouseMove(event: MouseEvent): void {
    if (this.isDragging) {
      this.position.x = event.clientX - this.offsetX;
      this.position.y = event.clientY - this.offsetY;
    }
  }

  onMouseUp(): void {
    this.isDragging = false;

    document.removeEventListener('mousemove', this.onMouseMoveBound);
    document.removeEventListener('mouseup', this.onMouseUpBound);
  }

  get styles() {
    return {
      left: `${this.position.x}px`,
      top: `${this.position.y}px`,
    };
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

  private startDateIncludesChildrenValidator = (
    control: any,
  ): { [key: string]: boolean } | null => {
    if (!this.location || !this.location.children || this.location.children.length === 0) {
      return null;
    }

    const proposedStart = this.stripTime(new Date(control?.value));
    const childrenStarts = this.location.children.map(child =>
      this.stripTime(new Date(child.startDate)),
    );
    const earliestChildStart = new Date(Math.min(...childrenStarts.map(d => d.getTime())));

    if (proposedStart > earliestChildStart) {
      return { startExcludesChildren: true };
    }

    return null;
  };

  private endDateIncludesChildrenValidator = (control: any): { [key: string]: boolean } | null => {
    if (!this.location || !this.location.children || this.location.children.length === 0) {
      return null;
    }

    const proposedEnd = this.stripTime(new Date(control?.value));
    const childrenEnds = this.location.children.map(child =>
      this.stripTime(new Date(child.endDate)),
    );
    const latestChildEnd = new Date(Math.max(...childrenEnds.map(d => d.getTime())));

    if (proposedEnd < latestChildEnd) {
      return { endExcludesChildren: true };
    }

    return null;
  };

  private stripTime(date: Date): Date {
    return new Date(date.getFullYear(), date.getMonth(), date.getDate());
  }

  onSubmit(): void {
    if (this.locationForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;
      this.errorMessage = null;
      this.successMessage = null;

      this.location.locationName = this.locationForm.get('name')?.value;
      this.location.startDate = this.locationForm.get('startDate')?.value;
      this.location.endDate = this.locationForm.get('endDate')?.value;

      this.locationService.updateLocation(this.location.id, this.location).subscribe({
        next: response => {
          this.toastr.info('Location was updated successfully');
          this.updateLocation.emit();
        },
        error: error => {
          this.errorHandler.handleError('Location update failed', error);
          this.isSubmitting = false;
        },
      });
    } else {
      this.markFormGroupTouched(this.locationForm);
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

  protected readonly LocationType = LocationType;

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
    const minDate = new Date();
    if (!this.trip || !this.trip.startDate) {
      result = minDate;
    } else {
      const start = new Date(this.trip.startDate);
      result = minDate > start ? minDate : start;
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
