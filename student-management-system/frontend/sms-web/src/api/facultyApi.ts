import { axiosClient } from './axiosClient';
import type { ApiPageResponse } from '../types/api';
import type { FacultyAssignmentResponse, FacultyResponse, FacultyStatus } from '../types/faculty';

export const facultyApi = {
  getMe: () => axiosClient.get<FacultyResponse>('/api/faculty/me').then((res) => res.data),
  getMyCourses: () =>
    axiosClient.get<FacultyAssignmentResponse[]>('/api/faculty/me/courses').then((res) => res.data),
  list: (params: { departmentId?: number; status?: FacultyStatus; q?: string; page?: number; size?: number }) =>
    axiosClient.get<ApiPageResponse<FacultyResponse>>('/api/faculty', { params }).then((res) => res.data),
  create: (payload: {
    authUserId: number;
    employeeCode?: string;
    fullName: string;
    email: string;
    departmentId?: number;
    designation?: string;
    joiningDate?: string;
  }) => axiosClient.post<FacultyResponse>('/api/faculty', payload).then((res) => res.data),
  update: (
    id: number,
    payload: {
      fullName?: string;
      departmentId?: number;
      designation?: string;
      joiningDate?: string;
      status?: FacultyStatus;
    },
  ) => axiosClient.put<FacultyResponse>(`/api/faculty/${id}`, payload).then((res) => res.data),
  deactivate: (id: number) => axiosClient.delete<void>(`/api/faculty/${id}`).then((res) => res.data),
  assignOffering: (facultyId: number, payload: { offeringId: number; academicTerm?: string }) =>
    axiosClient
      .post<FacultyAssignmentResponse>(`/api/faculty/${facultyId}/assignments`, payload)
      .then((res) => res.data),
  unassignOffering: (facultyId: number, offeringId: number) =>
    axiosClient.delete<void>(`/api/faculty/${facultyId}/assignments/${offeringId}`).then((res) => res.data),
};
