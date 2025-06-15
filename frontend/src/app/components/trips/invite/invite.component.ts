import { Component, OnInit } from '@angular/core';
import { NgIf } from '@angular/common';
import { TripService } from '../../../services/trip.service';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';

@Component({
  selector: 'app-invite',
  imports: [],
  templateUrl: './invite.component.html',
  styleUrl: './invite.component.scss',
})
export class InviteComponent implements OnInit {
  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private tripService: TripService,
    private toastr: ToastrService,
    private errorHandler: HttpErrorHandler,
  ) {}

  ngOnInit() {
    const token = this.route.snapshot.paramMap.get('token');
    if (token) {
      this.tripService.processInviteToken(token).subscribe({
        next: id => {
          this.toastr.success('Trip was joined successfully');
          this.router.navigate(['/trips', id, 'details']);
        },
        error: err => {
          this.errorHandler.handleError('Could not join trip', err);
          this.router.navigate(['/trips']);
        },
      });
    } else {
      this.router.navigate(['/trips']);
    }
  }
}
