import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { TransportationService } from '../../../../../services/transportation.service';
import { TransportationMode } from 'src/app/dtos/TransportationMode';
import { GasType } from 'src/app/dtos/GasType';
import { TransportationCreateDto } from '../../../../../dtos/TransportationCreateDto';
import {
  MAT_DIALOG_DATA,
  MatDialogClose,
  MatDialogRef,
  MatDialogTitle,
} from '@angular/material/dialog';
import { firstValueFrom } from 'rxjs';
import { ToastrService } from 'ngx-toastr';
import { MatIcon } from '@angular/material/icon';

@Component({
  selector: 'app-transportation-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogClose, MatDialogTitle, MatIcon],
  templateUrl: './transportation-create.component.html',
  styleUrl: './transportation-create.component.scss',
})
export class TransportationCreateComponent implements OnInit {
  private transportationService = inject(TransportationService);
  private data = inject(MAT_DIALOG_DATA);
  private dialogRef = inject(MatDialogRef<TransportationCreateComponent>);
  private toastr = inject(ToastrService);

  tripId: number;
  cityId: number;
  public transportationForm: FormGroup;
  isLoading = false;

  TransportationMode = TransportationMode;
  GasType = GasType;

  constructor(private fb: FormBuilder) {
    this.transportationForm = this.fb.group(
      {
        transportationMode: [TransportationMode.DRIVE, [Validators.required]],
        startAddress: [
          '',
          [Validators.required, Validators.minLength(1), Validators.maxLength(500)],
        ],
        endAddress: ['', [Validators.required, Validators.minLength(1), Validators.maxLength(500)]],
        estimatedCost: [null, [Validators.min(0), Validators.max(999999.99)]],
        fuelPrice: [null, [Validators.min(0), Validators.max(99.999)]],
        gasType: [null],
        departureTime: [null],
        arrivalTime: [null],
        avoidTolls: [false],
        avoidHighways: [false],
        avoidFerries: [false],
      },
      { validators: this.dateTimeRangeValidator },
    );
  }

  ngOnInit() {
    this.tripId = this.data.tripId;
    this.cityId = this.data.cityId;
  }

  private dateTimeRangeValidator(group: FormGroup): { [key: string]: any } | null {
    const departureTime = group.get('departureTime')?.value;
    const arrivalTime = group.get('arrivalTime')?.value;

    if (departureTime && arrivalTime && new Date(arrivalTime) <= new Date(departureTime)) {
      return { dateTimeInvalid: true };
    }
    return null;
  }

  async createTransportation() {
    if (this.transportationForm.valid && !this.isLoading) {
      this.isLoading = true;

      try {
        const formValue = this.transportationForm.value;
        const transportationDto: TransportationCreateDto = {
          cityId: this.cityId,
          transportationMode: formValue.transportationMode,
          startAddress: formValue.startAddress,
          endAddress: formValue.endAddress,
          ...(formValue.estimatedCost !== null && { estimatedCost: formValue.estimatedCost }),
          ...(formValue.fuelPrice !== null && { fuelPrice: formValue.fuelPrice }),
          ...(formValue.gasType && { gasType: formValue.gasType }),
          ...(formValue.departureTime && { departureTime: formValue.departureTime }),
          ...(formValue.arrivalTime && { arrivalTime: formValue.arrivalTime }),
          ...(formValue.avoidTolls && { avoidTolls: formValue.avoidTolls }),
          ...(formValue.avoidHighways && { avoidHighways: formValue.avoidHighways }),
          ...(formValue.avoidFerries && { avoidFerries: formValue.avoidFerries }),
        };

        const result = await firstValueFrom(
          this.transportationService.createTransportation(this.tripId, transportationDto),
        );

        this.toastr.success('Transportation created successfully!');
        this.dialogRef.close(result);
      } catch (error) {
        console.error('Error creating transportation:', error);
        this.toastr.error('Failed to create transportation. Please try again.');
      } finally {
        this.isLoading = false;
      }
    } else {
      this.markFormGroupTouched(this.transportationForm);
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

  resetForm() {
    this.transportationForm.reset({
      transportationMode: TransportationMode.DRIVE,
      avoidTolls: false,
      avoidHighways: false,
      avoidFerries: false,
    });
  }

  cancel() {
    this.dialogRef.close(false);
  }

  get isDateTimeInvalid(): boolean {
    return this.transportationForm.errors?.['dateTimeInvalid'] && this.transportationForm.touched;
  }
}
