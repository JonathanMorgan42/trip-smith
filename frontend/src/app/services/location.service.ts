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
      city: this.findCityFromAddressComponents(addressComponents),
      postalCode: this.findAddressComponent(addressComponents, 'postal_code'),
      formattedAddress: geocodeResult.formatted_address,
      locationName,
      startDate,
      endDate,
      type: this.determineLocationType(addressComponents),
    };
  }

  private findCityFromAddressComponents(
    components: google.maps.GeocoderAddressComponent[],
  ): string | undefined {
    // Priority order for city extraction - check most specific first
    const cityTypes = [
      'locality', // Standard city (most common globally)
      'postal_town', // UK postal towns (like "London")
      'sublocality_level_1', // Major subdivision of city
      'sublocality', // General subdivision
      'administrative_area_level_3', // Small administrative area (sometimes used for cities)
      'administrative_area_level_4', // Even smaller administrative area
      'administrative_area_level_5', // Smallest administrative area
    ];

    // Try each type in priority order
    for (const cityType of cityTypes) {
      const city = this.findAddressComponent(components, cityType);
      if (city) {
        return city;
      }
    }

    // Fallback: look for any political division that might be a city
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

  private determineLocationType(
    addressComponents: google.maps.GeocoderAddressComponent[],
  ): LocationType {
    // Handle null/undefined/empty address components
    if (!addressComponents || addressComponents.length === 0) {
      return LocationType.PLACE;
    }

    const allTypes = addressComponents.reduce((acc, comp) => {
      // Handle cases where comp.types might be null/undefined
      if (comp && comp.types && Array.isArray(comp.types)) {
        return [...acc, ...comp.types];
      }
      return acc;
    }, [] as string[]);

    // If no types found at all, default to PLACE
    if (allTypes.length === 0) {
      return LocationType.PLACE;
    }

    const placeCharacteristics = [
      // Street address components
      'street_number',
      'route',
      'intersection',
      'premise',
      'subpremise',
      'street_address',

      // Specific establishments and POIs
      'establishment',
      'point_of_interest',
      'natural_feature',
      'park',

      // Transportation
      'airport',
      'train_station',
      'transit_station',
      'bus_station',
      'subway_station',

      // Specific venue types
      'amusement_park',
      'aquarium',
      'art_gallery',
      'bakery',
      'bank',
      'bar',
      'beauty_salon',
      'bicycle_store',
      'book_store',
      'bowling_alley',
      'cafe',
      'campground',
      'car_dealer',
      'car_rental',
      'car_repair',
      'car_wash',
      'casino',
      'cemetery',
      'church',
      'city_hall',
      'clothing_store',
      'convenience_store',
      'courthouse',
      'dentist',
      'department_store',
      'doctor',
      'drugstore',
      'electrician',
      'electronics_store',
      'embassy',
      'fire_station',
      'florist',
      'funeral_home',
      'furniture_store',
      'gas_station',
      'gym',
      'hair_care',
      'hardware_store',
      'hindu_temple',
      'home_goods_store',
      'hospital',
      'insurance_agency',
      'jewelry_store',
      'laundry',
      'lawyer',
      'library',
      'light_rail_station',
      'liquor_store',
      'local_government_office',
      'locksmith',
      'lodging',
      'meal_delivery',
      'meal_takeaway',
      'mosque',
      'movie_rental',
      'movie_theater',
      'moving_company',
      'museum',
      'night_club',
      'painter',
      'pet_store',
      'pharmacy',
      'physiotherapist',
      'plumber',
      'police',
      'post_office',
      'primary_school',
      'real_estate_agency',
      'restaurant',
      'roofing_contractor',
      'rv_park',
      'school',
      'secondary_school',
      'shoe_store',
      'shopping_mall',
      'spa',
      'stadium',
      'storage',
      'store',
      'supermarket',
      'synagogue',
      'taxi_stand',
      'tourist_attraction',
      'travel_agency',
      'university',
      'veterinary_care',
      'zoo',
    ];

    const cityCharacteristics = [
      'locality',
      'sublocality',
      'sublocality_level_1',
      'sublocality_level_2',
      'sublocality_level_3',
      'sublocality_level_4',
      'sublocality_level_5',
      'administrative_area_level_3',
      'administrative_area_level_4',
      'administrative_area_level_5',
      'postal_town',
      'ward',
    ];

    const countryCharacteristics = [
      'country',
      'administrative_area_level_1', // State/Province level
      'administrative_area_level_2', // County level
    ];

    const hasPlaceCharacteristics = placeCharacteristics.some(type => allTypes.includes(type));
    const hasCityCharacteristics = cityCharacteristics.some(type => allTypes.includes(type));
    const hasCountryCharacteristics = countryCharacteristics.some(type => allTypes.includes(type));

    if (allTypes.includes('establishment') || allTypes.includes('point_of_interest')) {
      return LocationType.PLACE;
    }

    if (hasPlaceCharacteristics) {
      return LocationType.PLACE;
    }

    if (hasCityCharacteristics && !hasPlaceCharacteristics) {
      return LocationType.CITY;
    }

    if (hasCountryCharacteristics && !hasCityCharacteristics && !hasPlaceCharacteristics) {
      return LocationType.COUNTRY;
    }

    // remote locations treated like places
    const hasPlusCodeOnly = allTypes.every(type => ['plus_code', 'geocode'].includes(type));
    if (hasPlusCodeOnly) {
      return LocationType.PLACE;
    }

    if (hasCountryCharacteristics && !hasCityCharacteristics && !hasPlaceCharacteristics) {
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
