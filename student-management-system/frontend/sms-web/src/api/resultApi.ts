import { axiosClient } from './axiosClient';
import type {
  DepartmentSummaryResponse,
  ExamResultResponse,
  SemesterSummaryResponse,
  TranscriptResponse,
} from '../types/result';

export const resultApi = {
  enterInternal: (payload: { offeringId: number; entries: Array<{ studentId: number; marks: number }> }) =>
    axiosClient.post<ExamResultResponse[]>('/api/results/internal', payload).then((res) => res.data),
  enterExternal: (payload: { offeringId: number; entries: Array<{ studentId: number; marks: number }> }) =>
    axiosClient.post<ExamResultResponse[]>('/api/results/external', payload).then((res) => res.data),
  updateDraft: (id: number, payload: { internalMarks?: number; externalMarks?: number }) =>
    axiosClient.put<ExamResultResponse>(`/api/results/${id}`, payload).then((res) => res.data),
  publish: (payload: { academicTerm: string; semester: number; offeringId?: number }) =>
    axiosClient.post<SemesterSummaryResponse[]>('/api/results/publish', payload).then((res) => res.data),
  getMySemester: (sem: number) =>
    axiosClient.get<ExamResultResponse[]>(`/api/results/me/semester/${sem}`).then((res) => res.data),
  getMyTranscript: () =>
    axiosClient.get<TranscriptResponse>('/api/results/me/transcript').then((res) => res.data),
  getOfferingResults: (offeringId: number) =>
    axiosClient.get<ExamResultResponse[]>(`/api/results/offering/${offeringId}`).then((res) => res.data),
  getDepartmentSummary: (deptId: number, params?: { academicTerm?: string; semester?: number }) =>
    axiosClient
      .get<DepartmentSummaryResponse>(`/api/reports/department/${deptId}/summary`, { params })
      .then((res) => res.data),
};
