import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TripService } from '../../../../../services/trip.service';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { CityComponent } from '../city/city.component';
import { MatDialog } from '@angular/material/dialog';
import { DocumentsDialogComponent } from '../../../documents-dialog/documents-dialog.component';
import { DocumentsService } from '../../../../../services/documents.service';

@Component({
  selector: 'app-country',
  standalone: true,
  imports: [CommonModule, CityComponent],
  templateUrl: './country.component.html',
  styleUrls: ['./country.component.scss'],
})
export class CountryComponent implements OnInit {
  locations: LocationDto[] = [];
  tripId: number;
  readonly dialog = inject(MatDialog);

  constructor(
    private readonly trips: TripService,
    private readonly route: ActivatedRoute,
    private readonly toastr: ToastrService,
    private readonly router: Router,
  ) {}

  ngOnInit() {
    this.fetchLocations();
  }

  fetchLocations() {
    this.tripId = this.route.snapshot.params['id'];
    this.trips.getAllLocationsOfTripById(this.tripId).subscribe({
      next: locations => {
        this.locations = locations;
        console.log(locations);
      },
      error: err => {
        this.toastr.error('The trip could not be found');
        this.router.navigate(['/trips/list']);
      },
    });
  }

  handleDocumentClick() {
    console.log('Document clicked for country:');
  }

  handleFolderClick() {
    console.log('Folder clicked');
    // folder click logic here
  }

  onCityUpdated() {
    this.fetchLocations();
  }
}
