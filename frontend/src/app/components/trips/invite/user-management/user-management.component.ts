import { Component, Inject, Input, OnDestroy, OnInit } from '@angular/core';
import { Clipboard } from '@angular/cdk/clipboard';
import {
  MAT_DIALOG_DATA,
  MatDialogClose,
  MatDialogContent,
  MatDialogTitle,
} from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { TripDto } from '../../../../dtos/TripDto';
import { NgForOf, NgIf } from '@angular/common';
import { TripService } from '../../../../services/trip.service';
import { HttpErrorHandler } from '../../../../shared/http-error-handler.service';
import { TripTokenDto } from '../../../../dtos/TripTokenDto';
import { UserInfoDto } from '../../../../dtos/UserInfoDto';
import { MatIcon } from '@angular/material/icon';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { DeleteConfirmationModalComponent } from '../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { DateFormat } from '../../../../shared/format-date';
import { ToastrService } from 'ngx-toastr';
import { Subscription } from 'rxjs';
import { TripNotificationService } from '../../../../services/trip-notification.service';
import {
  TripNotification,
  TripNotificationTarget,
  TripNotificationType,
} from '../../../../dtos/TripNotification';

@Component({
  selector: 'app-invite-control',
  imports: [
    MatDialogTitle,
    MatDialogContent,
    MatDialogClose,
    MatButtonModule,
    NgIf,
    NgForOf,
    MatIcon,
  ],
  templateUrl: './user-management.component.html',
  styleUrl: './user-management.component.scss',
})
export class UserManagementComponent implements OnInit, OnDestroy {
  @Input() trip: TripDto;

  readonly basePath: string = window.location.origin + '/#/trips/invite/';
  link: string;
  linkExists: boolean;
  expiration: Date;
  participants: UserInfoDto[];
  private subscription: Subscription;

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: { trip: TripDto },
    private readonly tripService: TripService,
    private readonly errorHandler: HttpErrorHandler,
    private readonly clipboard: Clipboard,
    private readonly modalService: NgbModal,
    private readonly toastr: ToastrService,
    private readonly notificationService: TripNotificationService,
  ) {}

  ngOnInit() {
    this.trip = this.data.trip;
    this.retrieveInviteToken();
    this.retrieveParticipants();
    this.subscription = this.notificationService
      .notifications()
      .subscribe(notification => this.handleNotification(notification));
    console.log(this.subscription);
  }

  ngOnDestroy(): void {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
  }

  onBoxClick() {
    if (this.linkExists) {
      this.copyLink();
    } else if (this.trip.isOwner) {
      this.generateLink();
    }
  }

  generateLink() {
    this.tripService.createInviteToken(this.trip.id).subscribe({
      next: data => {
        this.passInviteData(data);

        this.toastr.success('Generated new invite link');
      },
      error: err => {
        this.errorHandler.handleError('Creation of link failed', err);
      },
    });
  }

  copyLink() {
    if (this.linkExists) {
      this.clipboard.copy(this.link);
      this.toastr.success('Link copied to clipboard');
    }
  }

  deleteParticipant(id: number) {
    const confirmDialog = this.modalService.open(DeleteConfirmationModalComponent);
    confirmDialog.componentInstance.title = 'Remove participant';
    confirmDialog.componentInstance.message =
      'Are you sure you want to remove this participant from the trip?';
    confirmDialog.componentInstance.actionButton = 'Remove';
    confirmDialog.result.then(result => {
      if (result === 'delete') {
        this.tripService.deleteParticipantOfTrip(this.trip.id, id).subscribe({
          next: _ => {
            this.retrieveParticipants();
          },
          error: err => {
            this.errorHandler.handleError('Could not remove the participant', err);
          },
        });
      }
    });
  }

  private retrieveInviteToken() {
    this.tripService.getInviteToken(this.trip.id).subscribe({
      next: data => this.passInviteData(data),
      error: err => {
        if (err.status !== 404) {
          this.errorHandler.handleError('Retrieval of link failed', err);
        }
        this.passInviteData({ token: '', validUntil: null });
      },
    });
  }

  private retrieveParticipants() {
    this.tripService.getParticipantsOfTrip(this.trip.id).subscribe({
      next: data => (this.participants = data),
      error: err => this.errorHandler.handleError('Retrieval of participants failed', err),
    });
  }

  private passInviteData(data: TripTokenDto) {
    this.link = this.basePath + data.token;
    this.expiration = new Date(data.validUntil);
    this.linkExists = !!data.token;
  }

  protected readonly DateFormat = DateFormat;

  private handleNotification(notification: TripNotification) {
    console.log(notification);
    if (notification.target === TripNotificationTarget.USERS) {
      if (
        notification.type == TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.retrieveInviteToken();
        this.retrieveParticipants();
      }
    }
  }
}
