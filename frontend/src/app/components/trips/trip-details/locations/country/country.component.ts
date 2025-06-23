import {
  Component,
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
import { ToastrService } from 'ngx-toastr';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { CityComponent } from '../city/city.component';
import { NoteViewComponent } from '../../notes/note-view/note-view.component';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { LocationService } from '../../../../../services/location.service';
import { NotePreviewComponent } from '../../notes/note-preview/note-preview.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { MatIcon } from '@angular/material/icon';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { MatDialog } from '@angular/material/dialog';
import { DocumentsService } from '../../../../../services/documents.service';
import { DocumentsDialogComponent } from '../../../documents-dialog/documents-dialog.component';
import { HttpErrorHandler } from '../../../../../shared/http-error-handler.service';
import { TripDto } from '../../../../../dtos/TripDto';
import { TransportationDisplayComponent } from '../../transportations/transportation-display/transportation-display.component';
import { LocationVisibilityDto } from '../../../../../dtos/LocationVisibilityDto';
import { DateFormat } from '../../../../../shared/format-date';
import { NoteService } from '../../../../../services/note.service';
import { TripNotificationService } from '../../../../../services/trip-notification.service';
import { Subscription } from 'rxjs';
import {
  TripNotification,
  TripNotificationTarget,
  TripNotificationType,
} from '../../../../../dtos/TripNotification';
import { LocationType } from '../../../../../dtos/LocationType';
import { PlaceComponent } from '../place/place.component';

@Component({
  selector: 'app-country',
  standalone: true,
  imports: [
    CommonModule,
    CityComponent,
    NotePreviewComponent,
    MatIcon,
    TransportationDisplayComponent,
    PlaceComponent,
  ],
  templateUrl: './country.component.html',
  styleUrls: ['./country.component.scss', '../header.scss'],
})
export class CountryComponent implements OnInit, OnDestroy {
  @Input()
  country: LocationDto = undefined;
  @Input()
  trip: TripDto;
  @Input() invisibleLocations: LocationVisibilityDto[];
  @Input() allTransportations: any[] = [];
  readonly dialog = inject(MatDialog);
  openCountryNote: boolean = false;
  countryNoteExists: boolean = false;
  note?: NoteDto;
  noteLocked: boolean;
  private subscription: Subscription;

  @Output()
  countryChange = new EventEmitter<void>();
  @Output() centerLocations = new EventEmitter<LocationDto[]>();
  @Output() visibilityChange = new EventEmitter<void>();
  @Output() transportationUpdated = new EventEmitter<void>();

  fetchNote = () => this.location.receiveNote(this.country.id);

  constructor(
    private toastr: ToastrService,
    private location: LocationService,
    private modalService: NgbModal,
    private readonly documentsService: DocumentsService,
    private readonly errorHandler: HttpErrorHandler,
    private readonly noteService: NoteService,
    private readonly notificationService: TripNotificationService,
  ) {}

  ngOnDestroy(): void {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
  }

  ngOnInit(): void {
    this.fetchNoteForCountry();
    this.subscription = this.notificationService.notifications().subscribe(notification => {
      this.handleNotifications(notification);
    });
  }

  handleNoteClick() {
    this.createOpenNoteView()();
  }

  handleDocumentClick() {
    console.log('Folder clicked');
    this.dialog.open(DocumentsDialogComponent, {
      width: '500px',
      height: '600px',
      data: {
        title: this.country.country,
        uploadFunction: (file: File) =>
          this.documentsService.uploadDocumentForLocation(this.trip.id, this.country.id, file),
        downloadFunction: (file: string) =>
          this.documentsService.downloadDocumentFromLocation(this.trip.id, this.country.id, file),
        listFunction: () =>
          this.documentsService.listDocumentsForLocation(this.trip.id, this.country.id),
        deleteFunction: (fileName: string) =>
          this.documentsService.deleteDocumentFromLocation(this.trip.id, this.country.id, fileName),
      },
    });
  }

  @ViewChild(`countryNoteContainer`, { read: ViewContainerRef })
  countryNoteContainer!: ViewContainerRef;

  createOpenNoteView() {
    return (openOnly: boolean = false, openEdit: boolean = false) => {
      if (!openOnly) {
        this.openCountryNote = !this.openCountryNote;
      } else {
        this.openCountryNote = true;
        this.countryNoteContainer.clear();
      }
      if (!this.openCountryNote) {
        this.countryNoteContainer.clear();
      } else {
        const ref = this.countryNoteContainer.createComponent(NoteViewComponent);
        const readOnly = this.countryNoteExists && !openEdit;
        ref.instance.readOnly = readOnly;
        if (!readOnly) {
          this.noteService.lockNote(this.note?.id).subscribe();
        }
        ref.instance.readOnly = this.countryNoteExists && !openEdit;
        ref.instance.name = this.country.country || 'Country';
        ref.instance.noteParentId = this.country.id;
        ref.instance.deleteNote = this.createDeleteNote();
        ref.instance.saveNote = (note: NoteDto) => {
          return this.location.setNote(this.country.id, note);
        };
        ref.instance.fetchNote = () => {
          return this.location.receiveNote(this.country.id);
        };
        ref.instance.close?.subscribe(() => this.createOpenNoteView()());
        ref.instance.updateNoteContent?.subscribe(content =>
          this.passCountryNotePreview(true, content),
        );
        const rect = document.getElementById(`country-${this.country.id}`).getBoundingClientRect();
        ref.instance.position = { x: rect.right + 10, y: rect.top };
      }
    };
  }

  passCountryNotePreview(exists, content: NoteDto) {
    this.countryNoteExists = exists && !!content.content;
    this.note = content;
  }

  createDeleteNote() {
    return () => {
      const ref = this.modalService.open(DeleteConfirmationModalComponent);
      ref.componentInstance.message =
        'Are you sure you want to delete the note of ' + (this.country.country || 'Country');

      ref.result.then(result => {
        if (result === 'delete') {
          this.location.setNote(this.country.id, { content: null }).subscribe({
            next: value => {
              this.passCountryNotePreview(false, null);
              if (this.openCountryNote) {
                this.createOpenNoteView()();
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
  }

  onCityUpdated() {
    this.countryChange.emit();
  }

  onCenterLocations(locations: LocationDto[]) {
    this.centerLocations.emit(locations);
  }

  onChildVisibilityChange() {
    this.visibilityChange.emit();
  }

  onTransportationUpdated() {
    this.transportationUpdated.emit();
  }

  protected readonly DateFormat = DateFormat;
  protected readonly LocationType = LocationType;

  private handleNotifications(notification: TripNotification) {
    if (notification.target === TripNotificationTarget.NOTE) {
      if (
        notification.type === TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.fetchNoteForCountry();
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

  private fetchNoteForCountry() {
    this.location.receiveNote(this.country.id).subscribe({
      next: value => {
        this.passCountryNotePreview(value !== null, value);
      },
    });
  }

  trackById(index: number, city: any): number {
    return city.id; // or whatever the unique identifier property is
  }
}
