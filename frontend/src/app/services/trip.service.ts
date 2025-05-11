import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { TripCreateDto } from '../dtos/TripCreateDto';
import { TripDto } from '../dtos/TripDto';
import { environment } from '../../environments/environment';
import { Globals } from '../global/globals';

@Injectable({
  providedIn: 'root',
})
export class TripService {
  private readonly apiUrl = this.globals.backendUri + `/trips`;

  constructor(
    private http: HttpClient,
    private globals: Globals,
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
}
