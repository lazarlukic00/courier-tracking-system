export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  userId: number;
  email: string;
  fullName: string;
  role: UserRole;
}

export type UserRole = 'SENDER' | 'COURIER' | 'ADMIN';

export interface CurrentUser {
  id: number;
  email: string;
  fullName: string;
  role: UserRole;
}

export interface AuthSession {
  token: string;
  expiresAt: number;
  user: CurrentUser;
}