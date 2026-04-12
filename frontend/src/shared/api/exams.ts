import { apiRequest, type ApiResponse } from './client';

export interface ExamDetailResponse {
  title: string;
  durationMinutes: number | null;
  generatedPaperId: number | null;
  questionCount: number | null;
}

export interface StartExamRequest {
  examId: number;
  studentId: number;
}

export interface ExamSessionResponse {
  sessionId: number;
}

export interface SaveAnswerRequest {
  questionId: number;
  answerContent: string;
}

export interface SubmitExamRequest {
  [key: string]: never;
}

export interface ExamSessionOptionResponse {
  optionLabel: string;
  optionContent: string;
}

export interface ExamSessionQuestionResponse {
  questionId: number;
  displayOrder: number;
  score: number;
  type: string;
  stem: string;
  difficulty: string | null;
  savedAnswer: string | null;
  answeredAt: string | null;
  options: ExamSessionOptionResponse[];
}

export interface ExamSessionDetailResponse {
  sessionId: number;
  examId: number;
  studentId: number;
  examTitle: string;
  generatedPaperId: number;
  durationMinutes: number;
  questionCount: number;
  startedAt: string | null;
  expectedEndAt: string | null;
  status: string;
  submitLocked: boolean;
  remainingSeconds: number;
  questions: ExamSessionQuestionResponse[];
}

export interface SubmitExamResponse {
  sessionId: number;
  examId: number;
  studentId: number;
  status: string;
  totalScore: number;
  objectiveScore: number;
  subjectiveScore: number;
  submittedAt: string;
  analysisSnapshotId: number | null;
}

async function requestData<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await apiRequest<ApiResponse<T>>(path, options);

  if (!response.success) {
    throw new Error(response.message || 'Request failed');
  }

  return response.data;
}

export function getExamDetail(examId: number) {
  return requestData<ExamDetailResponse>(`/api/exams/${examId}`, {
    method: 'GET'
  });
}

export function startExamSession(request: StartExamRequest) {
  return requestData<ExamSessionResponse>('/api/exam-sessions/start', {
    method: 'POST',
    body: JSON.stringify(request)
  });
}

export function getExamSessionDetail(sessionId: number) {
  return requestData<ExamSessionDetailResponse>(`/api/exam-sessions/${sessionId}`, {
    method: 'GET'
  });
}

export function saveExamAnswer(sessionId: number, request: SaveAnswerRequest) {
  return requestData<Record<string, number>>(`/api/exam-sessions/${sessionId}/answers`, {
    method: 'POST',
    body: JSON.stringify(request)
  });
}

export function submitExam(sessionId: number, _request: SubmitExamRequest = {}) {
  return requestData<SubmitExamResponse>(`/api/exam-sessions/${sessionId}/submit`, {
    method: 'POST',
    body: JSON.stringify(_request)
  });
}
