import { Component, OnInit, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

import { Trip } from '../models/trip';
import { AuthenticationService } from '../services/authentication.service';

@Component({
  selector: 'app-trip-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './trip-card.component.html',
  styleUrl: './trip-card.component.css'
})
export class TripCardComponent implements OnInit {

  @Input('trip') trip: any;

  constructor(
    private router: Router,
    public authenticationService: AuthenticationService
  ) {}

  ngOnInit(): void {

  }

  // Check whether the administrator is logged in
  public isLoggedIn(): boolean {
    return this.authenticationService.isLoggedIn();
  }

  // Navigate to the Edit Trip page
  public editTrip(trip: Trip): void {
    if (this.isLoggedIn()) {
      localStorage.removeItem('tripCode');
      localStorage.setItem('tripCode', trip.code);
      this.router.navigate(['edit-trip']);
    }
  }
}