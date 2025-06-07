import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpEvent, HttpEventType } from '@angular/common/http';
import { map, Observable, of, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { TripCreateDto } from '../dtos/TripCreateDto';
import { TripDto } from '../dtos/TripDto';
import { Globals } from '../global/globals';
import { NoteDto } from '../dtos/NoteDto';
import { LocationDto } from '../dtos/LocationDto';
import { TripTokenDto } from '../dtos/TripTokenDto';

@Injectable({
  providedIn: 'root',
})
export class TripService {
  private readonly apiUrl = this.globals.backendUri + `/trips`;

  constructor(
    private readonly http: HttpClient,
    private readonly globals: Globals,
  ) {}

  createTrip(tripData: TripCreateDto): Observable<TripDto> {
    return this.http.post<TripDto>(this.apiUrl, tripData);
  }

  getTripById(id: number) {
    return this.http.get<TripDto>(`${this.apiUrl}/${id}`, {});
  }

  /**
   * Updates a trip with the given data
   * @param trip Trip-Data for the trip to be updated with
   */
  updateTrip(trip: TripDto) {
    return this.http.put<TripDto>(`${this.apiUrl}/${trip.id}`, {
      name: trip.name,
      startDate: trip.startDate,
      endDate: trip.endDate,
    });
  }

  getAllTrips(): Observable<TripDto[]> {
    return this.http.get<TripDto[]>(`${this.apiUrl}/my-trips`);
  }

  getLocations(tripId: number): Observable<LocationDto[]> {
    return this.http.get<LocationDto[]>(`${this.apiUrl}/${tripId}/locations`);
  }

  deleteTrip(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  setNote(id: number, note: NoteDto): Observable<NoteDto> {
    return this.http.put<NoteDto>(`${this.apiUrl}/${id}/note`, note);
  }

  receiveNote(id: number): Observable<NoteDto> {
    return this.http.get<NoteDto>(`${this.apiUrl}/${id}/note`);
  }

  createInviteToken(id: number): Observable<TripTokenDto> {
    return this.http.post<TripTokenDto>(`${this.apiUrl}/${id}/token`, {}).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          //Catches valid 404 errors
          return of({ token: '', validUntil: null });
        }
        return throwError(() => error);
      }),
    );
  }

  getInviteToken(id: number): Observable<TripTokenDto> {
    return this.http.get<TripTokenDto>(`${this.apiUrl}/${id}/token`).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          //Catches valid 404 errors
          return of({ token: '', validUntil: null });
        }
        return throwError(() => error);
      }),
    );
  }

  processInviteToken(token: string): Observable<number> {
    return this.http.post<number>(`${this.apiUrl}/invite/${token}`, {});
  }
}
