import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { TransportationUpdateCreateComponent } from '../transportation-update-create/transportation-update-create.component';
import { CommonModule } from '@angular/common';
import { ToastrService } from 'ngx-toastr';
import { MatIcon } from '@angular/material/icon';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TransportationService } from '../../../../../services/transportation.service';
import { NotePreviewComponent } from '../../notes/note-preview/note-preview.component';
import { NoteViewComponent } from '../../notes/note-view/note-view.component';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { HttpErrorHandler } from '../../../../../shared/http-error-handler.service';
import { DocumentsDialogComponent } from '../../../documents-dialog/documents-dialog.component';
import { DocumentsService } from '../../../../../services/documents.service';
import { NoteService } from '../../../../../services/note.service';
import { Subscription } from 'rxjs';
import { TripNotificationService } from '../../../../../services/trip-notification.service';
import {
  TripNotification,
  TripNotificationTarget,
  TripNotificationType,
} from '../../../../../dtos/TripNotification';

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
  imports: [CommonModule, MatIcon, NotePreviewComponent, NotePreviewComponent],
  templateUrl: './transportation-display.component.html',
  styleUrl: './transportation-display.component.scss',
  standalone: true,
})
export class TransportationDisplayComponent implements OnChanges, OnInit, OnDestroy {
  @Input()
  tripId: number;

  @Input()
  cityId: number;

  @Input()
  allTransportations: TransportationDto[] = [];

  @Output()
  transportationUpdated = new EventEmitter<void>();

  currentTransportation: TransportationDto | null = null;
  openTransportationNote = false;
  transportationNoteExists = false;
  note?: NoteDto;
  noteLocked: boolean = false;
  private subscription: Subscription;

  constructor(
    private dialog: MatDialog,
    private toastr: ToastrService,
    private readonly modalService: NgbModal,
    private readonly transportationService: TransportationService,
    private readonly errorHandler: HttpErrorHandler,
    private readonly documentsService: DocumentsService,
    private readonly noteService: NoteService,
    private readonly notificationService: TripNotificationService,
  ) {}

  ngOnInit(): void {
    this.fetchNote().subscribe(note => this.passTransportationNotePreview(note !== null, note));
    this.subscription = this.notificationService.notifications().subscribe(notification => {
      this.handleNotifications(notification);
    });
  }

  ngOnDestroy() {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
  }

  fetchNote = () => this.transportationService.receiveNote(this.currentTransportation.id);

  passTransportationNotePreview(exists, note) {
    this.transportationNoteExists = exists && !!note.content;
    this.note = note;
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['allTransportations'] || changes['cityId']) {
      this.setCurrentTransportation();
    }
    if (this.currentTransportation) {
      this.transportationService.receiveNote(this.currentTransportation.id).subscribe({
        next: value => {
          this.passTransportationNotePreview(value.content, value);
        },
      });
    }
  }

  private handleNotifications(notification: TripNotification) {
    if (notification.target === TripNotificationTarget.NOTE) {
      if (
        notification.type === TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.fetchNote().subscribe(note => this.passTransportationNotePreview(note !== null, note));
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

  @ViewChild(`transportationNoteContainer`, { read: ViewContainerRef })
  transportationNoteContainer!: ViewContainerRef;

  createOpenNoteView() {
    return (openOnly: boolean = false, openEdit: boolean = false) => {
      if (!openOnly) {
        this.openTransportationNote = !this.openTransportationNote;
      } else {
        this.openTransportationNote = true;
        this.transportationNoteContainer.clear();
      }
      if (!this.openTransportationNote) {
        this.noteService.unlockNote(this.note?.id).subscribe();
        this.transportationNoteContainer.clear();
      } else {
        const ref = this.transportationNoteContainer.createComponent(NoteViewComponent);
        const readOnly = this.transportationNoteExists && !openEdit;
        ref.instance.readOnly = readOnly;
        if (!readOnly) {
          this.noteService.lockNote(this.note.id).subscribe();
        }
        ref.instance.name =
          'Transport to ' + this.currentTransportation.endAddress || 'Transportation';
        ref.instance.noteParentId = this.currentTransportation.id;
        ref.instance.deleteNote = this.createDeleteNote();
        ref.instance.saveNote = (note: NoteDto) => {
          return this.transportationService.setNote(this.currentTransportation.id, note);
        };
        ref.instance.fetchNote = () => {
          return this.transportationService.receiveNote(this.currentTransportation.id);
        };
        ref.instance.close?.subscribe(() => this.createOpenNoteView()());
        ref.instance.updateNoteContent?.subscribe(content =>
          this.passTransportationNotePreview(true, content),
        );
        const rect = document.getElementById(`transportation-container`).getBoundingClientRect();
        ref.instance.position = { x: rect.right + 10, y: rect.top };
      }
    };
  }

  createDeleteNote() {
    return () => {
      const ref = this.modalService.open(DeleteConfirmationModalComponent);
      ref.componentInstance.message =
        'Are you sure you want to delete the note of ' +
        (this.currentTransportation.endAddress || 'Transportation');

      ref.result.then(result => {
        if (result === 'delete') {
          this.transportationService
            .setNote(this.currentTransportation.id, { content: null })
            .subscribe({
              next: value => {
                this.passTransportationNotePreview(false, null);
                if (this.openTransportationNote) {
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

  handleNoteClick() {
    this.createOpenNoteView()();
  }

  handleDocumentClick() {
    this.dialog.open(DocumentsDialogComponent, {
      width: '500px',
      height: '600px',
      data: {
        title: 'Transportation',
        uploadFunction: (file: File) =>
          this.documentsService.uploadDocumentForTransportation(
            this.tripId,
            this.currentTransportation.id,
            file,
          ),
        downloadFunction: (file: string) =>
          this.documentsService.downloadDocumentFromTransportation(
            this.tripId,
            this.currentTransportation.id,
            file,
          ),
        listFunction: () =>
          this.documentsService.listDocumentsForTransportation(
            this.tripId,
            this.currentTransportation.id,
          ),
        deleteFunction: (fileName: string) =>
          this.documentsService.deleteTransportationFromLocation(
            this.tripId,
            this.currentTransportation.id,
            fileName,
          ),
      },
    });
  }

  private setCurrentTransportation() {
    this.currentTransportation =
      this.allTransportations.find(transportation => transportation.cityId === this.cityId) || null;
  }

  openCreateTransportation(): void {
    const dialogRef = this.dialog.open(TransportationUpdateCreateComponent, {
      width: '600px',
      height: 'auto',
      disableClose: false,
      data: {
        tripId: this.tripId,
        cityId: this.cityId,
        isUpdate: false,
      },
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.transportationUpdated.emit();
      }
    });
  }

  openUpdateTransportation(): void {
    const dialogRef = this.dialog.open(TransportationUpdateCreateComponent, {
      width: '600px',
      height: 'auto',
      disableClose: false,
      data: {
        tripId: this.tripId,
        cityId: this.cityId,
        isUpdate: true,
        currentTransportation: this.currentTransportation,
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
