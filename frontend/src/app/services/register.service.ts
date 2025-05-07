import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { RegistrationRequest } from '../dtos/registration-request';
import { tap } from 'rxjs/operators';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root',
})
export class RegisterService {
  private authBaseUri: string = this.globals.backendUri + '/register';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals,
    private authService: AuthService,
  ) {}

  /**
   * Register the user. If it was successful, a valid JWT token will be stored to log in the user
   *
   * @param registrationRequest User data
   */
  registerUser(registrationRequest: RegistrationRequest): Observable<string> {
    return this.httpClient
      .post(this.authBaseUri, registrationRequest, { responseType: 'text' })
      .pipe(tap((authResponse: string) => this.authService.setToken(authResponse)));
  }
}
