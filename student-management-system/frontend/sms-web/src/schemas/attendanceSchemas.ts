import { z } from 'zod';

export const attendanceSessionSchema = z.object({
  offeringId: z.coerce.number().int().positive('Offering is required'),
  sessionDate: z.string().min(1, 'Session date is required'),
  slot: z.string().max(50).default('GENERAL'),
  topic: z.string().max(255).optional().or(z.literal('')),
  records: z
    .array(
      z.object({
        studentId: z.number().int().positive(),
        status: z.enum(['PRESENT', 'ABSENT', 'EXCUSED']),
        remarks: z.string().max(255).optional().or(z.literal('')),
      }),
    )
    .min(1, 'At least one student record is required'),
});

export const updateAttendanceRecordSchema = z.object({
  status: z.enum(['PRESENT', 'ABSENT', 'EXCUSED']),
  remarks: z.string().max(255).optional().or(z.literal('')),
});

export type AttendanceSessionFormValues = z.infer<typeof attendanceSessionSchema>;
export type UpdateAttendanceRecordFormValues = z.infer<typeof updateAttendanceRecordSchema>;
