import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { TripDto } from '../../../dtos/TripDto';
import { TripService } from '../../../services/trip.service';
import { NgbModal, NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { ToastrService } from 'ngx-toastr';
import { DeleteConfirmationModalComponent } from '../../delete-confirmation-modal/delete-confirmation-modal.component';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';
import { MatIcon } from '@angular/material/icon';
import { TripCreateUpdateComponent } from '../trip-create-update/trip-create-update.component';
import { MatDialog, MatDialogClose } from '@angular/material/dialog';
import { DateFormat } from '../../../shared/format-date';

@Component({
  selector: 'app-list-trips',
  standalone: true,
  imports: [CommonModule, NgbModule, MatIcon, MatDialogClose],
  templateUrl: './list-trips.component.html',
  styleUrl: './list-trips.component.scss',
})
export class ListTripsComponent implements OnInit {
  trips: TripDto[] = [];
  loading = false;
  error: string | null = null;
  readonly dialog = inject(MatDialog);

  constructor(
    private tripService: TripService,
    private router: Router,
    private toastr: ToastrService,
    private modalService: NgbModal,
    private errorHandler: HttpErrorHandler,
  ) {}

  ngOnInit(): void {
    this.loadTrips();
  }

  public loadTrips(): void {
    this.loading = true;
    this.error = null;

    this.tripService.getAllTrips().subscribe({
      next: trips => {
        this.trips = trips;
        this.loading = false;
      },
      error: error => {
        this.error = 'Failed to load trips: ' + error.error.message;
        this.loading = false;
      },
    });
  }

  viewTrip(tripId: number): void {
    this.router.navigate(['/trips', tripId, 'details']);
  }

  editTrip(trip: TripDto): void {
    let dialog = this.dialog.open(TripCreateUpdateComponent, {
      width: '600px',
      height: '300px',
      data: {
        trip: trip,
      },
    });

    dialog.componentInstance.onSave.subscribe(
      () => {
        this.loadTrips();
      },
      error => {
        this.errorHandler.handleError('Failed to save trip', error);
      },
    );
  }

  newTrip(): void {
    let dialog = this.dialog.open(TripCreateUpdateComponent, {
      width: '600px',
      height: '300px',
      data: {
        createMode: true,
      },
    });
  }

  deleteTrip(tripId: number): void {
    const modalRef = this.modalService.open(DeleteConfirmationModalComponent);

    modalRef.result.then(
      result => {
        if (result === 'delete') {
          this.tripService.deleteTrip(tripId).subscribe({
            next: () => {
              this.trips = this.trips.filter(trip => trip.id !== tripId);
              this.toastr.success('Trip deleted successfully');
            },
            error: error => {
              this.errorHandler.handleError('Trip deletion failed', error);
            },
          });
        }
      },
      reason => {},
    );
  }

  leaveTrip(tripId: number): void {
    const modalRef = this.modalService.open(DeleteConfirmationModalComponent);
    modalRef.componentInstance.message = 'Are you sure you want to leave this trip?';
    modalRef.componentInstance.title = 'Confirm leaving the trip';
    modalRef.componentInstance.actionButton = 'Leave';

    modalRef.result.then(result => {
      if (result === 'delete') {
        this.tripService.leaveTripAsParticipant(tripId).subscribe({
          next: () => {
            this.trips = this.trips.filter(trip => trip.id !== tripId);
            this.toastr.success('Left trip successfully');
          },
          error: error => {
            this.errorHandler.handleError('Leaving trip failed', error);
          },
        });
      }
    });
  }

  protected readonly DateFormat = DateFormat;
}
