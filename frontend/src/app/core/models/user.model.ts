export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  number: string;
  age: number;
  gender: 'MALE' | 'FEMALE' | 'OTHER';
  role: 'USER' | 'RETAILER';
}

export interface AuthResponse {
  token: string;
  email: string;
}

export interface User {
  email: string;
  name: string;
  role: 'USER' | 'RETAILER' | 'ADMIN';
}