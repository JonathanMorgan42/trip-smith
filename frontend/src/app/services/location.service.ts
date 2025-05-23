import { NoteDto } from '../dtos/NoteDto';
import { catchError } from 'rxjs/operators';
import { Injectable } from '@angular/core';
import { LocationCreateDto } from '../dtos/LocationCreateDto';
import { LocationDto } from '../dtos/LocationDto';
import { HttpClient, HttpErrorResponse, HttpEvent, HttpEventType } from '@angular/common/http';
import { Globals } from '../global/globals';
import { map, Observable, throwError } from 'rxjs';
import { LocationType } from '../dtos/LocationType';

@Injectable({
  providedIn: 'root',
})
export class LocationService {
  private readonly apiUrl = this.globals.backendUri;

  constructor(
    private http: HttpClient,
    private globals: Globals,
  ) {}

  private handleError(error: HttpErrorResponse) {
    let errorMessage = 'An error occurred';
    if (error.error instanceof ErrorEvent) {
      errorMessage = error.error.message;
    } else {
      errorMessage = `Error Code: ${error.status}\nMessage: ${error.message}`;
    }
    return throwError(() => errorMessage);
  }

  setNote(id: number, note: NoteDto): Observable<NoteDto> {
    return this.http
      .put<NoteDto>(`${this.apiUrl}/locations/${id}/note`, note)
      .pipe(catchError(this.handleError));
  }

  receiveNote(id: number): Observable<NoteDto> {
    return this.http
      .get<NoteDto>(`${this.apiUrl}/locations/${id}/note`)
      .pipe(catchError(this.handleError));
  }
  createLocation(
    event: google.maps.MapMouseEvent,
    tripId: number,
    startDate: Date,
    endDate: Date,
    locationName: string,
  ): Observable<LocationDto> | null {
    if (!event.latLng) {
      return null;
    }

    return new Observable<LocationDto>(observer => {
      this.geocodeLocation(event.latLng)
        .then(response => {
          if (response.results[0]) {
            const locationCreateDto = this.extractLocationDetails(
              response.results[0],
              event.latLng!,
              locationName,
              startDate,
              endDate,
            );

            this.saveLocation(tripId, locationCreateDto, observer);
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

  private async geocodeLocation(latLng: google.maps.LatLng): Promise<google.maps.GeocoderResponse> {
    const geocoder = new google.maps.Geocoder();
    return await geocoder.geocode({
      location: {
        lat: latLng.lat(),
        lng: latLng.lng(),
      },
    });
  }

  private extractLocationDetails(
    geocodeResult: google.maps.GeocoderResult,
    latLng: google.maps.LatLng,
    locationName: string,
    startDate: Date,
    endDate: Date,
  ): LocationCreateDto {
    const addressComponents = geocodeResult.address_components;

    return {
      latitude: latLng.lat(),
      longitude: latLng.lng(),
      country: this.findAddressComponent(addressComponents, 'country'),
      city: this.findAddressComponent(addressComponents, 'locality'),
      postalCode: this.findAddressComponent(addressComponents, 'postal_code'),
      formattedAddress: geocodeResult.formatted_address,
      locationName,
      startDate,
      endDate,
      type: this.determineLocationType(addressComponents),
    };
  }

  private findAddressComponent(
    components: google.maps.GeocoderAddressComponent[],
    type: string,
  ): string | undefined {
    return components.find(component => component.types.includes(type))?.long_name;
  }

  private determineLocationType(
    addressComponents: google.maps.GeocoderAddressComponent[],
  ): LocationType {
    const types = [
      'point_of_interest',
      'establishment',
      'tourist_attraction',
      'museum',
      'park',
      'stadium',
      'airport',
      'natural_feature',
      'street_number',
      'formatted_address',
    ];

    if (addressComponents.some(comp => types.some(type => comp.types.includes(type)))) {
      return LocationType.PLACE;
    }

    if (addressComponents.some(comp => comp.types.includes('locality'))) {
      return LocationType.CITY;
    }

    if (addressComponents.some(comp => comp.types.includes('country'))) {
      return LocationType.COUNTRY;
    }

    return LocationType.PLACE;
  }

  private saveLocation(tripId: number, locationCreate: LocationCreateDto, observer: any): void {
    this.http
      .post<LocationDto>(`${this.apiUrl}/trips/${tripId}/locations`, locationCreate)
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
  }

  deleteLocation(id: number): Observable<void> {
    return this.http
      .delete<void>(`${this.apiUrl}/locations/${id}`)
      .pipe(catchError(this.handleError));
  }

  updateLocation(id: number, toUpdate: LocationDto): Observable<LocationDto> {
    return this.http
      .put<LocationDto>(`${this.apiUrl}/locations/${id}`, toUpdate)
      .pipe(catchError(this.handleError));
  }
}
