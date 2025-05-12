import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { filter, Observable, throwError } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import { TripCreateDto } from '../dtos/TripCreateDto';
import { TripDto } from '../dtos/TripDto';
import { environment } from '../../environments/environment';
import { Globals } from '../global/globals';
import { UserService } from './user.service';

@Injectable({
  providedIn: 'root',
})
export class TripService {
  private readonly apiUrl = this.globals.backendUri + `/trips`;

  constructor(
    private http: HttpClient,
    private globals: Globals,
    private user: UserService,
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
    return this.user.getAuthStateSubject().pipe(
      filter(token => token != null),
      switchMap(token =>
        this.http
          .get<TripDto>(`${this.apiUrl}/${id}`, {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          })
          .pipe(catchError(this.handleError)),
      ),
    );
  }

  /**
   * Updates a trip with the given data
   * @param trip Trip-Data for the trip to be updated with
   */
  updateTrip(trip: TripDto) {
    return this.user.getAuthStateSubject().pipe(
      filter(token => token != null),
      switchMap(token =>
        this.http
          .put<TripDto>(
            `${this.apiUrl}/${trip.id}`,
            { name: trip.name, startDate: trip.startDate, endDate: trip.endDate },
            { headers: { Authorization: `Bearer ${token}` } },
          )
          .pipe(catchError(err => throwError(() => err.error))),
      ),
    );
  }
}
