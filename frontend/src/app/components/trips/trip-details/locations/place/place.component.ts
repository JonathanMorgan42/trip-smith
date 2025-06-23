import {
  Component,
  ComponentRef,
  EventEmitter,
  inject,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { NotePreviewComponent } from '../../notes/note-preview/note-preview.component';
import { NoteViewComponent } from '../../notes/note-view/note-view.component';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { LocationService } from '../../../../../services/location.service';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { ToastrService } from 'ngx-toastr';
import { MatIcon } from '@angular/material/icon';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { DocumentsDialogComponent } from '../../../documents-dialog/documents-dialog.component';
import { MatDialog } from '@angular/material/dialog';
import { DocumentsService } from '../../../../../services/documents.service';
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
  selector: 'app-place',
  standalone: true,
  imports: [CommonModule, NotePreviewComponent, MatIcon],
  templateUrl: './place.component.html',
  styleUrls: ['./place.component.scss', '../header.scss'],
})
export class PlaceComponent implements OnInit, OnChanges, OnDestroy {
  @Input() place!: LocationDto;
  @Input() trip: TripDto;
  @Input() invisibleLocations: LocationVisibilityDto[];
  error: string | null = null;
  isVisible: boolean = true;
  @Input()
  parentVisible: boolean = true;
  @Input()
  visibilityChangeFlag: number;

  @Output() placeUpdated = new EventEmitter<any>();
  @Output() centerLocation = new EventEmitter<LocationDto>();
  @Output() visibilityUpdate = new EventEmitter<void>();

