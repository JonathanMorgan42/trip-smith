import { Component, Inject, Input, OnInit } from '@angular/core';
import { Clipboard } from '@angular/cdk/clipboard';
import {
  MAT_DIALOG_DATA,
  MatDialogClose,
  MatDialogContent,
  MatDialogTitle,
} from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { TripDto } from '../../../../dtos/TripDto';
import { DatePipe, NgForOf, NgIf } from '@angular/common';
import { TripService } from '../../../../services/trip.service';
import { HttpErrorHandler } from '../../../../shared/http-error-handler.service';
import { TripTokenDto } from '../../../../dtos/TripTokenDto';
import { UserInfoDto } from '../../../../dtos/UserInfoDto';
import { MatIcon } from '@angular/material/icon';

@Component({
  selector: 'app-invite-control',
  imports: [
    MatDialogTitle,
    MatDialogContent,
    MatDialogClose,
    MatButtonModule,
    NgIf,
    DatePipe,
    NgForOf,
    MatIcon,
  ],
  templateUrl: './user-management.component.html',
  styleUrl: './user-management.component.scss',
})
export class UserManagementComponent implements OnInit {
  @Input() trip: TripDto;

  readonly basePath: string = window.location.origin + '/#/trips/invite/';
  link: string;
  linkExists: boolean;
  expiration: Date;
  participants: UserInfoDto[];

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: { trip: TripDto },
    private readonly tripService: TripService,
    private readonly errorHandler: HttpErrorHandler,
    private readonly clipboard: Clipboard,
  ) {}

  ngOnInit() {
    this.trip = this.data.trip;
    this.tripService.getInviteToken(this.trip.id).subscribe({
      next: data => this.passInviteData(data),
      error: err => {
        if (err.status !== 404) {
          this.errorHandler.handleError('Retrieval of link failed', err);
        }
        this.passInviteData({ token: '', validUntil: null });
      },
    });
    this.retrieveParticipants();
  }

  generateLink() {
    this.tripService.createInviteToken(this.trip.id).subscribe({
      next: data => {
        this.passInviteData(data);
      },
      error: err => {
        this.errorHandler.handleError('Creation of link failed', err);
      },
    });
  }

  copyLink() {
    if (this.linkExists) {
      this.clipboard.copy(this.link);
    }
  }

  deleteParticipant(id: number) {
    this.tripService.deleteParticipantOfTrip(this.trip.id, id).subscribe({
      next: _ => {
        this.retrieveParticipants();
      },
      error: err => {
        this.errorHandler.handleError('Could not remove the participant', err);
      },
    });
  }

  private retrieveParticipants() {
    this.tripService.getParticipantsOfTrip(this.trip.id).subscribe({
      next: data => (this.participants = data),
      error: err => this.errorHandler.handleError('Retrieval of link failed', err),
    });
  }

  private passInviteData(data: TripTokenDto) {
    this.link = this.basePath + data.token;
    this.expiration = new Date(data.validUntil);
    this.linkExists = !!data.token;
  }
}
