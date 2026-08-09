import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../../../core/auth/auth.service';
import { ActivatedRoute } from '@angular/router';
import { environment } from '../../../../environment/environment';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    MatIconModule
  ],
  templateUrl: 'login.component.html',
  styleUrls: ['login.component.css']
})
export class LoginComponent {
  private apiUrl = `${environment.apiUrl}`;
  loginForm: FormGroup;
  isLoading = false;
  hidePassword = true;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router,
    private snackBar: MatSnackBar
  ) {
    // Build the reactive form with validators
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });
  }
  ngOnInit(): void {
    if (this.authService.isLoggedIn()) {
      this.router.navigate(['/home']);
    }

    this.route.queryParams.subscribe(params => {
      if (params['email']) {
        this.loginForm.patchValue({ email: params['email'] });
      }
    });
  }

  loginWithGoogle(): void {
    // Redirect browser to backend OAuth2 endpoint
    window.location.href = `${this.apiUrl}/oauth2/authorization/google`;
  }

  loginWithFacebook(): void {
    window.location.href = `${this.apiUrl}/oauth2/authorization/facebook`;
  }

  // Convenience getter for template
  get email() { return this.loginForm.get('email'); }
  get password() { return this.loginForm.get('password'); }

  onSubmit(): void {
    if (this.loginForm.invalid) return;

    this.isLoading = true;

    const { email, password } = this.loginForm.value;

    this.authService.login({ email, password }).subscribe({
      next: () => {
        this.isLoading = false;

        const role = this.authService.getRole();
        const returnUrl = this.route.snapshot.queryParams['returnUrl'];

        // ✅ Priority 1: If user was redirected → go back
        if (returnUrl) {
          this.router.navigateByUrl(returnUrl);
          return;
        }

        // ✅ Priority 2: Role-based navigation
        switch (role) {
          case 'ADMIN':
            this.router.navigate(['/admin/dashboard']);
            break;
          case 'RETAILER':
            this.router.navigate(['/retailer/dashboard']);
            break;
          default:
            this.router.navigate(['/home']);
        }
      },

      error: (err) => {
        this.isLoading = false;

        let message = 'Login failed. Please try again.';

        if (err.status === 401) {
          message = 'Invalid email or password.';
        } else if (err.status === 404) {
          message = 'User not found.';
        } else if (err.error?.message) {
          message = err.error.message;
        }

        this.snackBar.open(message, 'Close', {
          duration: 3000,
          panelClass: 'error-snack'
        });
      }
    });
  }
}