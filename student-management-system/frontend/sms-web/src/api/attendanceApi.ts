import { axiosClient } from './axiosClient';
import type {
  AttendanceHistoryItem,
  AttendanceRecordDto,
  AttendanceStatus,
  OfferingAttendanceOverviewResponse,
  SessionResponse,
  StudentAttendanceSummaryResponse,
} from '../types/attendance';

export const attendanceApi = {
  createSession: (payload: {
    offeringId: number;
    facultyId?: number;
    sessionDate: string;
    slot?: string;
    topic?: string;
    records: Array<{ studentId: number; status: AttendanceStatus; remarks?: string }>;
  }) => axiosClient.post<SessionResponse>('/api/attendance/sessions', payload).then((res) => res.data),
  updateRecord: (recordId: number, payload: { status: AttendanceStatus; remarks?: string }) =>
    axiosClient.put<AttendanceRecordDto>(`/api/attendance/records/${recordId}`, payload).then((res) => res.data),
  getSession: (sessionId: number) =>
    axiosClient.get<SessionResponse>(`/api/attendance/sessions/${sessionId}`).then((res) => res.data),
  getOfferingOverview: (offeringId: number) =>
    axiosClient.get<OfferingAttendanceOverviewResponse>(`/api/attendance/offering/${offeringId}`).then((res) => res.data),
  getMySummary: () =>
    axiosClient.get<StudentAttendanceSummaryResponse>('/api/attendance/me/summary').then((res) => res.data),
  getStudentOfferingHistory: (studentId: number, offeringId: number) =>
    axiosClient
      .get<AttendanceHistoryItem[]>(`/api/attendance/student/${studentId}/offering/${offeringId}`)
      .then((res) => res.data),
};
