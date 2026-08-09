import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { jwtDecode } from 'jwt-decode';
import { environment } from '../../../environment/environment';
import { LoginRequest, RegisterRequest, AuthResponse, User } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = `${environment.apiUrl}`;
  private tokenKey = 'token';

  private currentUserSubject = new BehaviorSubject<User | null>(this.getUserFromToken());
  currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient, private router: Router) { }

  // ─── SAVE TOKEN FROM OAUTH2 REDIRECT ─────────────────────
  // Called by OAuth2RedirectComponent after backend redirects with ?token=
  saveTokenFromOAuth2(token: string): void {
    localStorage.setItem('token', token);
    const user = this.getUserFromToken();
    this.currentUserSubject.next(user);
  }


  // LOGIN
  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/auth/login`, credentials).pipe(
      tap(response => {
        this.setToken(response.token);
        this.currentUserSubject.next(this.getUserFromToken());
      })
    );
  }

  // REGISTER
  register(data: RegisterRequest): Observable<string> {
    return this.http.post(`${this.apiUrl}/auth/register`, data, { responseType: 'text' });
  }

  // LOGOUT
  logout(): void {
    localStorage.removeItem(this.tokenKey);
    this.currentUserSubject.next(null);
    this.router.navigate(['/auth/login']);
  }

  // TOKEN HANDLING
  setToken(token: string): void {
    localStorage.setItem(this.tokenKey, token);
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  // AUTH CHECK
  isLoggedIn(): boolean {
    const token = this.getToken();
    if (!token) return false;

    if (this.isTokenExpired(token)) {
      this.logout(); // ✅ auto logout
      return false;
    }

    return true;
  }

  // USER
  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  getRole(): string | null {
    return this.getCurrentUser()?.role ?? null;
  }

  hasRole(role: string): boolean {
    return this.getRole() === role;
  }

  // TOKEN → USER
  private getUserFromToken(): User | null {
    const token = this.getToken();
    if (!token) return null;

    try {
      const decoded: any = jwtDecode(token);

      if (this.isTokenExpired(token)) return null;

      return {
        email: decoded.sub || decoded.email,
        name: decoded.name || '',
        role: decoded.role || decoded.roles?.[0] || 'USER'
      };
    } catch {
      return null;
    }
  }

  // EXPIRY CHECK
  private isTokenExpired(token: string): boolean {
    try {
      const decoded: any = jwtDecode(token);
      return decoded.exp * 1000 < Date.now();
    } catch {
      return true;
    }
  }
}