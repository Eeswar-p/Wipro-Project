import { axiosClient } from './axiosClient';
import type { ApiPageResponse } from '../types/api';
import type { CourseResponse, DepartmentResponse, EnrollmentResponse, OfferingResponse } from '../types/course';

export const courseApi = {
  // Departments
  listDepartments: () => axiosClient.get<DepartmentResponse[]>('/api/departments').then((res) => res.data),
  createDepartment: (payload: { code: string; name: string; hodFacultyId?: number }) =>
    axiosClient.post<DepartmentResponse>('/api/departments', payload).then((res) => res.data),
  updateDepartment: (id: number, payload: { code: string; name: string; hodFacultyId?: number }) =>
    axiosClient.put<DepartmentResponse>(`/api/departments/${id}`, payload).then((res) => res.data),
  deactivateDepartment: (id: number) =>
    axiosClient.delete<void>(`/api/departments/${id}`).then((res) => res.data),

  // Courses
  listCourses: (params: { departmentId?: number; semester?: number; q?: string; page?: number; size?: number }) =>
    axiosClient.get<ApiPageResponse<CourseResponse>>('/api/courses', { params }).then((res) => res.data),
  createCourse: (payload: {
    departmentId: number;
    code: string;
    title: string;
    credits: number;
    semester: number;
    description?: string;
  }) => axiosClient.post<CourseResponse>('/api/courses', payload).then((res) => res.data),
  updateCourse: (
    id: number,
    payload: {
      departmentId: number;
      code: string;
      title: string;
      credits: number;
      semester: number;
      description?: string;
    },
  ) => axiosClient.put<CourseResponse>(`/api/courses/${id}`, payload).then((res) => res.data),
  deactivateCourse: (id: number) => axiosClient.delete<void>(`/api/courses/${id}`).then((res) => res.data),

  // Offerings
  listOfferings: (params?: {
    semester?: number;
    departmentId?: number;
    academicTerm?: string;
    enrollmentOpen?: boolean;
    ids?: string;
  }) => axiosClient.get<OfferingResponse[]>('/api/offerings', { params }).then((res) => res.data),
  createOffering: (payload: {
    courseId: number;
    academicTerm: string;
    section?: string;
    maxSeats: number;
    enrollmentOpen?: boolean;
  }) => axiosClient.post<OfferingResponse>('/api/offerings', payload).then((res) => res.data),
  updateOffering: (
    id: number,
    payload: {
      courseId: number;
      academicTerm: string;
      section?: string;
      maxSeats: number;
      enrollmentOpen?: boolean;
    },
  ) => axiosClient.put<OfferingResponse>(`/api/offerings/${id}`, payload).then((res) => res.data),
  updateOfferingStatus: (id: number, enrollmentOpen: boolean) =>
    axiosClient.patch<OfferingResponse>(`/api/offerings/${id}/status`, { enrollmentOpen }).then((res) => res.data),

  // Enrollments
  enroll: (payload: { offeringId: number; studentId?: number }) =>
    axiosClient.post<EnrollmentResponse>('/api/enrollments', payload).then((res) => res.data),
  dropEnrollment: (id: number) => axiosClient.delete<void>(`/api/enrollments/${id}`).then((res) => res.data),
  getStudentEnrollments: (studentId: number) =>
    axiosClient.get<EnrollmentResponse[]>(`/api/enrollments/student/${studentId}`).then((res) => res.data),
  getOfferingEnrollments: (offeringId: number) =>
    axiosClient.get<EnrollmentResponse[]>(`/api/enrollments/offering/${offeringId}`).then((res) => res.data),
};
