import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { LocationCreateDto, LocationType } from '../dtos/LocationCreateDto';
import { LocationDto } from '../dtos/LocationDto';
import { Globals } from '../global/globals';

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

  createLocation(event: google.maps.MapMouseEvent) {
    if (event.latLng) {
      const locationCreate: LocationCreateDto = {
        tripId: 25,
        latitude: event.latLng.lat(),
        longitude: event.latLng.lng(),
        type: LocationType.COUNTRY,
      };

      return this.http.post<LocationDto>(this.apiUrl, locationCreate).pipe(
        tap(newLocation => {
          const currentLocations = this.locations.value;
          this.locations.next([...currentLocations, newLocation]);
        }),
      );
    }
    return null;
  }

  getLocations(): Observable<LocationDto[]> {
    return this.locations.asObservable();
  }
}
