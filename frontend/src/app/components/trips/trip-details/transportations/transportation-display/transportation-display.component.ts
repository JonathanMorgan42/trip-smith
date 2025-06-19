import { Component, Input, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { TransportationCreateComponent } from '../transportation-create/transportation-create.component';
import { CommonModule } from '@angular/common';
import { TransportationService } from '../../../../../services/transportation.service';
import { ToastrService } from 'ngx-toastr';
import { MatIcon } from '@angular/material/icon';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';

interface TransportationDto {
  id: number;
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
  imports: [CommonModule, MatIcon],
  templateUrl: './transportation-display.component.html',
  styleUrl: './transportation-display.component.scss',
  standalone: true,
})
export class TransportationDisplayComponent implements OnInit, OnChanges {
  @Input()
  tripId: number;

  @Input()
  countryIndex: number;

  @Input()
  isLastCountry: boolean = false;

  allTransportations: TransportationDto[] = [];
  currentTransportation: TransportationDto | null = null;
  isLoading = false;

  constructor(
    private dialog: MatDialog,
    private transportationService: TransportationService,
    private toastr: ToastrService,
    private readonly modalService: NgbModal,
  ) {}

  ngOnInit() {
    if (this.tripId) {
      this.loadTransportations();
    }
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['tripId'] && changes['tripId'].currentValue) {
      this.loadTransportations();
    }
    if (changes['countryIndex']) {
      this.setCurrentTransportation();
    }
  }

  loadTransportations() {
    if (!this.tripId) return;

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
    // currently transportation is shown as index numbering, this is a very basic approach that will be changed by the weekend,
    // but is done this way for now so Johanna can start her feature earlier

    if (this.allTransportations && this.allTransportations.length > this.countryIndex) {
      this.currentTransportation = this.allTransportations[this.countryIndex];
    } else {
      this.currentTransportation = null;
    }
  }

  openCreateTransportation(): void {
    const dialogRef = this.dialog.open(TransportationCreateComponent, {
      width: '600px',
      height: 'auto',
      disableClose: false,
      data: { tripId: this.tripId },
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

  get shouldShowTransportation(): boolean {
    return !this.isLastCountry;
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

  deleteTransportation(): void {
    const modalRef = this.modalService.open(DeleteConfirmationModalComponent);
    modalRef.componentInstance.message = 'Are you sure you want to delete this transportation?';

    modalRef.result.then(
      result => {
        if (result === 'delete') {
          this.transportationService.deleteTransportation(this.currentTransportation.id).subscribe({
            next: () => {
              this.toastr.success('Transportation deleted successfully');
              this.loadTransportations();
            },
            error: error => {
              this.toastr.error(
                error.error.message,
                `Transportation deletion failed: ${error.error.title}`,
              );
            },
          });
        }
      },
      reason => {},
    );
    this.transportationService.deleteTransportation(this.currentTransportation.id);
  }
}
