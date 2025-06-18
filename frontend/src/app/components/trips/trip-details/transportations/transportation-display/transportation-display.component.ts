import { Component, Input, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { TransportationCreateComponent } from '../transportation-create/transportation-create.component';
import { CommonModule } from '@angular/common';
import { TransportationService } from '../../../../../services/transportation.service';
import { ToastrService } from 'ngx-toastr';

interface TransportationDto {
  id: number;
  cityId: number;
  transportationMode: string;
  startAddress: string;
  endAddress: string;
  estimatedCost?: number;
  departureTime?: Date;
  arrivalTime?: Date;
  distance?: string;
  duration?: string;
}

@Component({
  selector: 'app-transportation-display',
  imports: [CommonModule],
  templateUrl: './transportation-display.component.html',
  styleUrl: './transportation-display.component.scss',
  standalone: true,
})
export class TransportationDisplayComponent implements OnInit, OnChanges {
  @Input()
  tripId: number;

  @Input()
  cityId: number;

  @Input() allTransportations: TransportationDto[] = [];

  currentTransportation: TransportationDto | null = null;
  isLoading = false;

  constructor(
    private dialog: MatDialog,
    private transportationService: TransportationService,
    private toastr: ToastrService,
  ) {}

  ngOnInit() {
    if (this.tripId && this.cityId && !this.allTransportations?.length) {
      this.loadTransportations();
    } else if (this.allTransportations?.length) {
      this.setCurrentTransportation();
    }
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['allTransportations'] && changes['allTransportations'].currentValue?.length) {
      this.setCurrentTransportation();
    } else if (
      (changes['tripId'] && changes['tripId'].currentValue) ||
      (changes['cityId'] && changes['cityId'].currentValue)
    ) {
      if (!this.allTransportations?.length) {
        this.loadTransportations();
      } else {
        this.setCurrentTransportation();
      }
    }
  }

  loadTransportations() {
    if (!this.tripId || !this.cityId) return;

    this.isLoading = true;
    this.transportationService.getTransportationsByTripId(this.tripId).subscribe({
      next: transportations => {
        this.allTransportations = transportations;
        this.setCurrentTransportation();
        this.isLoading = false;
      },
      error: error => {
        console.error('Error loading transportations:', error);
        this.toastr.error('Failed to load transportations');
        this.isLoading = false;
      },
    });
  }

  private setCurrentTransportation() {
    this.currentTransportation =
      this.allTransportations.find(transportation => transportation.cityId === this.cityId) || null;
  }

  openCreateTransportation(): void {
    const dialogRef = this.dialog.open(TransportationCreateComponent, {
      width: '600px',
      height: 'auto',
      disableClose: false,
      data: {
        tripId: this.tripId,
        cityId: this.cityId,
      },
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.loadTransportations();
        this.toastr.success('Transportation created successfully!');
      }
    });
  }

  get hasTransportation(): boolean {
    return this.currentTransportation !== null;
  }

  formatDate(dateInput: Date | string): string {
    if (!dateInput) return '';
    const date = new Date(dateInput);
    const locale: string = 'de-at';
    const options: Intl.DateTimeFormatOptions = {
      day: '2-digit',
      month: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    };
    return new Intl.DateTimeFormat(locale, options).format(date);
  }

  getTransportationIcon(mode: string): string {
    switch (mode) {
      case 'DRIVE':
        return '🚗';
      case 'FLIGHT':
        return '✈️';
      case 'TRANSIT':
        return '🚌';
      case 'BICYCLE':
        return '🚲';
      case 'WALK':
        return '🚶';
      default:
        return '🚗';
    }
  }

  formatCurrency(amount: number): string {
    if (!amount) return '';
    return new Intl.NumberFormat('de-AT', {
      style: 'currency',
      currency: 'EUR',
    }).format(amount);
  }
}
