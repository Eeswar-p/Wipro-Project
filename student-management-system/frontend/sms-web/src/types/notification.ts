export type NotificationChannel = 'IN_APP' | 'EMAIL';
export type NotificationType = 'USER_REGISTERED' | 'COURSE_ENROLLED' | 'ATTENDANCE_LOW' | 'RESULT_PUBLISHED';

export interface NotificationResponse {
  id: number;
  eventId: string;
  authUserId: number;
  channel: NotificationChannel;
  type: NotificationType;
  title: string;
  message: string;
  metadataJson?: string;
  read: boolean;
  readAt?: string;
  createdAt: string;
}
