import {
  Component,
  ComponentRef,
  CUSTOM_ELEMENTS_SCHEMA,
  inject,
  OnDestroy,
  OnInit,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { TripService } from '../../../services/trip.service';
import { TripDto } from '../../../dtos/TripDto';
import { TripCreateUpdateComponent } from '../trip-create-update/trip-create-update.component';
import { NgForOf, NgIf, NgStyle } from '@angular/common';
import { ToastrService } from 'ngx-toastr';
import { LocationService } from '../../../services/location.service';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { NoteViewComponent } from './notes/note-view/note-view.component';
import { NoteDto } from '../../../dtos/NoteDto';
import { NotePreviewComponent } from './notes/note-preview/note-preview.component';
import { CountryComponent } from './locations/country/country.component';
import { LocationDto } from '../../../dtos/LocationDto';
import { MatIcon } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { DocumentsDialogComponent } from '../documents-dialog/documents-dialog.component';
import { DocumentsService } from '../../../services/documents.service';
import { DeleteConfirmationModalComponent } from '../../delete-confirmation-modal/delete-confirmation-modal.component';
import { MapsComponent } from './maps/maps.component';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';
import { UserManagementComponent } from '../invite/user-management/user-management.component';
import { TripNotificationService } from '../../../services/trip-notification.service';
import { Subscription } from 'rxjs';
import {
  TripNotification,
  TripNotificationTarget,
  TripNotificationType,
} from '../../../dtos/TripNotification';
import { LocationVisibilityDto } from '../../../dtos/LocationVisibilityDto';
import { DateFormat } from '../../../shared/format-date';
import { TransportationService } from '../../../services/transportation.service';
import { NoteService } from '../../../services/note.service';

@Component({
  selector: 'app-trip-details',
  imports: [NgIf, NgStyle, CountryComponent, MatIcon, NotePreviewComponent, MapsComponent, NgForOf],
  templateUrl: './trip-details.component.html',
  standalone: true,
  styleUrl: './trip-details.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class TripDetailsComponent implements OnInit, OnDestroy {
  @ViewChild('modalContainer', { read: ViewContainerRef }) container!: ViewContainerRef;
  @ViewChild('mapsComponent') map!: MapsComponent;
  modalRef: ComponentRef<TripCreateUpdateComponent> | null = null;
  isModalOpen = false;
  placeLocations = [];
  allTransportations: any[] = [];
  extractedPolylines: any[] = [];
  subscription?: Subscription;

  readonly dialog = inject(MatDialog);

  trip: TripDto = {
    id: 0,
    name: '',
    startDate: new Date(),
    endDate: new Date(),
    owner: { name: null, id: -1, email: null },
    isOwner: false,
  };

  openTripNote = false;
  tripNoteExists = false;
  tripNote?: NoteDto;
  locations: LocationDto[];
  tripId: number;
  shouldRecenter: boolean = true;
  invisibleLocations: LocationVisibilityDto[] = [];
  noteLocked: boolean;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly trips: TripService,
    private readonly toastr: ToastrService,
    private readonly locationService: LocationService,
    private readonly transportationService: TransportationService,
    private readonly noteService: NoteService,
    private readonly documentsService: DocumentsService,
    private readonly modalService: NgbModal,
    private errorHandler: HttpErrorHandler,
    private readonly websocketService: TripNotificationService,
  ) {}

  fetchNote = () => this.trips.receiveNote(this.tripId);

  ngOnDestroy(): void {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
    if (this.websocketService) {
      this.websocketService.disconnect();
    }
  }

  ngOnInit() {
    this.tripId = this.route.snapshot.params['id'];
    this.fetchTrips();
    this.loadTripLocations(true);
    this.loadAllTransportations();

    this.subscription = this.websocketService
      .subscribeToTrip(this.tripId)
      .subscribe(notification => {
        this.handleTripNotification(notification);
      });

    this.fetchNoteForTrip();
  }

  fetchTrips() {
    this.trips.getTripById(this.tripId).subscribe({
      next: trip => {
        this.trip = trip;
      },
      error: err => {
        this.toastr.error(err.error.message, `Fetching trip failed ${err.error.title}`);
        this.router.navigate(['/trips/list']);
      },
    });
  }

  loadTripLocations(shouldRecenter: boolean) {
    this.trips.getLocations(this.tripId).subscribe({
      next: locations => {
        this.locations = locations;
        this.shouldRecenter = shouldRecenter;
        this.placeLocations = this.extractPlaceLocations(locations);
        this.updateVisibilityWhenAllLocationsLoaded();
      },
      error: error => {
        this.errorHandler.handleError('Loading locations failed', error);
      },
    });
  }

  loadAllTransportations() {
    if (!this.tripId) return;

    this.transportationService.getTransportationsByTripId(this.tripId).subscribe({
      next: transportations => {
        this.allTransportations = transportations;
        this.extractPolylines(transportations);
      },
      error: error => {
        this.errorHandler.handleError('Loading transportations failed', error);
      },
    });
  }

  extractPolylines(transportations: any[]): void {
    this.extractedPolylines = [];

    if (!transportations || transportations.length === 0) {
      return;
    }

    const polylines = transportations
      .filter(transport => transport.encodedPolyline)
      .map(transport => transport.encodedPolyline);

    this.extractedPolylines = polylines;
  }

  private extractPlaceLocations(locations: LocationDto[]): LocationDto[] {
    const allPlaceLocations: LocationDto[] = [];

    const extractPlaces = (locations: LocationDto[]) => {
      locations.forEach(location => {
        if (location.type === 'PLACE') {
          allPlaceLocations.push(location);
        }
        if (location.children && location.children.length > 0) {
          extractPlaces(location.children);
        }
      });
    };

    extractPlaces(locations);
    return allPlaceLocations;
  }

  createLocation(
    mouseEvent: google.maps.MapMouseEvent,
    startDate: Date,
    endDate: Date,
    locationName: string,
  ) {
    const locationObservable = this.locationService.createLocation(
      mouseEvent,
      this.trip.id,
      startDate,
      endDate,
      locationName,
    );

    if (locationObservable) {
      locationObservable.subscribe({
        next: location => {
          this.loadTripLocations(false);
        },
        error: error => {
          this.errorHandler.handleError('Creating location failed', error);
          console.error('Error creating location:', error);
        },
      });
    }
  }

  openModal() {
    let dialog = this.dialog.open(TripCreateUpdateComponent, {
      width: '600px',
      height: '300px',
      data: {
        trip: this.trip,
      },
    });

    dialog.componentInstance.onSave.subscribe(trip => {
      this.trip = trip;
    });
  }

  /** Dragging Logic Section **/
  isDragging = false;
  offsetX = 0;
  offsetY = 0;
  position = { x: 100, y: 100 };

  onMouseDown(event: MouseEvent): void {
    this.isDragging = true;
    this.offsetX = event.clientX - this.position.x;
    this.offsetY = event.clientY - this.position.y;
  }

  onMouseMove(event: MouseEvent): void {
    if (this.isDragging) {
      this.position.x = event.clientX - this.offsetX;
      this.position.y = event.clientY - this.offsetY;
    }
  }

  onMouseUp(): void {
    this.isDragging = false;
  }

  get styles() {
    return {
      left: `${this.position.x}px`,
      top: `${this.position.y}px`,
    };
  }

  @ViewChild('tripNoteContainer', { read: ViewContainerRef, static: true })
  tripNoteContainer!: ViewContainerRef;

  openNoteView = (openOnly: boolean = false, openEdit: boolean = false) => {
    if (!openOnly) {
      this.openTripNote = !this.openTripNote;
    } else {
      this.openTripNote = true;
      this.tripNoteContainer.clear();
    }
    if (!this.openTripNote) {
      this.tripNoteContainer.clear();
    } else {
      const ref = this.tripNoteContainer.createComponent(NoteViewComponent);
      const readOnly = this.tripNoteExists && !openEdit;
      ref.instance.readOnly = readOnly;
      if (!readOnly) {
        this.noteService.lockNote(this.tripNote?.id).subscribe();
      }
      ref.instance.name = this.trip.name;
      ref.instance.noteParentId = this.trip.id;
      ref.instance.deleteNote = this.deleteNote;
      ref.instance.saveNote = (note: NoteDto) => {
        return this.trips.setNote(this.trip.id, note);
      };
      ref.instance.fetchNote = () => {
        return this.trips.receiveNote(this.trip.id);
      };
      ref.instance.close?.subscribe(() => this.openNoteView());
      ref.instance.updateNoteContent?.subscribe(content => {
        this.passTripNotePreview(true, content);
      });
      const rect = document.getElementById('trip-note-add').getBoundingClientRect();
      ref.instance.position = { x: rect.right + 10, y: rect.top };
    }
  };

  passTripNotePreview(exists, content: NoteDto) {
    this.tripNoteExists = exists && !!content?.content;
    this.tripNote = content;
  }

  deleteNote = () => {
    const ref = this.modalService.open(DeleteConfirmationModalComponent);
    ref.componentInstance.message = 'Are you sure you want to delete the note of the Trip';

    ref.result.then(result => {
      if (result === 'delete') {
        this.trips.setNote(this.trip.id, { id: this.tripNote.id, content: null }).subscribe({
          next: value => {
            console.log(value);
            this.passTripNotePreview(false, value);
            if (this.openTripNote) {
              this.openNoteView();
            }
            this.toastr.success('Note deleted successfully');
          },
          error: err => {
            this.errorHandler.handleError('Deleting note failed', err);
          },
        });
      }
    });
  };

  openDocumentsPopup() {
    this.dialog.open(DocumentsDialogComponent, {
      width: '500px',
      height: '600px',
      data: {
        title: this.trip.name,
        uploadFunction: (file: File) =>
          this.documentsService.uploadDocumentToTrip(this.trip.id, file),
        downloadFunction: (file: string) =>
          this.documentsService.downloadDocumentFromTrip(this.trip.id, file),
        listFunction: () => this.documentsService.listDocumentsForTrip(this.trip.id),
        deleteFunction: (fileName: string) =>
          this.documentsService.deleteDocumentFromTrip(this.trip.id, fileName),
      },
    });
  }

  openUserManagementPopup() {
    this.dialog.open(UserManagementComponent, {
      width: '800px',
      height: '400px',
      data: {
        trip: this.trip,
      },
    });
  }

  handleCenterLocations(locations: LocationDto[]) {
    this.map.moveToPlaces(locations);
  }

  private handleTripNotification(notification: TripNotification) {
    if (notification.target === TripNotificationTarget.TRIP) {
      if (notification.type === TripNotificationType.UPDATE) {
        this.fetchTrips();
      }
      if (notification.type === TripNotificationType.DELETE) {
        this.toastr.info('Trip was deleted by owner');
        this.router.navigate(['/'], { replaceUrl: true });
      }
    }
    if (notification.target === TripNotificationTarget.LOCATION) {
      if (
        notification.type === TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.loadTripLocations(false);
        this.loadAllTransportations();
      }
    }
    if (notification.target === TripNotificationTarget.TRANSPORT) {
      if (
        notification.type === TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.loadAllTransportations();
      }
    }

    if (notification.target === TripNotificationTarget.NOTE) {
      if (
        notification.type === TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.fetchNoteForTrip();
      }
      if (
        notification.type === TripNotificationType.LOCK ||
        notification.type === TripNotificationType.UNLOCK
      ) {
        this.noteService
          .isLockedForUser(this.tripNote.id)
          .subscribe(isLocked => (this.noteLocked = isLocked));
      }
    }
    if (notification.target === TripNotificationTarget.USERS) {
      if (notification.type === TripNotificationType.DELETE) {
        this.fetchTrips();
      }
    }
  }

  updateVisibilityWhenAllLocationsLoaded() {
    // This is used when the locations were loaded to purge outdated locations in the visibility-array
    // Additionally visibility-settings which say that an element should be visible are purged,
    // since at this point by default all elements are visible
    this.invisibleLocations = this.invisibleLocations.filter(
      visibilityElement =>
        !visibilityElement.visibility &&
        this.placeLocations.find(loc => visibilityElement.location.id === loc.id),
    );
    this.onVisibilityChange();
  }

  onVisibilityChange() {
    for (let visibility of this.invisibleLocations) {
      this.updatePlaceLocationsByVisibility(visibility);
    }
  }

  private updatePlaceLocationsByVisibility(place: LocationVisibilityDto) {
    if (place.visibility) {
      if (!this.placeLocations.find(location => location.id === place.location.id)) {
        //Used to trigger update in map component
        this.placeLocations = this.placeLocations.concat([place.location]);
      }
    } else {
      if (this.placeLocations.find(location => location.id === place.location.id)) {
        this.placeLocations.splice(
          this.placeLocations.findIndex(location => location.id === place.location.id),
          1,
        );
        //Used to trigger update in map component
        this.placeLocations = [...this.placeLocations];
      }
    }
  }

  private fetchNoteForTrip() {
    this.trips.receiveNote(this.tripId).subscribe({
      next: value => {
        this.tripNoteExists = value.content !== null;
        this.tripNote = value;
      },
      error: err => {
        this.tripNoteExists = false;
      },
    });
  }

  protected readonly DateFormat = DateFormat;
  protected readonly Date = Date;

  trackById(index: number, country: any): number {
    return country.id; // or whatever the unique identifier property is
  }
}
