import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { LocationCreateDto } from '../dtos/LocationCreateDto';
import { LocationDto } from '../dtos/LocationDto';
import { Globals } from '../global/globals';
import { LocationType } from '../dtos/LocationType';
import { catchError } from 'rxjs/operators';

@Injectable({
  providedIn: 'root',
})
export class LocationService {
  private readonly apiUrl = this.globals.backendUri + `/locations`;
  private locations = new BehaviorSubject<LocationDto[]>([]);

  constructor(
    private http: HttpClient,
    private globals: Globals,
  ) {}

  createLocation(event: google.maps.MapMouseEvent): Observable<LocationDto> | null {
    if (event.latLng) {
      const geocoder = new google.maps.Geocoder();

      return new Observable<LocationDto>(observer => {
        geocoder
          .geocode({
            location: {
              lat: event.latLng.lat(),
              lng: event.latLng.lng(),
            },
          })
          .then(response => {
            if (response.results[0]) {
              const addressComponents = response.results[0].address_components;

              const country = addressComponents.find(component =>
                component.types.includes('country'),
              )?.long_name;

              const city = addressComponents.find(component =>
                component.types.includes('locality'),
              )?.long_name;

              const postalCode = addressComponents.find(component =>
                component.types.includes('postal_code'),
              )?.long_name;

              const formattedAddress = response.results[0].formatted_address;

              let type = LocationType.COUNTRY;
              if (addressComponents.some(comp => comp.types.includes('street_number'))) {
                type = LocationType.PLACE;
              } else if (addressComponents.some(comp => comp.types.includes('locality'))) {
                type = LocationType.CITY;
              } else if (addressComponents.some(comp => comp.types.includes('country'))) {
                type = LocationType.COUNTRY;
              }

              const locationCreate: LocationCreateDto = {
                tripId: 1,
                latitude: event.latLng.lat(),
                longitude: event.latLng.lng(),
                country,
                city,
                postalCode,
                formattedAddress,
                type,
              };

              this.http
                .post<LocationDto>(this.apiUrl, locationCreate)
                .pipe(
                  catchError(error => {
                    console.error('Location creation error:', error);
                    console.log('Payload sent:', locationCreate);
                    throw error;
                  }),
                )
                .subscribe({
                  next: result => observer.next(result),
                  error: error => observer.error(error),
                  complete: () => observer.complete(),
                });
            } else {
              observer.error('No results found');
            }
          })
          .catch(error => {
            console.error('Geocoding failed:', error);
            observer.error(error);
          });
      });
    }
    return null;
  }

  getLocations(): Observable<LocationDto[]> {
    return this.locations.asObservable();
  }
}
