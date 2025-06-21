import { Component, Input, OnDestroy, OnInit } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { NgIf } from '@angular/common';
import { NoteLockDto } from '../../../../../dtos/NoteLockDto';
import { MatTooltip } from '@angular/material/tooltip';
import { NoteService } from '../../../../../services/note.service';
import { Observable, of, Subscription, switchMap } from 'rxjs';
import {
  TripNotification,
  TripNotificationTarget,
  TripNotificationType,
} from '../../../../../dtos/TripNotification';
import { TripNotificationService } from '../../../../../services/trip-notification.service';
import { NoteDto } from '../../../../../dtos/NoteDto';

@Component({
  selector: 'app-note-preview',
  imports: [MatIcon, NgIf, MatTooltip],
  templateUrl: './note-preview.component.html',
  styleUrl: './note-preview.component.scss',
  standalone: true,
})
export class NotePreviewComponent implements OnInit, OnDestroy {
  @Input() openNoteView!: (openOnly: boolean, openEdit: boolean) => void;
  @Input() fetchNote: () => Observable<NoteDto>;
  @Input() deleteNote!: () => void;
  noteLock?: NoteLockDto;

  note?: NoteDto;

  subscription!: Subscription;
  private openTripNote: boolean = false;

  constructor(
    private readonly noteService: NoteService,
    private readonly notificationService: TripNotificationService,
  ) {}

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  ngOnInit(): void {
    this.fetchNote().subscribe(note => {
      this.note = note;
      this.fetchTripLock();
      this.subscription = this.notificationService
        .notifications()
        .subscribe(notification => this.handleTripNotification(notification));
    });
  }

  private fetchTripLock() {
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
        this.fetchTripLock();
      }

      if (
        notification.type === TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.fetchNote().subscribe(note => {
          console.log('update called');
          this.note = note;
          this.fetchTripLock();
        });
      }
    }
  }
}
