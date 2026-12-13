import { Inject, Injectable } from '@angular/core';
import { Observable, map, tap } from 'rxjs';

import { BROWSER_STORAGE } from '../storage';
import { User } from '../models/user';
import { AuthResponse } from '../models/auth-response';
import { TripDataService } from './trip-data.service';

@Injectable({
  providedIn: 'root'
})
export class AuthenticationService {

  constructor(
    @Inject(BROWSER_STORAGE) private storage: Storage,
    private tripDataService: TripDataService
  ) {}

  authResp: AuthResponse = new AuthResponse();

  // Get JWT from browser storage
  public getToken(): string {
    return this.storage.getItem('travlr-token') || '';
  }

  // Save JWT to browser storage
  public saveToken(token: string): void {
    this.storage.setItem('travlr-token', token);
  }

  // Remove JWT when logging out
  public logout(): void {
    this.storage.removeItem('travlr-token');
  }

  // Check whether a valid, unexpired token exists
  public isLoggedIn(): boolean {
    const token = this.getToken();

    if (token) {
      try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        return payload.exp > (Date.now() / 1000);
      } catch (err) {
        return false;
      }
    }

    return false;
  }

  // Retrieve the current user's information
  public getCurrentUser(): User {
    const token = this.getToken();

    if (!token || !this.isLoggedIn()) {
      return new User();
    }

    const { email, name } = JSON.parse(
      atob(token.split('.')[1])
    );

    return { email, name } as User;
  }

  // Login and save JWT only after a successful response
  public login(
    user: User,
    passwd: string
  ): Observable<boolean> {

    return this.tripDataService.login(user, passwd).pipe(
      tap((response: AuthResponse) => {
        if (response && response.token) {
          this.authResp = response;
          this.saveToken(response.token);
        }
      }),
      map((response: AuthResponse) => {
        return !!response?.token && this.isLoggedIn();
      })
    );
  }

  // Register and save JWT after successful registration
  public register(
    user: User,
    passwd: string
  ): Observable<boolean> {

    return this.tripDataService.register(user, passwd).pipe(
      tap((response: AuthResponse) => {
        if (response && response.token) {
          this.authResp = response;
          this.saveToken(response.token);
        }
      }),
      map((response: AuthResponse) => {
        return !!response?.token && this.isLoggedIn();
      })
    );
  }
}