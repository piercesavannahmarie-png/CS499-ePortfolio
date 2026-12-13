
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import {
  FormBuilder,
  FormGroup,
  Validators,
  ReactiveFormsModule
} from '@angular/forms';

import { TripDataService } from '../services/trip-data.service';
import { Trip } from '../models/trip';

@Component({
  selector: 'app-edit-trip',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './edit-trip.component.html',
  styleUrl: './edit-trip.component.css'
})
export class EditTripComponent implements OnInit {

  public editForm!: FormGroup;
  trip!: Trip;
  submitted = false;
  message: string = '';

  constructor(
    private formBuilder: FormBuilder,
    private router: Router,
    private tripDataService: TripDataService
  ) {}

  ngOnInit(): void {

    // Retrieve the trip code stored by the Edit button
    let tripCode = localStorage.getItem('tripCode');

    if (!tripCode) {
      alert("Something wrong, couldn't find where I stashed tripCode!");
      this.router.navigate(['']);
      return;
    }

    console.log('EditTripComponent::ngOnInit');
    console.log('tripcode: ' + tripCode);

    // Build the edit form
    this.editForm = this.formBuilder.group({
      _id: [],
      code: [tripCode, Validators.required],
      name: ['', Validators.required],
      length: ['', Validators.required],
      start: ['', Validators.required],
      resort: ['', Validators.required],
      perPerson: ['', Validators.required],
      image: ['', Validators.required],
      description: ['', Validators.required]
    });

    // Retrieve the existing trip from the API
    this.tripDataService.getTrip(tripCode)
      .subscribe({
        next: (value: any) => {

          this.trip = value;

          // Populate the form with existing trip information
          if (value && value.length > 0) {
            this.editForm.patchValue(value[0]);
            this.message = 'Trip: ' + tripCode + ' retrieved';
          } else {
            this.message = 'No Trip Retrieved!';
          }

          console.log(this.message);
        },
        error: (error: any) => {
          console.log('Error: ', error);
        }
      });
  }

  // Save changes to the existing trip
  public onSubmit() {

    this.submitted = true;

    if (this.editForm.valid) {

      this.tripDataService.updateTrip(this.editForm.value)
        .subscribe({
          next: (value: any) => {
            console.log(value);

            // Return to the trip listing
            this.router.navigate(['']);
          },
          error: (error: any) => {
            console.log('Error: ', error);
          }
        });
    }
  }

  // Quick access to form fields
  get f() {
    return this.editForm.controls;
  }
}
