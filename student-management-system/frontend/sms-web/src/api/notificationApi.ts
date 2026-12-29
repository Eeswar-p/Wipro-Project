import { axiosClient } from './axiosClient';
import type { ApiPageResponse } from '../types/api';
import type { NotificationResponse } from '../types/notification';

export const notificationApi = {
  getMine: (params?: { unreadOnly?: boolean; page?: number; size?: number }) =>
    axiosClient.get<ApiPageResponse<NotificationResponse>>('/api/notifications/me', { params }).then((res) => res.data),
  getUnreadCount: () =>
    axiosClient.get<{ unreadCount: number }>('/api/notifications/me/unread-count').then((res) => res.data),
  markAsRead: (id: number) =>
    axiosClient.patch<NotificationResponse>(`/api/notifications/${id}/read`).then((res) => res.data),
  markAllAsRead: () =>
    axiosClient.patch<{ updated: number }>('/api/notifications/me/read-all').then((res) => res.data),
};
