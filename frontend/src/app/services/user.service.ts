import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { jwtDecode } from 'jwt-decode';
import { Globals } from '../global/globals';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private userBaseUri: string = this.globals.backendUri + '/user';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals,
  ) {}

  getToken() {
    return localStorage.getItem('authToken');
  }

  public getUsername(): Observable<string> {
    const token = this.getToken();
    if (!token) {
      throw new Error('No token found');
    }

    return this.httpClient
      .get(`${this.userBaseUri}/me`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
        responseType: 'text',
      });
  }
}
