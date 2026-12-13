import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthenticationService } from '../services/authentication.service';
import { User } from '../models/user';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  credentials: User = new User();
  password: string = '';

  constructor(
    private authenticationService: AuthenticationService,
    private router: Router
  ) {}

  public onLogin(): void {
    this.authenticationService.login(
      this.credentials,
      this.password
    ).subscribe({
      next: (success: boolean) => {
        if (success) {
          this.router.navigate(['/']);
        } else {
          alert('Login failed. Please check your credentials.');
        }
      },
      error: (error: any) => {
        console.error('Login error:', error);
        alert('Login failed. Please check your email and password.');
      }
    });
  }
}