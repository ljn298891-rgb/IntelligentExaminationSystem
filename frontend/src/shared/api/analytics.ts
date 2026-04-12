import { apiRequest, type ApiResponse } from './client';

export interface LearnerProfileResponse {
  studentId: number;
  totalExamCount: number | null;
  avgScore: number | null;
  latestScore: number | null;
  overallMastery: number | null;
  weakKnowledgeCount: number | null;
  lastAnalyzedAt: string | null;
}

export interface LearnerKnowledgeMasteryItemResponse {
  knowledgeId: number;
  knowledgeName: string;
  attemptCount: number;
  masteryScore: number;
  weak: boolean;
  lastAnalyzedAt: string | null;
}

export interface LearnerRecommendationItemResponse {
  knowledgeId: number;
  recommendationType: string;
  status: string;
  reasonText: string;
  strategyCode: string;
  strategyVersion: string;
  targetMasteryBand: string;
  difficultyPolicy: string;
  questionIds: number[];
}

export interface LatestLearnerRecommendationsResponse {
  snapshotId: number;
  recommendations: LearnerRecommendationItemResponse[];
}

export interface LearnerAnalysisSnapshotResponse {
  snapshotId: number;
  totalScore: number;
  overallMastery: number;
  weakKnowledgeCount: number;
  generatedAt: string | null;
}

async function requestData<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await apiRequest<ApiResponse<T>>(path, options);

  if (!response.success) {
    throw new Error(response.message || 'Request failed');
  }

  return response.data;
}

export function getLearnerProfile(studentId: number) {
  return requestData<LearnerProfileResponse>(`/api/learner-profiles/${studentId}`, {
    method: 'GET'
  });
}

export function getLearnerMastery(studentId: number) {
  return requestData<LearnerKnowledgeMasteryItemResponse[]>(
    `/api/learner-profiles/${studentId}/mastery`,
    {
      method: 'GET'
    }
  );
}

export function getLatestLearnerRecommendations(studentId: number) {
  return requestData<LatestLearnerRecommendationsResponse>(
    `/api/learner-profiles/${studentId}/recommendations/latest`,
    {
      method: 'GET'
    }
  );
}

export function getAnalysisSnapshots(studentId: number) {
  return requestData<LearnerAnalysisSnapshotResponse[]>(
    `/api/learner-profiles/${studentId}/analysis-snapshots`,
    {
      method: 'GET'
    }
  );
}
