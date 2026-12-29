import { axiosClient } from './axiosClient';
import type { ApiPageResponse } from '../types/api';
import type { AcademicStatus, StudentResponse } from '../types/student';

export const studentApi = {
  getMe: () => axiosClient.get<StudentResponse>('/api/students/me').then((res) => res.data),
  updateMe: (payload: { guardianName?: string; guardianPhone?: string }) =>
    axiosClient.put<StudentResponse>('/api/students/me', payload).then((res) => res.data),
  list: (params: {
    departmentId?: number;
    batchYear?: number;
    semester?: number;
    status?: AcademicStatus;
    q?: string;
    page?: number;
    size?: number;
  }) => axiosClient.get<ApiPageResponse<StudentResponse>>('/api/students', { params }).then((res) => res.data),
  getById: (id: number) => axiosClient.get<StudentResponse>(`/api/students/${id}`).then((res) => res.data),
  adminUpdate: (
    id: number,
    payload: {
      departmentId?: number;
      batchYear?: number;
      currentSemester?: number;
      advisorFacultyId?: number;
      academicStatus?: AcademicStatus;
      guardianName?: string;
      guardianPhone?: string;
    },
  ) => axiosClient.put<StudentResponse>(`/api/students/${id}`, payload).then((res) => res.data),
  withdraw: (id: number) => axiosClient.delete<void>(`/api/students/${id}`).then((res) => res.data),
};
