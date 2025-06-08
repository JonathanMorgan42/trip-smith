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

@Component({
  selector: 'app-invite-control',
  imports: [MatDialogTitle, MatDialogContent, MatDialogClose, MatButtonModule, NgIf, DatePipe],
  templateUrl: './invite-control.component.html',
  styleUrl: './invite-control.component.scss',
})
export class InviteControlComponent implements OnInit {
  @Input() trip: TripDto;
  loaded: boolean = false;

  basePath: string = window.location.origin + '/#/trips/invite/';
  link: string;
  linkExists: boolean;
  expiration: Date;

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: { trip: TripDto },
    private tripService: TripService,
    private errorHandler: HttpErrorHandler,
    private clipboard: Clipboard,
  ) {}

  ngOnInit() {
    this.trip = this.data.trip;
    console.log(this.trip);
    this.tripService.getInviteToken(this.trip.id).subscribe({
      next: data => {
        this.link = this.basePath + data.token;
        this.expiration = new Date(data.validUntil);
        this.linkExists = !!data.token;
        this.loaded = true;
        console.log(this.expiration.toISOString());
      },
      error: err => {
        this.errorHandler.handleError('Retrieval of link failed', err);
      },
    });
  }

  generateLink() {
    this.tripService.createInviteToken(this.trip.id).subscribe({
      next: data => {
        this.link = this.basePath + data.token;
        this.expiration = data.validUntil;
        this.linkExists = !!data.token;
        this.loaded = true;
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
}
