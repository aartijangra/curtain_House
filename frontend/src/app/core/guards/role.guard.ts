import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';

// Protects routes based on role
export const roleGuard = (allowedRoles: string[]): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);

    const role = authService.getRole();

    if (role && allowedRoles.includes(role)) {
      return true;
    }

    return inject(Router).createUrlTree(['/home']);
  };
};