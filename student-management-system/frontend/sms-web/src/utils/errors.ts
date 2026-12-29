import axios from 'axios';
import type { ProblemDetail } from '../types/api';

export interface ApiError {
  status: number;
  title: string;
  message: string;
  traceId?: string;
  errorCode?: string;
  errors?: Record<string, string>;
}

export function parseApiError(error: unknown, fallbackMessage = 'An unexpected error occurred'): ApiError {
  if (axios.isAxiosError(error)) {
    const status = error.response?.status ?? 0;
    const data = error.response?.data as ProblemDetail | undefined;
    return {
      status,
      title: data?.title ?? (status ? `HTTP ${status}` : 'Network Error'),
      message: data?.detail ?? error.message ?? fallbackMessage,
      traceId: data?.traceId,
      errorCode: data?.errorCode,
      errors: data?.errors,
    };
  }
  if (error instanceof Error) {
    return { status: 0, title: 'Error', message: error.message };
  }
  return { status: 0, title: 'Error', message: fallbackMessage };
}

