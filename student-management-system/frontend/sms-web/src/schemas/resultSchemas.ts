import { z } from 'zod';

export const internalMarksEntrySchema = z.object({
  marks: z.coerce.number().min(0, 'Min 0').max(40, 'Max internal marks is 40'),
});

export const externalMarksEntrySchema = z.object({
  marks: z.coerce.number().min(0, 'Min 0').max(60, 'Max external marks is 60'),
});

export const updateResultSchema = z.object({
  internalMarks: z.coerce.number().min(0).max(40).optional(),
  externalMarks: z.coerce.number().min(0).max(60).optional(),
});

export const publishResultsSchema = z.object({
  academicTerm: z.string().min(1, 'Academic term is required'),
  semester: z.coerce.number().int().min(1).max(10),
  offeringId: z.preprocess(
    (v) => (v === '' || v === null || v === undefined ? undefined : Number(v)),
    z.number().int().positive().optional(),
  ),
});

export type PublishResultsFormValues = z.infer<typeof publishResultsSchema>;
export type UpdateResultFormValues = z.infer<typeof updateResultSchema>;
