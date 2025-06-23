import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Globals } from '../global/globals';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { NoteLockDto } from '../dtos/NoteLockDto';

@Injectable({
  providedIn: 'root',
})
export class NoteService {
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

  lockNote(id: number): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/notes/${id}/lock`, undefined);
  }

  unlockNote(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/notes/${id}/lock`);
  }

  isLockedForUser(id: number): Observable<boolean> {
    return this.http
      .get<boolean>(`${this.apiUrl}/notes/${id}/isLocked`)
      .pipe(catchError(this.handleError));
  }

  getLock(id: number): Observable<NoteLockDto> {
    return this.http
      .get<NoteLockDto>(`${this.apiUrl}/notes/${id}/lock`)
      .pipe(catchError(this.handleError));
  }
}
