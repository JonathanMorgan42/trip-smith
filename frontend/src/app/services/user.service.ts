import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { jwtDecode } from 'jwt-decode';
import { Globals } from '../global/globals';
import { AuthRequest } from '../dtos/auth-request';
import { RegistrationRequest } from '../dtos/registration-request';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private userBaseUri: string = this.globals.backendUri + '/user';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals,
  ) {}

  private getToken() {
    return localStorage.getItem('authToken');
  }

  private setToken(authResponse: string) {
    localStorage.setItem('authToken', authResponse);
  }

  /**
   * Login in the user.
   * If it was successful, a valid JWT token will be stored
   *
   * @param authRequest User data
   */
  loginUser(authRequest: AuthRequest): Observable<string> {
    return this.httpClient
      .post(this.userBaseUri + '/login', authRequest, { responseType: 'text' })
      .pipe(tap((authResponse: string) => this.setToken(authResponse)));
  }

  /**
   * Check if a valid JWT token is saved in the localStorage
   */
  isLoggedIn() {
    return (
      !!this.getToken() &&
      this.getTokenExpirationDate(this.getToken()).valueOf() > new Date().valueOf()
    );
  }

  logoutUser() {
    console.log('Logout');
    localStorage.removeItem('authToken');
  }

  private getTokenExpirationDate(token: string): Date {
    const decoded: any = jwtDecode(token);
    if (decoded.exp === undefined) {
      return null;
    }

    const date = new Date(0);
    date.setUTCSeconds(decoded.exp);
    return date;
  }

  /**
   * Register the user. If it was successful, a valid JWT token will be stored to log in the user
   *
   * @param registrationRequest User data
   */
  registerUser(registrationRequest: RegistrationRequest): Observable<string> {
    return this.httpClient
      .post(this.userBaseUri + '/register', registrationRequest, { responseType: 'text' })
      .pipe(tap((authResponse: string) => this.setToken(authResponse)));
  }

  getUsername(): Observable<string> {
    const token = this.getToken();
    if (!token) {
      throw new Error('No token found');
    }

    return this.httpClient.get(this.userBaseUri + '/me', {
      headers: {
        Authorization: `Bearer ${token}`,
      },
      responseType: 'text',
    });
  }
}
