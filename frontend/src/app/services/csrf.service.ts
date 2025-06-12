import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Globals } from '../global/globals';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class CsrfService {
  private readonly apiUrl = this.globals.hostUri + '/csrf';

  constructor(
    private readonly http: HttpClient,
    private readonly globals: Globals,
  ) {}

  getCsrfToken(): Observable<any> {
    const url = `${this.apiUrl}`;
    return this.http.get(url);
  }
}
