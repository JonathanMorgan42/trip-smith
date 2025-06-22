import { Component, EventEmitter, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { FormsModule } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { Observable, of, Subscription, switchMap } from 'rxjs';
import { HttpErrorHandler } from '../../../../../shared/http-error-handler.service';
import { MatIcon } from '@angular/material/icon';
import { NoteService } from '../../../../../services/note.service';
import { NoteLockDto } from '../../../../../dtos/NoteLockDto';
import { MatTooltip } from '@angular/material/tooltip';
import { TripNotificationService } from '../../../../../services/trip-notification.service';
import {
  TripNotification,
  TripNotificationTarget,
  TripNotificationType,
} from '../../../../../dtos/TripNotification';

@Component({
  selector: 'app-note-view',
  templateUrl: './note-view.component.html',
  styleUrls: ['./note-view.component.scss', '../../../style.scss'],
  standalone: true,
  imports: [CommonModule, FormsModule, MatIcon, MatTooltip],
})
export class NoteViewComponent implements OnInit, OnDestroy {
  readOnly = false;
  originalContent = '';
  note: NoteDto = {
    content: '',
  };
  noteLock?: NoteLockDto;
  name = 'Trip';
  isDragging = false;
  offsetX = 0;
  offsetY = 0;
  position = { x: 100, y: 100 };
  readonly onMouseMoveBound = this.onMouseMove.bind(this);
  readonly onMouseUpBound = this.onMouseUp.bind(this);
  readonly maxCharacters = 10000;
  subscription: Subscription;
  @Input() noteParentId!: number;
  @Input() saveNote!: (note: NoteDto) => Observable<NoteDto>;
  @Input() fetchNote!: () => Observable<NoteDto>;
  @Input() deleteNote!: () => void;
  @Output() close = new EventEmitter();
  @Output() updateNoteContent = new EventEmitter();

  constructor(
    private toastr: ToastrService,
    private readonly errorHandler: HttpErrorHandler,
    private readonly noteService: NoteService,
    private readonly notificationService: TripNotificationService,
  ) {}

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
    if (!this.readOnly) {
      this.noteService.unlockNote(this.note.id).subscribe();
    }
  }

  ngOnInit() {
    this.receiveNote();
    this.subscription = this.notificationService
      .notifications()
      .subscribe(notification => this.handleTripNotification(notification));
  }

  onMouseDown(event: MouseEvent): void {
    const target = event.target as HTMLElement;
    if (target.classList.contains('not-draggable')) {
      return;
    }
    this.isDragging = true;
    this.offsetX = event.clientX - this.position.x;
    this.offsetY = event.clientY - this.position.y;

    document.addEventListener('mousemove', this.onMouseMoveBound);
    document.addEventListener('mouseup', this.onMouseUpBound);
  }

  onMouseMove(event: MouseEvent): void {
    if (this.isDragging) {
      this.position.x = event.clientX - this.offsetX;
      this.position.y = event.clientY - this.offsetY;
    }
  }

  onMouseUp(): void {
    this.isDragging = false;

    document.removeEventListener('mousemove', this.onMouseMoveBound);
    document.removeEventListener('mouseup', this.onMouseUpBound);
  }

  get styles() {
    return {
      left: `${this.position.x}px`,
      top: `${this.position.y}px`,
    };
  }

  onCreateEditSubmit() {
    this.note.content = this.note.content === '' ? null : this.note.content;
    this.saveNote(this.note).subscribe({
      next: response => {
        this.noteService.unlockNote(response.id).subscribe();
        if (this.note.content === null) {
          this.toastr.info('Note was set to empty note');
          this.close.emit();
        } else {
          this.toastr.success('Note was updated successfully');
          this.readOnly = true;
        }
        this.updateNoteContent.emit(this.note);
      },
      error: error => {
        this.errorHandler.handleError('Updating note failed', error);
      },
    });
  }

  receiveNote() {
    this.fetchNote().subscribe({
      next: response => {
        this.note = response;
        this.originalContent = this.note.content;
        this.updateNoteContent.emit(this.note);
        this.fetchNoteLock();
      },
      error: error => {
        this.errorHandler.handleError('Receiving note failed', error);
      },
    });
  }

  private fetchNoteLock() {
    this.noteService
      .isLockedForUser(this.note.id)
      .pipe(
        switchMap(isLocked => (isLocked ? this.noteService.getLock(this.note.id) : of(undefined))),
      )
      .subscribe(noteLock => (this.noteLock = noteLock));
  }

  private handleTripNotification(notification: TripNotification) {
    if (notification.target === TripNotificationTarget.NOTE) {
      if (
        notification.type === TripNotificationType.LOCK ||
        notification.type === TripNotificationType.UNLOCK
      ) {
        this.fetchNoteLock();
      }
      if (
        notification.type == TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.receiveNote();
      }
    }
  }

  cancelEdit() {
    this.readOnly = true;
    this.note.content = this.originalContent;
    this.noteService.unlockNote(this.note.id).subscribe();
  }

  enterEdit() {
    this.readOnly = false;
    this.noteService.lockNote(this.note.id).subscribe({
      next: () => (this.readOnly = false),
      error: () => this.toastr.error('Edit note failed, try again later'),
    });
  }
}