  readonly dialog = inject(MatDialog);
  noteLocked: boolean;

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
    console.log('on destroy called');
    this.subscription.unsubscribe();
  }

  openPlaceNote = false;
  placeNoteExists = false;
  note?: NoteDto;

  fetchNote = () => this.locationService.receiveNote(this.place.id);

  ngOnInit(): void {
    this.isVisible = !this.invisibleLocations.find(
      visibilityElement =>
        visibilityElement.location.id === this.place.id && !visibilityElement.visibility,
    );
    this.fetchLocationForPlace();

    this.subscription = this.notificationService.notifications().subscribe(notification => {
      console.log('event received inX');
      this.handleNotifications(notification);
    });
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['visibilityChangeFlag']) {
      if (this.parentVisible !== this.isVisible) {
        this.isVisible = this.parentVisible;
        this.updateVisibilityLogic();
      }
    }
  }

  handleNoteClick() {
    this.openNoteView();
  }

  handleDocumentClick() {
    this.dialog.open(DocumentsDialogComponent, {
      width: '500px',
      height: '600px',
      data: {
        title: this.place.locationName,
        uploadFunction: (file: File) =>
          this.documentsService.uploadDocumentForLocation(this.trip.id, this.place.id, file),
        downloadFunction: (file: string) =>
          this.documentsService.downloadDocumentFromLocation(this.trip.id, this.place.id, file),
        listFunction: () =>
          this.documentsService.listDocumentsForLocation(this.trip.id, this.place.id),
        deleteFunction: (fileName: string) =>
          this.documentsService.deleteDocumentFromLocation(this.trip.id, this.place.id, fileName),
      },
    });
  }

  handleEditClick() {
    this.openModal();
  }

  openModal() {
    let dialog = this.dialog.open(LocationUpdateComponent, {
      width: '600px',
      height: '300px',
      data: {
        includeName: true,
        location: this.place,
        trip: this.trip,
        title: `Edit - ${this.place.locationName}`,
      },
    });

    dialog.componentInstance.onUpdate.subscribe(_ => this.placeUpdated.emit());
  }

  deletePlace() {
    const modalRef = this.modalService.open(DeleteConfirmationModalComponent);
    modalRef.componentInstance.message =
      'Are you sure you want to delete the place: ' + this.place.locationName;

    modalRef.result.then(
      result => {
        if (result === 'delete') {
          this.locationService.deleteLocation(this.place.id).subscribe({
            next: () => {
              this.toastr.success('Location deleted successfully');
              this.updatePlace();
            },
            error: error => {
              this.toastr.error(error.error.message, `Trip deletion failed: ${error.error.title}`);
            },
          });
        }
      },
      reason => {},
    );
  }

  updatePlace() {
    this.placeUpdated.emit();
  }

  @ViewChild('placeNoteContainer', { read: ViewContainerRef, static: true })
  placeNoteContainer!: ViewContainerRef;

  openNoteView = (openOnly: boolean = false, openEdit: boolean = false) => {
    if (!openOnly) {
      this.openPlaceNote = !this.openPlaceNote;
    } else {
      this.openPlaceNote = true;
      this.placeNoteContainer.clear();
    }
    if (!this.openPlaceNote) {
      this.placeNoteContainer.clear();
    } else {
      const ref = this.placeNoteContainer.createComponent(NoteViewComponent);
      const readOnly = this.placeNoteExists && !openEdit;
      ref.instance.readOnly = readOnly;
      if (!readOnly) {
        this.noteService.lockNote(this.note.id).subscribe();
      }
      ref.instance.name = this.place.locationName || 'Place';
      ref.instance.deleteNote = this.deleteNote;
      ref.instance.noteParentId = this.place.id;
      ref.instance.saveNote = (note: NoteDto) => {
        return this.locationService.setNote(this.place.id, note);
      };
      ref.instance.fetchNote = () => {
        return this.locationService.receiveNote(this.place.id);
      };
      ref.instance.close?.subscribe(() => this.openNoteView());
      ref.instance.updateNoteContent?.subscribe(content =>
        this.passPlaceNotePreview(true, content),
      );
      const rect = document.getElementById(`place-${this.place.id}`).getBoundingClientRect();
      ref.instance.position = { x: rect.right + 10, y: rect.top };
    }
  };

  passPlaceNotePreview(exists, note: NoteDto) {
    this.placeNoteExists = exists && !!note.content;
    this.note = note;
  }

  deleteNote = () => {
    const ref = this.modalService.open(DeleteConfirmationModalComponent);
    ref.componentInstance.message =
      'Are you sure you want to delete the note of  ' + (this.place.locationName || 'Place');

    ref.result.then(result => {
      if (result === 'delete') {
        this.locationService.setNote(this.place.id, { id: 0, content: null }).subscribe({
          next: value => {
            this.passPlaceNotePreview(false, null);
            if (this.openPlaceNote) {
              this.openNoteView();
            }
            this.toastr.success('Note deleted successfully');
          },
          error: err => {
            this.errorHandler.handleError('Note deletion failed', err);
          },
        });
      }
    });
  };

  recenter() {
    this.centerLocation.emit(this.place);
  }

  toggleVisibility() {
    this.isVisible = !this.isVisible;
    this.updateVisibilityLogic();
    this.visibilityUpdate.emit();
  }

  updateVisibilityLogic() {
    if (
      this.invisibleLocations.find(
        locationVisibility => this.place.id === locationVisibility.location.id,
      )
    ) {
      this.invisibleLocations[
        this.invisibleLocations.findIndex(
          locationVisibility => this.place.id === locationVisibility.location.id,
        )
      ] = { visibility: this.isVisible, location: this.place };
    } else {
      this.invisibleLocations.push({ visibility: this.isVisible, location: this.place });
    }
  }

  protected readonly DateFormat = DateFormat;

  private handleNotifications(notification: TripNotification) {
    if (notification.target === TripNotificationTarget.NOTE) {
      if (
        notification.type === TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.fetchLocationForPlace();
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

  private fetchLocationForPlace() {
    this.locationService.receiveNote(this.place.id).subscribe({
      next: value => {
        this.passPlaceNotePreview(value !== null, value);
      },
    });
  }
}
