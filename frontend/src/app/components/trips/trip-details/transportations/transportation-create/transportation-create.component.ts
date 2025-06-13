import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TransportationService } from '../../../../../services/transportation.service';
import { TransportationMode } from 'src/app/dtos/TransportationMode';
import { GasType } from 'src/app/dtos/GasType';
import { TransportationCreateDto } from '../../../../../dtos/TransportationCreateDto';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { firstValueFrom } from 'rxjs';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-transportation-create',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transportation-create.component.html',
  styleUrl: './transportation-create.component.scss',
})
export class TransportationCreateComponent implements OnInit {
  private transportationService = inject(TransportationService);
  private data = inject(MAT_DIALOG_DATA);
  private dialogRef = inject(MatDialogRef<TransportationCreateComponent>);
  private toastr = inject(ToastrService);

  tripId: number;

  transportationMode: TransportationMode = TransportationMode.DRIVE;
  startAddress = '';
  endAddress = '';

  //optional
  estimatedCost?: number;
  fuelPrice?: number;
  gasType?: GasType;
  departureTime?: Date;
  arrivalTime?: Date;
  avoidTolls = false;
  avoidHighways = false;
  avoidFerries = false;

  isLoading = false;

  TransportationMode = TransportationMode;
  GasType = GasType;

  ngOnInit() {
    this.tripId = this.data.tripId;
  }

  async createTransportation() {
    if (!this.startAddress || !this.endAddress) {
      this.toastr.error('Start and end addresses are required');
      return;
    }

    this.isLoading = true;

    try {
      const transportationDto: TransportationCreateDto = {
        transportationMode: this.transportationMode,
        startAddress: this.startAddress,
        endAddress: this.endAddress,
        ...(this.estimatedCost !== undefined && { estimatedCost: this.estimatedCost }),
        ...(this.fuelPrice !== undefined && { fuelPrice: this.fuelPrice }),
        ...(this.gasType && { gasType: this.gasType }),
        ...(this.departureTime && { departureTime: this.departureTime }),
        ...(this.arrivalTime && { arrivalTime: this.arrivalTime }),
        ...(this.avoidTolls && { avoidTolls: this.avoidTolls }),
        ...(this.avoidHighways && { avoidHighways: this.avoidHighways }),
        ...(this.avoidFerries && { avoidFerries: this.avoidFerries }),
      };

      const result = await firstValueFrom(
        this.transportationService.createTransportation(this.tripId, transportationDto),
      );
      this.dialogRef.close(result);
    } catch (error) {
      console.error('Error creating transportation:', error);
      this.toastr.error('Failed to create transportation. Please try again.');
    } finally {
      this.isLoading = false;
    }
  }

  resetForm() {
    this.transportationMode = TransportationMode.DRIVE;
    this.startAddress = '';
    this.endAddress = '';
    this.estimatedCost = undefined;
    this.fuelPrice = undefined;
    this.gasType = undefined;
    this.departureTime = undefined;
    this.arrivalTime = undefined;
    this.avoidTolls = false;
    this.avoidHighways = false;
    this.avoidFerries = false;
  }

  cancel() {
    this.dialogRef.close(false);
  }
}
