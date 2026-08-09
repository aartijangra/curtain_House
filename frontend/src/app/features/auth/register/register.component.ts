import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { MatRadioModule } from '@angular/material/radio';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    MatIconModule,
    MatRadioModule
  ],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  registerForm: FormGroup;
  isLoading = false;
  hidePassword = true;

  genderOptions = [
    { value: 'MALE',   label: '👨 Male' },
    { value: 'FEMALE', label: '👩 Female' },
    { value: 'OTHER',  label: '🧑 Other' }
  ];

  roleOptions = [
    { value: 'USER',     label: '🛍️ Customer — Browse & Buy' },
    { value: 'RETAILER', label: '🏪 Retailer — Sell Products' }
  ];

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private snackBar: MatSnackBar
  ) {
    this.registerForm = this.fb.group({
      name: ['', [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(50)
      ]],
      email: ['', [
        Validators.required,
        Validators.email
      ]],
      password: ['', [
        Validators.required,
        Validators.minLength(6),
        Validators.maxLength(20)
      ]],
      number: ['', [
        Validators.required,
        Validators.pattern('^[6-9]\\d{9}$')   // matches backend regex exactly
      ]],
      age: ['', [
        Validators.required,
        Validators.min(18),
        Validators.max(100)
      ]],
      gender: ['', Validators.required],
      role: ['USER', Validators.required]
    });
  }

  // Convenience getters for cleaner template
  get name()     { return this.registerForm.get('name'); }
  get email()    { return this.registerForm.get('email'); }
  get password() { return this.registerForm.get('password'); }
  get number()   { return this.registerForm.get('number'); }
  get age()      { return this.registerForm.get('age'); }
  get gender()   { return this.registerForm.get('gender'); }
  get role()     { return this.registerForm.get('role'); }

  onSubmit(): void {
    if (this.registerForm.invalid) return;

    this.isLoading = true;

    // Convert age to number before sending
    const payload = {
      ...this.registerForm.value,
      age: Number(this.registerForm.value.age)
    };

    this.authService.register(payload).subscribe({
      next: (message: string) => {
        this.isLoading = false;
        this.snackBar.open(message ||'Account created successfully! 🎉', 'Close', {
          duration: 5000
        });
        this.router.navigate(['/auth/login']);
      },
      error: (err) => {
        this.isLoading = false;
        const message = err.error?.message || 'Registration failed. Please try again.';
        this.snackBar.open(message, 'Close', {
          duration: 4000,
          panelClass: 'error-snack'
        });
      }
    });
  }
}