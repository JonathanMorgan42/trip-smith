import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { Globals } from '../global/globals';

import { TransportationCreateDto } from '../dtos/TransportationCreateDto';
import { TransportationDto } from '../dtos/TransportationDto';
import { catchError } from 'rxjs/operators';
import { NoteDto } from '../dtos/NoteDto';
import { TransportationUpdateDto } from '../dtos/TransportationUpdateDto';

@Injectable({
  providedIn: 'root',
})
export class TransportationService {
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

  createTransportation(
    tripId: number,
    transportationCreate: TransportationCreateDto,
  ): Observable<TransportationDto> {
    return this.http.post<TransportationDto>(
      `${this.globals.backendUri}/trips/${tripId}/transportations`,
      transportationCreate,
    );
  }

  updateTransportation(
    transportId: number,
    transportationUpdate: TransportationUpdateDto,
  ): Observable<TransportationDto> {
    return this.http.put<TransportationDto>(
      `${this.globals.backendUri}/transportations/${transportId}`,
      transportationUpdate,
    );
  }

  getTransportationsByTripId(tripId: number): Observable<TransportationDto[]> {
    return this.http.get<TransportationDto[]>(
      `${this.globals.backendUri}/trips/${tripId}/transportations`,
    );
  }

  deleteTransportation(transportId: number): Observable<void> {
    return this.http.delete<void>(`${this.globals.backendUri}/transportations/${transportId}`);
  }

  setNote(id: number, note: NoteDto): Observable<NoteDto> {
    return this.http
      .put<NoteDto>(`${this.globals.backendUri}/transportations/${id}/note`, note)
      .pipe(catchError(this.handleError));
  }

  receiveNote(id: number): Observable<NoteDto> {
    return this.http
      .get<NoteDto>(`${this.globals.backendUri}/transportations/${id}/note`)
      .pipe(catchError(this.handleError));
  }
}
