import { axiosClient } from './axiosClient';
import type { ApiPageResponse } from '../types/api';
import type { UserResponse, UserStatus } from '../types/user';

export const userApi = {
  getMe: () => axiosClient.get<UserResponse>('/api/users/me').then((res) => res.data),
  updateMe: (payload: { fullName: string; phone?: string; avatarUrl?: string }) =>
    axiosClient.put<UserResponse>('/api/users/me', payload).then((res) => res.data),
  list: (params: { role?: string; status?: UserStatus; q?: string; page?: number; size?: number }) =>
    axiosClient.get<ApiPageResponse<UserResponse>>('/api/users', { params }).then((res) => res.data),
  getById: (id: number) => axiosClient.get<UserResponse>(`/api/users/${id}`).then((res) => res.data),
  updateStatus: (id: number, status: UserStatus) =>
    axiosClient.patch<UserResponse>(`/api/users/${id}/status`, { status }).then((res) => res.data),
};
