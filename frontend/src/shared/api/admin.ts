import { apiRequest, type ApiResponse } from './client';

export interface KnowledgePointCreateRequest {
  courseId: number;
  parentId?: number | null;
  code: string;
  name: string;
  level: number;
}

export interface QuestionCreateRequest {
  courseId: number;
  type: string;
  stem: string;
  difficulty: number;
  score: number;
  discrimination: number;
  status: string;
  knowledgeIds: number[];
  options?: QuestionOptionRequest[];
}

export interface QuestionOptionRequest {
  label: string;
  content: string;
  isCorrect: boolean;
}

export interface PaperTemplateRuleRequest {
  questionType: string;
  questionCount: number;
  scorePerQuestion: number;
  requiredKnowledgeIds: number[];
}

export interface PaperTemplateCreateRequest {
  name: string;
  courseId: number;
  targetDifficulty: number;
  totalScore: number;
  durationMinutes: number;
  status: string;
  rules: PaperTemplateRuleRequest[];
}

export interface GeneratePaperRequest {
  templateId: number;
  generator: string;
  populationSize: number;
  maxGenerations: number;
}

export interface AdminDashboardSummaryResponse {
  knowledgePointCount: number;
  questionCount: number;
  templateCount: number;
  generatedPaperCount: number;
  examCount: number;
  latestLearnerProfile: {
    studentId: number | null;
    totalExamCount: number | null;
    avgScore: number | null;
    latestScore: number | null;
    overallMastery: number | null;
    weakKnowledgeCount: number | null;
    lastAnalyzedAt: string | null;
  } | null;
}

export interface GenerationSummaryResponse {
  paperId: number;
  templateId: number;
  fitness: number;
  generationCount: number;
  questionCount: number;
  status: string;
}

type ResourceRecord = Record<string, unknown>;

async function requestData<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await apiRequest<ApiResponse<T>>(path, options);

  if (!response.success) {
    throw new Error(response.message || 'Request failed');
  }

  return response.data;
}

export function getAdminDashboardSummary() {
  return requestData<AdminDashboardSummaryResponse>('/api/admin/dashboard/summary', {
    method: 'GET'
  });
}

export function createKnowledgePoint(request: KnowledgePointCreateRequest) {
  return requestData<ResourceRecord>('/api/knowledge-points', {
    method: 'POST',
    body: JSON.stringify(request)
  });
}

export function createQuestion(request: QuestionCreateRequest) {
  return requestData<ResourceRecord>('/api/questions', {
    method: 'POST',
    body: JSON.stringify(request)
  });
}

export function createPaperTemplate(request: PaperTemplateCreateRequest) {
  return requestData<ResourceRecord>('/api/paper-templates', {
    method: 'POST',
    body: JSON.stringify(request)
  });
}

export function generatePaper(request: GeneratePaperRequest) {
  return requestData<GenerationSummaryResponse>('/api/papers/generate', {
    method: 'POST',
    body: JSON.stringify(request)
  });
}
