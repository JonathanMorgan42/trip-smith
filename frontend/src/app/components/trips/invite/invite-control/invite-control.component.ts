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
import { DatePipe, NgIf } from '@angular/common';
import { TripService } from '../../../../services/trip.service';
import { HttpErrorHandler } from '../../../../shared/http-error-handler.service';
import { catchError } from 'rxjs/operators';
import { HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { TripTokenDto } from '../../../../dtos/TripTokenDto';

@Component({
  selector: 'app-invite-control',
  imports: [MatDialogTitle, MatDialogContent, MatDialogClose, MatButtonModule, NgIf, DatePipe],
  templateUrl: './invite-control.component.html',
  styleUrl: './invite-control.component.scss',
})
export class InviteControlComponent implements OnInit {
  @Input() trip: TripDto;

  readonly basePath: string = window.location.origin + '/#/trips/invite/';
  link: string;
  linkExists: boolean;
  expiration: Date;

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
        if (err.status === 404) {
          this.passInviteData({ token: '', validUntil: null });
        } else {
          this.errorHandler.handleError('Retrieval of link failed', err);
        }
      },
    });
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

  private passInviteData(data: TripTokenDto) {
    this.link = this.basePath + data.token;
    this.expiration = new Date(data.validUntil);
    this.linkExists = !!data.token;
  }
}
