// import { Component, OnInit } from '@angular/core';
// import { ActivatedRoute, Router } from '@angular/router';
// import { AuthService } from '../../../core/auth/auth.service';

// @Component({
//   selector: 'app-oauth2-redirect',
//   template: '',
//   styleUrls: ['./oauth2-redirect.component.css']
// })
// export class OAuth2RedirectComponent implements OnInit {

//   constructor(
//     private route: ActivatedRoute,
//     private authService: AuthService,
//     private router: Router
//   ) {}

//   ngOnInit(): void {
//     const token = this.route.snapshot.queryParamMap.get('token');

//     if (token) {
//       this.authService.setToken(token);
//       this.router.navigate(['/home']);
//     } else {
//       this.router.navigate(['/auth/login']);
//     }
//   }
// }
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  selector: 'app-oauth2-redirect',
  standalone: true,
  imports: [CommonModule, MatProgressSpinnerModule, MatSnackBarModule],
  template: `
    <div class="oauth2-loading">
      <mat-spinner diameter="48"></mat-spinner>
      <p>Signing you in, please wait...</p>
    </div>
  `,
  styles: [`
    .oauth2-loading {
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 24px;
      background: linear-gradient(135deg, #1a1a2e, #0f3460);
      color: white;
      font-size: 16px;
    }
  `]
})
export class OAuth2RedirectComponent implements OnInit {

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      const token = params['token'];

      if (token) {
        // Save token and update current user state
        this.authService.saveTokenFromOAuth2(token);

        const role = this.authService.getRole();

        this.snackBar.open('Logged in successfully! 🎉', 'Close', {
          duration: 3000
        });

        // Redirect based on role
        switch (role) {
          case 'ADMIN':    this.router.navigate(['/admin/dashboard']); break;
          case 'RETAILER': this.router.navigate(['/retailer/dashboard']); break;
          default:         this.router.navigate(['/home']);
        }
      } else {
        // No token in URL — something went wrong
        this.snackBar.open('OAuth2 login failed. Please try again.', 'Close', {
          duration: 4000,
          panelClass: 'error-snack'
        });
        this.router.navigate(['/auth/login']);
      }
    });
  }
}