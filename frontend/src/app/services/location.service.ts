import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { TripCreateDto } from '../dtos/TripCreateDto';
import { TripDto } from '../dtos/TripDto';
import { Globals } from '../global/globals';
import { UserService } from './user.service';
import { NoteDto } from '../dtos/NoteDto';
import { LocationDto } from '../dtos/LocationDto';

@Injectable({
  providedIn: 'root',
})
export class LocationService {
  private readonly apiUrl = this.globals.backendUri + `/locations`;

  constructor(
    private readonly http: HttpClient,
    private readonly globals: Globals,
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
      .put<NoteDto>(`${this.apiUrl}/${id}/note`, note)
      .pipe(catchError(this.handleError));
  }

  receiveNote(id: number): Observable<NoteDto> {
    return this.http.get<NoteDto>(`${this.apiUrl}/${id}/note`).pipe(catchError(this.handleError));
  }
}
