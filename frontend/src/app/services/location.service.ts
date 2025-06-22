import { NoteDto } from '../dtos/NoteDto';
import { catchError } from 'rxjs/operators';
import { Injectable } from '@angular/core';
import { LocationCreateDto } from '../dtos/LocationCreateDto';
import { LocationDto } from '../dtos/LocationDto';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Globals } from '../global/globals';
import { map, Observable, of, throwError } from 'rxjs';
import { LocationType } from '../dtos/LocationType';

@Injectable({
  providedIn: 'root',
})
export class LocationService {
  private readonly apiUrl = this.globals.backendUri;
  private cityOverrides: { [key: string]: string } | null = null;
  private readonly CITY_OVERRIDES_PATH = 'assets/city-overrides.json';

  constructor(
    private http: HttpClient,
    private globals: Globals,
  ) {
    this.loadCityOverrides().subscribe({
      next: () => console.log('City overrides initialized successfully'),
      error: (err) => console.error('Failed to initialize city overrides', err)
    });
  }

  private loadCityOverrides(): Observable<void> {
    // If the data is already loaded, return an observable that immediately completes
    if (this.cityOverrides) {
      return of(undefined);
    }
    // Otherwise, fetch the JSON file
    return this.http.get<{ [key: string]: string }>(this.CITY_OVERRIDES_PATH).pipe(
      map(data => {
        this.cityOverrides = data;
      }),
      catchError(error => {
        // Initialize as empty object to prevent repeated load attempts on error
        // and allow the application to continue without overrides
        this.cityOverrides = {};
        return of(undefined);
      })
    );
  }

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
            // Handle remote locations with minimal data
            const basicLocationDto = this.createBasicLocation(
              event.latLng!,
              locationName,
              startDate,
              endDate,
            );
            this.saveLocation(tripId, basicLocationDto, observer);
          }
        })
        .catch(error => {
          console.error('Geocoding failed:', error);
          // Still create location with coordinates only
          const basicLocationDto = this.createBasicLocation(
            event.latLng!,
            locationName,
            startDate,
            endDate,
          );
          this.saveLocation(tripId, basicLocationDto, observer);
        });
    });
  }

  private createBasicLocation(
    latLng: google.maps.LatLng,
    locationName: string,
    startDate: Date,
    endDate: Date,
  ): LocationCreateDto {
    return {
      latitude: latLng.lat(),
      longitude: latLng.lng(),
      country: undefined,
      city: undefined,
      postalCode: undefined,
      formattedAddress: `${latLng.lat().toFixed(6)}, ${latLng.lng().toFixed(6)}`,
      locationName: locationName || 'Remote Location',
      startDate,
      endDate,
      type: LocationType.PLACE,
    };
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
      city: this.findCityFromAddressComponents(geocodeResult, addressComponents),
      postalCode: this.findAddressComponent(addressComponents, 'postal_code'),
      formattedAddress: geocodeResult.formatted_address,
      locationName,
      startDate,
      endDate,
      type: LocationType.PLACE,
    };
  }

  private findCityFromAddressComponents(
    geocode: google.maps.GeocoderResult,
    components: google.maps.GeocoderAddressComponent[]
  ): string | undefined {

    if (this.cityOverrides) {
      const lowerFormattedAddress = geocode.formatted_address.toLowerCase();
      for (const key in this.cityOverrides) {
        if (lowerFormattedAddress.includes(key.toLowerCase())) {
          return this.cityOverrides[key];
        }
      }
    }

    const cityTypes = [
      'locality', // Standard city (most common globally)
      'postal_town', // UK postal towns (like "London")
      'sublocality_level_1', // Major subdivision of city
      'sublocality', // General subdivision
      'administrative_area_level_3', // Small administrative area (sometimes used for cities)
      'administrative_area_level_4', // Even smaller administrative area
      'administrative_area_level_5', // Smallest administrative area
    ];

    for (const cityType of cityTypes) {
      const city = this.findAddressComponent(components, cityType);
      if (city) {
        return city;
      }
    }

    const fallbackCity = components.find(
      comp =>
        comp.types.includes('political') &&
        !comp.types.includes('country') &&
        !comp.types.includes('administrative_area_level_1') && // Not state/province
        !comp.types.includes('administrative_area_level_2') && // Not county
        comp.long_name &&
        comp.long_name.length > 0,
    );

    if (fallbackCity) {
      return fallbackCity.long_name;
    }

    return undefined;
  }

  private findAddressComponent(
    components: google.maps.GeocoderAddressComponent[],
    type: string,
  ): string | undefined {
    return components.find(component => component.types.includes(type))?.long_name;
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
