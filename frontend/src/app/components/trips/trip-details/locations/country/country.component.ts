import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TripService } from '../../../../../services/trip.service';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { CityComponent } from '../city/city.component';

@Component({
  selector: 'app-country',
  standalone: true,
  imports: [CommonModule, CityComponent],
  templateUrl: './country.component.html',
  styleUrls: ['./country.component.scss'],
})
export class CountryComponent implements OnInit {
  locations: LocationDto[] = [];

  constructor(
    private trips: TripService,
    private route: ActivatedRoute,
    private toastr: ToastrService,
    private router: Router,
  ) {}

  ngOnInit() {
    this.fetchLocations();
  }

  fetchLocations() {
    const id = this.route.snapshot.params['id'];
    this.trips.getAllLocationsOfTripById(id).subscribe({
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
    // document click logic here
  }

  handleFolderClick() {
    console.log('Folder clicked');
    // folder click logic here
  }

  onCityUpdated() {
    this.fetchLocations();
  }
}
