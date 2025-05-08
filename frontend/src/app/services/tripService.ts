import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import {TripCreateDto} from "../dtos/TripCreateDto";
import {TripDto} from "../dtos/TripDto";
import {environment} from "../../environments/environment";

@Injectable({
    providedIn: 'root'
})
export class TripService {
    private readonly apiUrl = `${environment.apiUrl}/trips`;

    constructor(private http: HttpClient) {}

    createTrip(tripData: TripCreateDto): Observable<TripDto> {
        return this.http.post<TripDto>(this.apiUrl, tripData)
            .pipe(
                catchError(this.handleError)
            );
    }

    // TODO: correct?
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