import { z } from 'zod';

export const userProfileSchema = z.object({
  fullName: z.string().min(1, 'Full name is required').max(150),
  phone: z.string().max(30).optional().or(z.literal('')),
  avatarUrl: z.string().max(500).optional().or(z.literal('')),
});

export const studentGuardianSchema = z.object({
  guardianName: z.string().max(150).optional().or(z.literal('')),
  guardianPhone: z.string().max(30).optional().or(z.literal('')),
});

export const adminStudentUpdateSchema = z.object({
  departmentId: z.coerce.number().int().positive().optional(),
  batchYear: z.coerce.number().int().min(2000).max(2100).optional(),
  currentSemester: z.coerce.number().int().min(1).max(10).optional(),
  advisorFacultyId: z.coerce.number().int().positive().optional(),
  academicStatus: z.enum(['ACTIVE', 'SUSPENDED', 'GRADUATED', 'WITHDRAWN']).optional(),
  guardianName: z.string().max(150).optional(),
  guardianPhone: z.string().max(30).optional(),
});

export const adminFacultySchema = z.object({
  authUserId: z.coerce.number().int().positive().optional(),
  employeeCode: z.string().max(50).optional(),
  fullName: z.string().min(1, 'Full name is required').max(150),
  email: z.string().email('Valid email required').optional(),
  departmentId: z.coerce.number().int().positive().optional(),
  designation: z.string().max(100).optional(),
  joiningDate: z.string().optional(),
  status: z.enum(['ACTIVE', 'ON_LEAVE', 'INACTIVE']).optional(),
});

export type UserProfileFormValues = z.infer<typeof userProfileSchema>;
export type StudentGuardianFormValues = z.infer<typeof studentGuardianSchema>;
export type AdminStudentUpdateFormValues = z.infer<typeof adminStudentUpdateSchema>;
export type AdminFacultyFormValues = z.infer<typeof adminFacultySchema>;
