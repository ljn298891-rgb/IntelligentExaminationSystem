import { apiRequest, type ApiResponse } from './client';

export interface StudentDashboardSummaryResponse {
  studentId: number;
  availableExamCount: number;
  latestResult: {
    totalExamCount: number | null;
    avgScore: number | null;
    latestScore: number | null;
    overallMastery: number | null;
    weakKnowledgeCount: number | null;
    lastAnalyzedAt: string | null;
  } | null;
  latestRecommendation: {
    snapshotId: number | null;
    recommendationCount: number | null;
    generatedAt: string | null;
  } | null;
}

export interface StudentAvailableExamResponse {
  examId: number;
  title: string;
  status: string;
  startTime: string | null;
  endTime: string | null;
  durationMinutes: number | null;
  questionCount: number | null;
}

async function requestData<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await apiRequest<ApiResponse<T>>(path, options);

  if (!response.success) {
    throw new Error(response.message || 'Request failed');
  }

  return response.data;
}

export function getStudentDashboardSummary(studentId: number) {
  return requestData<StudentDashboardSummaryResponse>(
    `/api/student/dashboard/${studentId}/summary`,
    {
      method: 'GET'
    }
  );
}

export function getAvailableExams() {
  return requestData<StudentAvailableExamResponse[]>('/api/exams?status=PUBLISHED', {
    method: 'GET'
  });
}
