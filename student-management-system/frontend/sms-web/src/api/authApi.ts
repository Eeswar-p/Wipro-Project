import { axiosClient } from './axiosClient';
import type { AuthResponse, RegisterResponse, Role } from '../types/auth';

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  email: string;
  password: string;
  fullName: string;
  phone?: string;
  departmentId?: number;
  batchYear?: number;
  role?: Role;
}

export const authApi = {
  login: (payload: LoginPayload) =>
    axiosClient.post<AuthResponse>('/api/auth/login', payload).then((res) => res.data),
  register: (payload: RegisterPayload) =>
    axiosClient.post<RegisterResponse>('/api/auth/register', payload).then((res) => res.data),
  refresh: () =>
    axiosClient.post<AuthResponse>('/api/auth/refresh').then((res) => res.data),
  logout: () =>
    axiosClient.post<void>('/api/auth/logout').then((res) => res.data),
};
