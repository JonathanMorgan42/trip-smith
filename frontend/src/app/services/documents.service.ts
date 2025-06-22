import { map, Observable } from 'rxjs';
import { HttpClient, HttpEvent, HttpEventType } from '@angular/common/http';
import { Globals } from '../global/globals';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class DocumentsService {
  private readonly apiUrl = this.globals.backendUri + '/documents';

  constructor(
    private readonly http: HttpClient,
    private readonly globals: Globals,
  ) {}

  uploadDocumentToTrip(id: number, file: File): Observable<{ progress: number; body?: any }> {
    const url = `${this.apiUrl}/trips/${id}`;
    return this.uploadDocument(url, file);
  }

  uploadDocumentForLocation(
    tripId: number,
    locationId: number,
    file: File,
  ): Observable<{
    progress: number;
    body?: any;
  }> {
    const url = `${this.apiUrl}/trips/${tripId}/${locationId}`;
    return this.uploadDocument(url, file);
  }

  uploadDocumentForTransportation(
    tripId: number,
    transportationId: number,
    file: File,
  ): Observable<{
    progress: number;
    body?: any;
  }> {
    const url = `${this.apiUrl}/trips/${tripId}/transportation/${transportationId}`;
    return this.uploadDocument(url, file);
  }

  downloadDocumentFromTrip(id: number, file: string): Observable<Blob> {
    const encodeFile = encodeURIComponent(file);
    const url = `${this.apiUrl}/trips/${id}/${encodeFile}/download`;
    return this.downloadDocument(url);
  }

  downloadDocumentFromLocation(tripId: number, locationId: number, file: string): Observable<Blob> {
    const encodeFile = encodeURIComponent(file);
    const url = `${this.apiUrl}/trips/${tripId}/${locationId}/${encodeFile}/download`;
    return this.downloadDocument(url);
  }

  downloadDocumentFromTransportation(
    tripId: number,
    transportationId: number,
    file: string,
  ): Observable<Blob> {
    const encodeFile = encodeURIComponent(file);
    const url = `${this.apiUrl}/trips/${tripId}/transportation/${transportationId}/${encodeFile}/download`;
    return this.downloadDocument(url);
  }

  listDocumentsForTrip(id: number): Observable<string[]> {
    return this.http.get<any>(`${this.apiUrl}/trips/${id}`);
  }

  listDocumentsForLocation(tripId: number, locationId: number): Observable<string[]> {
    return this.http.get<any>(`${this.apiUrl}/trips/${tripId}/${locationId}`);
  }

  listDocumentsForTransportation(tripId: number, transportationId: number): Observable<string[]> {
    return this.http.get<any>(`${this.apiUrl}/trips/${tripId}/transportation/${transportationId}`);
  }

  deleteDocumentFromTrip(id: number, fileName: string): Observable<void> {
    const encodeFile = encodeURIComponent(fileName);
    return this.http.delete<void>(`${this.apiUrl}/trips/${id}/${encodeFile}`, {});
  }

  deleteDocumentFromLocation(
    tripId: number,
    locationId: number,
    fileName: string,
  ): Observable<void> {
    const encodeFile = encodeURIComponent(fileName);
    return this.http.delete<void>(`${this.apiUrl}/trips/${tripId}/${locationId}/${encodeFile}`, {});
  }

  deleteTransportationFromLocation(
    tripId: number,
    transportationId: number,
    fileName: string,
  ): Observable<void> {
    const encodeFile = encodeURIComponent(fileName);
    return this.http.delete<void>(
      `${this.apiUrl}/trips/${tripId}/transportation/${transportationId}/${encodeFile}`,
      {},
    );
  }

  private uploadDocument(
    url: string,
    file: File,
  ): Observable<{
    progress: number;
    body?: any;
  }> {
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
              return { progress: 0, complete: false };
          }
        }),
      );
  }

  private downloadDocument(url: string): Observable<Blob> {
    return this.http.get(url, {
      responseType: 'blob',
    });
  }
}
