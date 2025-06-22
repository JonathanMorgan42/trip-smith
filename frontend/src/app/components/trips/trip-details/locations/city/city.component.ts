import {
  Component,
  ComponentRef,
  EventEmitter,
  inject,
  Input,
  OnDestroy,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { PlaceComponent } from '../place/place.component';
import { NoteViewComponent } from '../../notes/note-view/note-view.component';
import { NotePreviewComponent } from '../../notes/note-preview/note-preview.component';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { LocationService } from '../../../../../services/location.service';
import { ToastrService } from 'ngx-toastr';
import { MatIcon } from '@angular/material/icon';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { DocumentsService } from '../../../../../services/documents.service';
import { MatDialog } from '@angular/material/dialog';
import { DocumentsDialogComponent } from '../../../documents-dialog/documents-dialog.component';
import { LocationUpdateComponent } from '../location-update/location-update.component';
import { HttpErrorHandler } from '../../../../../shared/http-error-handler.service';
import { TripDto } from '../../../../../dtos/TripDto';
import { LocationVisibilityDto } from '../../../../../dtos/LocationVisibilityDto';
import { DateFormat } from '../../../../../shared/format-date';
import { NoteService } from '../../../../../services/note.service';
import {
  TripNotification,
  TripNotificationTarget,
  TripNotificationType,
} from '../../../../../dtos/TripNotification';
import { Subscription } from 'rxjs';
import { TripNotificationService } from '../../../../../services/trip-notification.service';

@Component({
  selector: 'app-city',
  standalone: true,
  imports: [CommonModule, PlaceComponent, NotePreviewComponent, MatIcon],
  templateUrl: './city.component.html',
  styleUrls: ['./city.component.scss', '../header.scss'],
})
export class CityComponent implements OnInit, OnDestroy {
  @Input() city!: LocationDto;
  @Input() places: LocationDto[] = [];
  @Input() trip: TripDto;
  @Input() invisibleLocations: LocationVisibilityDto[];
  error: string | null = null;

  @Output() cityUpdated = new EventEmitter<any>();
  @Output() centerLocations = new EventEmitter<LocationDto[]>();
  @Output() visibilityChange = new EventEmitter<void>();

  expanded: boolean = true;
  readonly dialog = inject(MatDialog);
  openCityNote = false;
  cityNoteExists = false;
  note?: NoteDto;
  isVisible: boolean = true;
  visibilityChangeFlag: number = 1;
  noteLocked: boolean;

  fetchNote = () => this.locationService.receiveNote(this.city.id);

  @ViewChild('updateContainer', { read: ViewContainerRef }) container!: ViewContainerRef;
  modalRef: ComponentRef<LocationUpdateComponent> | null = null;
  isModalOpen = false;

  private subscription: Subscription;

  constructor(
    private readonly locationService: LocationService,
    private readonly documentsService: DocumentsService,
    private readonly toastr: ToastrService,
    private readonly modalService: NgbModal,
    private readonly errorHandler: HttpErrorHandler,
    private readonly noteService: NoteService,
    private readonly notificationService: TripNotificationService,
  ) {}

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  ngOnInit(): void {
    this.expanded = !this.invisibleLocations.find(
      visibilityElement =>
        visibilityElement.location.id === this.city.id && !visibilityElement.visibility,
    );
    this.fetchNoteForCity();
    this.subscription = this.notificationService.notifications().subscribe(notification => {
      this.handleNotifications(notification);
    });
    this.updateVisibilityByChildren();
  }

  toggleExpanded(): void {
    this.expanded = !this.expanded;
  }

  handleNoteClick() {
    this.openNoteView();
  }

  handleDocumentClick() {
    this.dialog.open(DocumentsDialogComponent, {
      width: '500px',
      height: '600px',
      data: {
        title: this.city.city,
        uploadFunction: (file: File) =>
          this.documentsService.uploadDocumentForLocation(this.trip.id, this.city.id, file),
        downloadFunction: (file: string) =>
          this.documentsService.downloadDocumentFromLocation(this.trip.id, this.city.id, file),
        listFunction: () =>
          this.documentsService.listDocumentsForLocation(this.trip.id, this.city.id),
        deleteFunction: (fileName: string) =>
          this.documentsService.deleteDocumentFromLocation(this.trip.id, this.city.id, fileName),
      },
    });
  }

  handleEditClick() {
    this.openModel();
  }

  openModel() {
    let dialog = this.dialog.open(LocationUpdateComponent, {
      width: '600px',
      height: '250px',
      data: {
        location: this.city,
        trip: this.trip,
        title: `Edit - ${this.city.city}`,
      },
    });

    dialog.componentInstance.onUpdate.subscribe(_ => this.cityUpdated.emit());
  }

  deleteCity() {
    const modalRef = this.modalService.open(DeleteConfirmationModalComponent);
    modalRef.componentInstance.message =
      'Are you sure you want to delete the city: ' +
      this.city.city +
      '. The city and ALL its places will be deleted.';

    modalRef.result.then(
      result => {
        if (result === 'delete') {
          this.locationService.deleteLocation(this.city.id).subscribe({
            next: () => {
              this.toastr.success('City and all its places deleted successfully');
              this.onPlaceUpdated();
            },
            error: error => {
              this.toastr.error(error.error.message, `City deletion failed: ${error.error.title}`);
            },
          });
        }
      },
      reason => {},
    );
  }

  onPlaceUpdated() {
    this.cityUpdated.emit();
  }

  @ViewChild('cityNoteContainer', { read: ViewContainerRef, static: true })
  cityNoteContainer!: ViewContainerRef;

  openNoteView = (openOnly: boolean = false, openEdit: boolean = false) => {
    if (!openOnly) {
      this.openCityNote = !this.openCityNote;
    } else {
      this.openCityNote = true;
      this.cityNoteContainer.clear();
    }
    if (!this.openCityNote) {
      this.cityNoteContainer.clear();
    } else {
      const ref = this.cityNoteContainer.createComponent(NoteViewComponent);

      const readOnly = this.cityNoteExists && !openEdit;
      ref.instance.readOnly = readOnly;
      if (!readOnly) {
        this.noteService.lockNote(this.note.id).subscribe();
      }
      ref.instance.name = this.city.city || 'City';
      ref.instance.noteParentId = this.city.id;
      ref.instance.deleteNote = this.deleteNote;
      ref.instance.saveNote = (note: NoteDto) => {
        return this.locationService.setNote(this.city.id, note);
      };
      ref.instance.fetchNote = () => {
        return this.locationService.receiveNote(this.city.id);
      };
      ref.instance.close?.subscribe(() => this.openNoteView());
      ref.instance.updateNoteContent?.subscribe(note => this.passCityNotePreview(true, note));
      const rect = document.getElementById(`city-${this.city.id}`).getBoundingClientRect();
      ref.instance.position = { x: rect.right + 10, y: rect.top };
    }
  };

  passCityNotePreview(exists, note: NoteDto) {
    this.cityNoteExists = exists && !!note.content;
    this.note = note;
  }

  deleteNote = () => {
    const ref = this.modalService.open(DeleteConfirmationModalComponent);
    ref.componentInstance.message =
      'Are you sure you want to delete the note of ' + (this.city.city || 'City');

    ref.result.then(result => {
      if (result === 'delete') {
        this.locationService.setNote(this.city.id, { content: null }).subscribe({
          next: value => {
            this.passCityNotePreview(false, null);
            if (this.openCityNote) {
              this.openNoteView();
            }
            this.toastr.success('Note was deleted successfully');
          },
          error: err => {
            this.errorHandler.handleError('Note deletion failed', err);
          },
        });
      }
    });
  };

  onCenterLocation(location: LocationDto) {
    this.centerLocations.emit([location]);
  }

  onVisibilityToggle() {
    this.isVisible = !this.isVisible;
    //Just a running counter that triggers ngOnChange in child-components, did not find a better solution
    this.visibilityChangeFlag = (this.visibilityChangeFlag + 1) % 100;
    this.places.forEach(place => {
      if (
        this.invisibleLocations.find(
          locationVisibility => place.id === locationVisibility.location.id,
        )
      ) {
        this.invisibleLocations[
          this.invisibleLocations.findIndex(
            locationVisibility => place.id === locationVisibility.location.id,
          )
        ] = { visibility: this.isVisible, location: place };
      } else {
        this.invisibleLocations.push({ visibility: this.isVisible, location: place });
      }
    });
    this.visibilityChange.emit();
  }

  onChildVisibilityChange() {
    this.visibilityChange.emit();
    this.updateVisibilityByChildren();
  }

  updateVisibilityByChildren() {
    let updatesVisibility = false;
    for (let place of this.places) {
      let visibilityObject = this.invisibleLocations.find(
        locationVisibility => place.id === locationVisibility.location.id,
      );
      if (visibilityObject) {
        updatesVisibility = updatesVisibility || visibilityObject.visibility;
      } else {
        updatesVisibility = true;
        break;
      }
    }
    this.isVisible = updatesVisibility;
  }

  protected readonly DateFormat = DateFormat;

  private handleNotifications(notification: TripNotification) {
    if (notification.target === TripNotificationTarget.NOTE) {
      if (
        notification.type === TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.fetchNoteForCity();
      }
      if (
        notification.target === TripNotificationTarget.NOTE &&
        (notification.type === TripNotificationType.LOCK ||
          notification.type === TripNotificationType.UNLOCK)
      ) {
        this.noteService
          .isLockedForUser(this.note.id)
          .subscribe(isLocked => (this.noteLocked = isLocked));
      }
    }
  }

  private fetchNoteForCity() {
    this.locationService.receiveNote(this.city.id).subscribe({
      next: value => {
        this.passCityNotePreview(value !== null, value);
      },
    });
  }

  trackById(index: number, city: any): number {
    return city.id; // or whatever the unique identifier property is
  }
}
