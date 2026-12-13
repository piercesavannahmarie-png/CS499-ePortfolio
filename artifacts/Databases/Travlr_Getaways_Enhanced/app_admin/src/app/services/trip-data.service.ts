import { Injectable, Inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { BROWSER_STORAGE } from '../storage';
import { Trip } from '../models/trip';
import { User } from '../models/user';
import { AuthResponse } from '../models/auth-response';

@Injectable({
  providedIn: 'root'
})
export class TripDataService {

  // Setup HTTP and browser storage
  constructor(
    private http: HttpClient,
    @Inject(BROWSER_STORAGE) private storage: Storage
  ) {}

  // API URLs
  url = 'http://localhost:3000/api/trips';
  baseUrl = 'http://localhost:3000/api';

  // Retrieve all trips
  getTrips(): Observable<Trip[]> {
    return this.http.get<Trip[]>(this.url);
  }

  // Add a new trip
  // JWT authorization is handled by the interceptor
  addTrip(formData: Trip): Observable<Trip> {
    return this.http.post<Trip>(
      this.url,
      formData
    );
  }

  // Retrieve a trip by code
  getTrip(tripCode: string): Observable<Trip[]> {
    return this.http.get<Trip[]>(
      this.url + '/' + tripCode
    );
  }

  // Update an existing trip
  // JWT authorization is handled by the interceptor
  updateTrip(formData: Trip): Observable<Trip> {
    return this.http.put<Trip>(
      this.url + '/' + formData.code,
      formData
    );
  }

  // Call login endpoint and return JWT
  login(user: User, passwd: string): Observable<AuthResponse> {
    return this.handleAuthAPICall('login', user, passwd);
  }

  // Call register endpoint and return JWT
  register(user: User, passwd: string): Observable<AuthResponse> {
    return this.handleAuthAPICall('register', user, passwd);
  }

  // Helper method for login and registration
  handleAuthAPICall(
    endpoint: string,
    user: User,
    passwd: string
  ): Observable<AuthResponse> {

    const formData = {
      name: user.name,
      email: user.email,
      password: passwd
    };

    return this.http.post<AuthResponse>(
      this.baseUrl + '/' + endpoint,
      formData
    );
  }
}