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

  @Output() updateLocation = new EventEmitter();
  @Output() close = new EventEmitter();

  isDragging = false;
  offsetX = 0;
  offsetY = 0;
  position = { x: 200, y: 200 };
  height = 385;
  readonly onMouseMoveBound = this.onMouseMove.bind(this);
  readonly onMouseUpBound = this.onMouseUp.bind(this);

  constructor(
    private fb: FormBuilder,
    private locationService: LocationService,
    private toastr: ToastrService,
  ) {
    this.locationForm = this.fb.group(
      {
        name: [''],
        startDate: ['', [Validators.required]],
        endDate: ['', [Validators.required]],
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

    if (this.location.type === LocationType.CITY) {
      this.height = 297;
    }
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
      height: `${this.height}px`,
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
          console.log(error);
          this.parseError(error);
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

  private parseError(error) {
    if (error.message) {
      this.errorMessage = error.message;
      if (error.details) {
        let details = error.details;
        this.toastr.error(details.join('\n'), error.message);
      } else {
        this.toastr.error(error.message);
      }
    } else if (error['Validation errors']) {
      console.log(error['Validation errors']);
      const values: string[] = Object.values(error['Validation errors']);
      this.toastr.error(values.join('\n'), 'The Validation failed');
    } else {
      this.errorMessage = error;
    }
  }

  protected readonly LocationType = LocationType;
}
