import { z } from 'zod';

export const departmentSchema = z.object({
  code: z.string().min(1, 'Code is required').max(20),
  name: z.string().min(1, 'Name is required').max(150),
  hodFacultyId: z.preprocess(
    (v) => (v === '' || v === null || v === undefined ? undefined : Number(v)),
    z.number().int().positive().optional(),
  ),
});

export const courseSchema = z.object({
  departmentId: z.coerce.number().int().positive('Department is required'),
  code: z.string().min(1, 'Code is required').max(30),
  title: z.string().min(1, 'Title is required').max(200),
  credits: z.coerce.number().int().min(1).max(6),
  semester: z.coerce.number().int().min(1).max(10),
  description: z.string().max(1000).optional().or(z.literal('')),
});

export const offeringSchema = z.object({
  courseId: z.coerce.number().int().positive('Course is required'),
  academicTerm: z.string().min(1, 'Academic term is required').max(50),
  section: z.string().max(10).default('A'),
  maxSeats: z.coerce.number().int().min(1, 'Max seats must be at least 1'),
  enrollmentOpen: z.boolean().default(true),
});

export const facultyAssignmentSchema = z.object({
  offeringId: z.coerce.number().int().positive('Offering is required'),
  academicTerm: z.string().max(50).optional().or(z.literal('')),
});

export type DepartmentFormValues = z.infer<typeof departmentSchema>;
export type CourseFormValues = z.infer<typeof courseSchema>;
export type OfferingFormValues = z.infer<typeof offeringSchema>;
export type FacultyAssignmentFormValues = z.infer<typeof facultyAssignmentSchema>;
