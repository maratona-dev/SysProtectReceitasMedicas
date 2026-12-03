import type { User } from './user.model';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  refreshToken?: string | null;
  user: User;
}

export interface JwtPayload {
  sub?: string;
  role?: string;
  roles?: string;
  exp?: number;
  iat?: number;
}

export interface ApiError {
  status: number;
  message: string;
  timestamp?: string;
  path?: string;
}
