import { Component, Input, Output, EventEmitter, OnChanges, SimpleChanges } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { TransportationCreateComponent } from '../transportation-create/transportation-create.component';
import { CommonModule } from '@angular/common';
import { ToastrService } from 'ngx-toastr';
import { MatIcon } from '@angular/material/icon';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TransportationService } from '../../../../../services/transportation.service';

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
  imports: [CommonModule, MatIcon],
  templateUrl: './transportation-display.component.html',
  styleUrl: './transportation-display.component.scss',
  standalone: true,
})
export class TransportationDisplayComponent implements OnChanges {
  @Input()
  tripId: number;

  @Input()
  cityId: number;

  @Input()
  allTransportations: TransportationDto[] = [];

  @Output()
  transportationUpdated = new EventEmitter<void>();

  currentTransportation: TransportationDto | null = null;

  constructor(
    private dialog: MatDialog,
    private toastr: ToastrService,
    private readonly modalService: NgbModal,
    private readonly transportationService: TransportationService,
  ) {}

  ngOnChanges(changes: SimpleChanges) {
    if (changes['allTransportations'] || changes['cityId']) {
      this.setCurrentTransportation();
    }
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
        this.transportationUpdated.emit();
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

  deleteTransportation(): void {
    const modalRef = this.modalService.open(DeleteConfirmationModalComponent);
    modalRef.componentInstance.message = 'Are you sure you want to delete this transportation?';

    modalRef.result.then(
      result => {
        if (result === 'delete') {
          this.transportationService.deleteTransportation(this.currentTransportation.id).subscribe({
            next: () => {
              this.toastr.success('Transportation deleted successfully');
              this.transportationUpdated.emit();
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
