import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpEvent, HttpEventType } from '@angular/common/http';
import { map, Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { TripCreateDto } from '../dtos/TripCreateDto';
import { TripDto } from '../dtos/TripDto';
import { Globals } from '../global/globals';
import { NoteDto } from '../dtos/NoteDto';
import { LocationDto } from '../dtos/LocationDto';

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
    return this.http.post<TripDto>(this.apiUrl, tripData).pipe(catchError(this.handleError));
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

  getTripById(id: number) {
    return this.http.get<TripDto>(`${this.apiUrl}/${id}`, {}).pipe(catchError(this.handleError));
  }

  /**
   * Updates a trip with the given data
   * @param trip Trip-Data for the trip to be updated with
   */
  updateTrip(trip: TripDto) {
    return this.http
      .put<TripDto>(`${this.apiUrl}/${trip.id}`, {
        name: trip.name,
        startDate: trip.startDate,
        endDate: trip.endDate,
      })
      .pipe(catchError(err => throwError(() => err.error)));
  }

  getAllTrips(): Observable<TripDto[]> {
    return this.http.get<TripDto[]>(`${this.apiUrl}/my-trips`).pipe(catchError(this.handleError));
  }

  getAllLocationsOfTripById(id: number): Observable<LocationDto[]> {
    return this.http
      .get<LocationDto[]>(`${this.apiUrl}/${id}/locations`)
      .pipe(catchError(this.handleError));
  }

  deleteTrip(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(catchError(this.handleError));
  }

  uploadDocument(id: number, file: File): Observable<{ progress: number; body?: any }> {
    const url = `${this.apiUrl}/${id}/documents`;
    const form = new FormData();
    form.append('document', file, file.name);

    return this.http
      .post<any>(url, form, {
        reportProgress: true,
        observe: 'events',
      })
      .pipe(
        map((event: HttpEvent<any>) => {
          switch (event.type) {
            case HttpEventType.Sent:
              return { progress: 0, complete: false };
            case HttpEventType.UploadProgress:
              const pct = Math.round(100 * (event.loaded / (event.total ?? 1)));
              return { progress: pct, complete: false };
            case HttpEventType.Response:
              return { progress: 100, complete: true };
            default:
              return { progress: 0, complete: true };
          }
        }),
      );
  }

  setNote(id: number, note: NoteDto): Observable<NoteDto> {
    return this.http
      .put<NoteDto>(`${this.apiUrl}/${id}/note`, note)
      .pipe(catchError(this.handleError));
  }

  receiveNote(id: number): Observable<NoteDto> {
    return this.http.get<NoteDto>(`${this.apiUrl}/${id}/note`).pipe(catchError(this.handleError));
  }
}
