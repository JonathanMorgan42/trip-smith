import { Injectable } from '@angular/core';
import { BehaviorSubject, map, Observable } from 'rxjs';
import { HttpClient, HttpParams } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { jwtDecode } from 'jwt-decode';
import { Globals } from '../global/globals';
import { LoginRequest } from '../dtos/login-request';
import { RegistrationRequest } from '../dtos/registration-request';
import { UserPasswordResetRequestDto } from '../dtos/UserPasswordResetRequestDto';
import { UserPasswordResetDto } from '../dtos/UserPasswordResetDto';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private readonly userBaseUri: string = this.globals.backendUri + '/user';
  private readonly authStateSubject = new BehaviorSubject<string | null>(this.getToken());

  constructor(
    private readonly httpClient: HttpClient,
    private readonly globals: Globals,
  ) {}

  public getToken() {
    return localStorage.getItem('authToken');
  }

  public setToken(authResponse: string) {
    localStorage.setItem('authToken', authResponse);
    this.authStateSubject.next(authResponse);
  }

  /**
   * Login in the user.
   * If it was successful, a valid JWT token will be stored
   *
   * @param authRequest User data
   */
  loginUser(authRequest: LoginRequest): Observable<string> {
    return this.httpClient
      .post(this.userBaseUri + '/login', authRequest)
      .pipe(map(authResponse => authResponse['token']))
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
    this.authStateSubject.next(null);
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
      .post<string>(this.userBaseUri + '/register', registrationRequest)
      .pipe(map(authResponse => authResponse['token']))
      .pipe(tap((authResponse: string) => this.setToken(authResponse)));
  }

  // TODO: will be used for async client validation
  userExists(email: string): Observable<boolean> {
    return this.httpClient
      .get<string>(`${this.userBaseUri}/exists`, { params: new HttpParams().set('email', email) })
      .pipe(
        map(data => {
          return data == '1';
        }),
      );
  }

  requestPasswordReset(resetRequest: UserPasswordResetRequestDto): Observable<any> {
    console.log('Requesting password reset for email: ' + resetRequest.email);
    return this.httpClient.post(`${this.userBaseUri}/password-reset-request`, resetRequest);
  }

  resetPassword(resetDto: UserPasswordResetDto): Observable<any> {
    console.log('Resetting password with token');
    return this.httpClient.post(`${this.userBaseUri}/password-reset`, resetDto);
  }
}
