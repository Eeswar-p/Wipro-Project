export type Role = 'ROLE_STUDENT' | 'ROLE_FACULTY' | 'ROLE_ADMIN';

export interface AuthUser {
  userId: number;
  email: string;
  role: Role;
  fullName?: string;
  avatarUrl?: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  userId: number;
  email: string;
  role: Role;
}

export interface RegisterResponse {
  userId: number;
  email: string;
  role: Role;
}
