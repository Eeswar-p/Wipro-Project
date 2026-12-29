import type { Role } from './auth';

export type UserStatus = 'ACTIVE' | 'SUSPENDED';

export interface UserResponse {
  id: number;
  authUserId: number;
  fullName: string;
  email: string;
  phone?: string;
  role: Role;
  avatarUrl?: string;
  status: UserStatus;
  createdAt: string;
  updatedAt: string;
}
