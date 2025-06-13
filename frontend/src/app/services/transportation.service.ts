import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';

import { TransportationCreateDto } from '../dtos/TransportationCreateDto';
import { TransportationDto } from '../dtos/TransportationDto';
import { catchError } from 'rxjs/operators';

@Injectable({
  providedIn: 'root',
})
export class TransportationService {
  constructor(
    private readonly http: HttpClient,
    private readonly globals: Globals,
  ) {}

  createTransportation(
    tripId: number,
    transportationCreate: TransportationCreateDto,
  ): Observable<TransportationDto> {
    return this.http
      .post<TransportationDto>(
        `${this.globals.backendUri}/trips/${tripId}/transportations`,
        transportationCreate,
      )
      .pipe(
        catchError(error => {
          console.error('Transportation creation error:', error);
          console.log('Payload sent:', transportationCreate);
          throw error;
        }),
      );
  }

  getTransportationsByTripId(tripId: number): Observable<TransportationDto[]> {
    return this.http
      .get<TransportationDto[]>(`${this.globals.backendUri}/trips/${tripId}/transportations`)
      .pipe(
        catchError(error => {
          console.error('Error fetching transportations:', error);
          throw error;
        }),
      );
  }
}
