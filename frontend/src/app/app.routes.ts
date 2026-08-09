import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';
import { OAuth2RedirectComponent } from './features/auth/oauth2-redirect/oauth2-redirect.component';

export const routes: Routes = [

  { path: '', redirectTo: '/auth/login', pathMatch: 'full' },

  // OAuth2 redirect handler — backend redirects here after Google/Facebook login
  {
    path: 'oauth2/redirect',
    loadComponent: () =>
      import('./features/auth/oauth2-redirect/oauth2-redirect.component')
        .then(m => m.OAuth2RedirectComponent)
  },

  // Public Auth Routes
  {
    path: 'auth',
    children: [
      {
        path: 'login',
        loadComponent: () =>
          import('./features/auth/login/login.component').then(m => m.LoginComponent),
        data: { title: 'Login' }
      },
      {
        path: 'register',
        loadComponent: () =>
          import('./features/auth/register/register.component').then(m => m.RegisterComponent),
        data: { title: 'Register' }
      }
    ]
  },

  // Protected: All logged-in users
  {
    path: 'home',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/products/product-list/product-list.component').then(m => m.ProductListComponent),
    data: { title: 'Home' }
  },

  {
    path: 'products/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/products/product-detail/product-detail.component').then(m => m.ProductDetailComponent)
  },
  {
    path: 'cart',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/cart/cart.component')
        .then(m => m.CartComponent),
    data: { title: 'Item Cart' }
  },
  {
    path: 'wishlist',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/wishlist/wishlist.component').then(m => m.WishlistComponent),
    data: { title: 'WishList' }
  },

  // Admin Routes (role: ADMIN only)
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/admin/dashboard.component').then(m => m.DashboardComponent),
        data: { title: 'Admin' }
      }
    ]
  },

  // Retailer Routes (role: RETAILER only)
  {
    path: 'retailer',
    canActivate: [authGuard, roleGuard(['RETAILER'])],
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/retailer/retailer-dashboard.component').then(m => m.RetailerDashboardComponent),
        data: { title: 'Retailer' }
      }
    ]
  },

  // Catch all
  { path: '**', redirectTo: '/home' }
];