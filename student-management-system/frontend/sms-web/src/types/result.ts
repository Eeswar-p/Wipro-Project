export type ResultStatus = 'DRAFT' | 'PUBLISHED';
export type ResultOutcome = 'PASS' | 'FAIL';

export interface ExamResultResponse {
  id: number;
  studentId: number;
  authUserId: number;
  offeringId: number;
  academicTerm: string;
  semester: number;
  credits: number;
  courseCode: string;
  courseTitle: string;
  internalMarks?: number;
  externalMarks?: number;
  totalMarks?: number;
  grade?: string;
  gradePoint?: number;
  status: ResultStatus;
  publishedAt?: string;
}

export interface SemesterSummaryResponse {
  id: number;
  studentId: number;
  semester: number;
  academicTerm: string;
  totalCredits: number;
  earnedCredits: number;
  sgpa: number;
  cgpa: number;
  resultStatus: ResultOutcome;
  publishedAt: string;
  courses: ExamResultResponse[];
}

export interface TranscriptResponse {
  studentId: number;
  cgpa: number;
  semesters: SemesterSummaryResponse[];
  results: ExamResultResponse[];
}

export interface DepartmentSummaryResponse {
  departmentId: number;
  academicTerm?: string;
  semester?: number;
  studentCount: number;
  passCount: number;
  failCount: number;
  passPercentage: number;
  averageSgpa: number;
  highestSgpa: number;
  gradeDistribution: Record<string, number>;
}
