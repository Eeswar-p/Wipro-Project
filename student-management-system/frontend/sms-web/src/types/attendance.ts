export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'EXCUSED';

export interface AttendanceRecordDto {
  id: number;
  studentId: number;
  authUserId: number;
  status: AttendanceStatus;
  remarks?: string;
  markedAt: string;
  updatedAt: string;
}

export interface SessionResponse {
  id: number;
  offeringId: number;
  facultyId: number;
  sessionDate: string;
  slot: string;
  topic?: string;
  createdAt: string;
  records: AttendanceRecordDto[];
}

export interface OfferingBreakdown {
  offeringId: number;
  courseCode?: string;
  courseTitle?: string;
  attended: number;
  total: number;
  percentage: number;
  belowThreshold: boolean;
}

export interface StudentAttendanceSummaryResponse {
  studentId: number;
  totalAttended: number;
  totalSessions: number;
  overallPercentage: number;
  threshold: number;
  offerings: OfferingBreakdown[];
}

export interface StudentAttendanceStat {
  studentId: number;
  attended: number;
  total: number;
  percentage: number;
  belowThreshold: boolean;
}

export interface OfferingAttendanceOverviewResponse {
  offeringId: number;
  sessions: SessionResponse[];
  studentStats: StudentAttendanceStat[];
}

export interface AttendanceHistoryItem {
  recordId: number;
  sessionId: number;
  sessionDate: string;
  slot: string;
  topic?: string;
  status: AttendanceStatus;
  remarks?: string;
}
