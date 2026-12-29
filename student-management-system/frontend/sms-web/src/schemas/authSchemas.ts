import { z } from 'zod';

const PASSWORD_REGEX = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z\d]).+$/;

export const loginSchema = z.object({
  email: z.string().email('Enter a valid email address'),
  password: z.string().min(1, 'Password is required'),
});

export const registerSchema = z.object({
  email: z.string().email('Enter a valid email address'),
  password: z
    .string()
    .min(8, 'Password must be at least 8 characters')
    .max(100, 'Password must not exceed 100 characters')
    .regex(PASSWORD_REGEX, 'Password must include uppercase, lowercase, digit, and symbol'),
  fullName: z.string().min(1, 'Full name is required').max(150, 'Full name must not exceed 150 characters'),
  phone: z.string().max(30, 'Phone must not exceed 30 characters').optional().or(z.literal('')),
  departmentId: z.preprocess(
    (v) => (v === '' || v === null || v === undefined ? undefined : Number(v)),
    z.number().int().positive('Department ID must be positive').optional(),
  ),
  batchYear: z.preprocess(
    (v) => (v === '' || v === null || v === undefined ? undefined : Number(v)),
    z.number().int().min(2000).max(2100).optional(),
  ),
});

export const adminCreateAccountSchema = registerSchema.extend({
  role: z.enum(['ROLE_STUDENT', 'ROLE_FACULTY', 'ROLE_ADMIN']),
});

export type LoginFormValues = z.infer<typeof loginSchema>;
export type RegisterFormValues = z.infer<typeof registerSchema>;
export type AdminCreateAccountValues = z.infer<typeof adminCreateAccountSchema>;
