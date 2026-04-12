import { beforeEach, expect, test, vi } from 'vitest';
import { apiRequest } from './client';

vi.mock('./client', () => ({
  apiRequest: vi.fn()
}));

import {
  createKnowledgePoint,
  createQuestion,
  createPaperTemplate,
  generatePaper,
  getAdminDashboardSummary,
  type KnowledgePointCreateRequest,
  type QuestionCreateRequest,
  type PaperTemplateCreateRequest,
  type GeneratePaperRequest
} from './admin';
import { getStudentDashboardSummary } from './student';
import {
  getExamDetail,
  getExamSessionDetail,
  saveExamAnswer,
  startExamSession,
  submitExam
} from './exams';
import {
  getAnalysisSnapshots,
  getLatestLearnerRecommendations,
  getLearnerMastery,
  getLearnerProfile
} from './analytics';

const apiRequestMock = vi.mocked(apiRequest);

beforeEach(() => {
  apiRequestMock.mockReset();
});

test('getAdminDashboardSummary fetches the admin dashboard summary endpoint', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: {
      knowledgePointCount: 12,
      questionCount: 24,
      templateCount: 4,
      generatedPaperCount: 7,
      examCount: 3,
      latestLearnerProfile: null
    }
  });

  const summary = await getAdminDashboardSummary();

  expect(summary).toEqual({
    knowledgePointCount: 12,
    questionCount: 24,
    templateCount: 4,
    generatedPaperCount: 7,
    examCount: 3,
    latestLearnerProfile: null
  });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/admin/dashboard/summary', {
    method: 'GET'
  });
});

test('getAdminDashboardSummary rejects failed backend responses', async () => {
  apiRequestMock.mockResolvedValue({
    success: false,
    message: 'dashboard unavailable',
    data: null
  });

  await expect(getAdminDashboardSummary()).rejects.toThrow('dashboard unavailable');
});

test('createQuestion posts the payload to the question endpoint', async () => {
  const request: QuestionCreateRequest = {
    courseId: 99,
    type: 'SINGLE_CHOICE',
    stem: 'What is 2 + 2?',
    difficulty: 0.2,
    score: 5,
    discrimination: 0.8,
    status: 'ACTIVE',
    knowledgeIds: [1, 2],
    options: [
      { label: 'A', content: '3', isCorrect: false },
      { label: 'B', content: '4', isCorrect: true }
    ]
  };

  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: { id: 10 }
  });

  const response = await createQuestion(request);

  expect(response).toEqual({ id: 10 });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/questions', {
    method: 'POST',
    body: JSON.stringify(request)
  });
});

test('createPaperTemplate posts the template payload with nested rules', async () => {
  const request: PaperTemplateCreateRequest = {
    name: 'Midterm template',
    courseId: 8,
    targetDifficulty: 0.5,
    totalScore: 100,
    durationMinutes: 90,
    status: 'ACTIVE',
    rules: [
      {
        questionType: 'SINGLE_CHOICE',
        questionCount: 10,
        targetDifficulty: 0.3
      }
    ]
  };

  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: { id: 88 }
  });

  const response = await createPaperTemplate(request);

  expect(response).toEqual({ id: 88 });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/paper-templates', {
    method: 'POST',
    body: JSON.stringify(request)
  });
});

test('generatePaper posts the generation request to the papers endpoint', async () => {
  const request: GeneratePaperRequest = {
    templateId: 88,
    generator: 'adaptive-ga',
    populationSize: 40,
    maxGenerations: 20
  };

  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: { paperId: 123 }
  });

  const response = await generatePaper(request);

  expect(response).toEqual({ paperId: 123 });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/papers/generate', {
    method: 'POST',
    body: JSON.stringify(request)
  });
});

test('getStudentDashboardSummary fetches the student dashboard summary endpoint', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: {
      studentId: 9,
      availableExamCount: 2,
      latestResult: null,
      latestRecommendation: null
    }
  });

  const summary = await getStudentDashboardSummary(9);

  expect(summary).toEqual({
    studentId: 9,
    availableExamCount: 2,
    latestResult: null,
    latestRecommendation: null
  });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/student/dashboard/9/summary', {
    method: 'GET'
  });
});

test('getExamDetail fetches the exam detail endpoint', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: {
      title: 'Final exam',
      durationMinutes: 120,
      generatedPaperId: 55,
      questionCount: 30
    }
  });

  const detail = await getExamDetail(55);

  expect(detail).toEqual({
    title: 'Final exam',
    durationMinutes: 120,
    generatedPaperId: 55,
    questionCount: 30
  });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/exams/55', {
    method: 'GET'
  });
});

test('startExamSession posts the student exam start payload', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: { sessionId: 501 }
  });

  const response = await startExamSession({
    examId: 55,
    studentId: 9
  });

  expect(response).toEqual({ sessionId: 501 });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/exam-sessions/start', {
    method: 'POST',
    body: JSON.stringify({
      examId: 55,
      studentId: 9
    })
  });
});

test('getExamSessionDetail fetches the session detail endpoint', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: {
      sessionId: 501,
      examId: 55,
      studentId: 9,
      examTitle: 'Final exam',
      generatedPaperId: 77,
      durationMinutes: 120,
      questionCount: 2,
      startedAt: '2026-04-11T10:00:00',
      expectedEndAt: '2026-04-11T12:00:00',
      status: 'STARTED',
      submitLocked: false,
      remainingSeconds: 3600,
      questions: []
    }
  });

  const detail = await getExamSessionDetail(501);

  expect(detail).toEqual({
    sessionId: 501,
    examId: 55,
    studentId: 9,
    examTitle: 'Final exam',
    generatedPaperId: 77,
    durationMinutes: 120,
    questionCount: 2,
    startedAt: '2026-04-11T10:00:00',
    expectedEndAt: '2026-04-11T12:00:00',
    status: 'STARTED',
    submitLocked: false,
    remainingSeconds: 3600,
    questions: []
  });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/exam-sessions/501', {
    method: 'GET'
  });
});

test('saveExamAnswer posts the answer payload for a question', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: { sessionId: 501, questionId: 33 }
  });

  const response = await saveExamAnswer(501, {
    questionId: 33,
    answerContent: 'B'
  });

  expect(response).toEqual({ sessionId: 501, questionId: 33 });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/exam-sessions/501/answers', {
    method: 'POST',
    body: JSON.stringify({
      questionId: 33,
      answerContent: 'B'
    })
  });
});

test('submitExam posts an empty payload to lock in the submission', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: {
      sessionId: 501,
      examId: 55,
      studentId: 9,
      status: 'SUBMITTED',
      totalScore: 88.5,
      objectiveScore: 88.5,
      subjectiveScore: 0,
      submittedAt: '2026-04-12T01:30:00',
      analysisSnapshotId: 901
    }
  });

  const response = await submitExam(501);

  expect(response).toEqual({
    sessionId: 501,
    examId: 55,
    studentId: 9,
    status: 'SUBMITTED',
    totalScore: 88.5,
    objectiveScore: 88.5,
    subjectiveScore: 0,
    submittedAt: '2026-04-12T01:30:00',
    analysisSnapshotId: 901
  });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/exam-sessions/501/submit', {
    method: 'POST',
    body: JSON.stringify({})
  });
});

test('getLearnerProfile fetches the profile endpoint', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: {
      studentId: 9,
      totalExamCount: 6,
      avgScore: 86.5,
      latestScore: 91,
      overallMastery: 0.72,
      weakKnowledgeCount: 3,
      lastAnalyzedAt: '2026-04-11T11:30:00'
    }
  });

  const profile = await getLearnerProfile(9);

  expect(profile).toEqual({
    studentId: 9,
    totalExamCount: 6,
    avgScore: 86.5,
    latestScore: 91,
    overallMastery: 0.72,
    weakKnowledgeCount: 3,
    lastAnalyzedAt: '2026-04-11T11:30:00'
  });
  expect(apiRequestMock).toHaveBeenCalledWith('/api/learner-profiles/9', {
    method: 'GET'
  });
});

test('getLearnerMastery fetches the mastery endpoint', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: [
      {
        knowledgeId: 11,
        knowledgeName: 'Fractions',
        attemptCount: 5,
        masteryScore: 0.4,
        weak: true,
        lastAnalyzedAt: '2026-04-11T11:30:00'
      }
    ]
  });

  const mastery = await getLearnerMastery(9);

  expect(mastery).toEqual([
    {
      knowledgeId: 11,
      knowledgeName: 'Fractions',
      attemptCount: 5,
      masteryScore: 0.4,
      weak: true,
      lastAnalyzedAt: '2026-04-11T11:30:00'
    }
  ]);
  expect(apiRequestMock).toHaveBeenCalledWith('/api/learner-profiles/9/mastery', {
    method: 'GET'
  });
});

test('getLatestLearnerRecommendations fetches the latest recommendation set', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: {
      snapshotId: 44,
      recommendations: []
    }
  });

  const recommendations = await getLatestLearnerRecommendations(9);

  expect(recommendations).toEqual({
    snapshotId: 44,
    recommendations: []
  });
  expect(apiRequestMock).toHaveBeenCalledWith(
    '/api/learner-profiles/9/recommendations/latest',
    {
      method: 'GET'
    }
  );
});

test('getAnalysisSnapshots fetches learner analysis history', async () => {
  apiRequestMock.mockResolvedValue({
    success: true,
    message: 'ok',
    data: [
      {
        snapshotId: 44,
        totalScore: 88,
        overallMastery: 0.7,
        weakKnowledgeCount: 2,
        generatedAt: '2026-04-11T11:30:00'
      }
    ]
  });

  const snapshots = await getAnalysisSnapshots(9);

  expect(snapshots).toEqual([
    {
      snapshotId: 44,
      totalScore: 88,
      overallMastery: 0.7,
      weakKnowledgeCount: 2,
      generatedAt: '2026-04-11T11:30:00'
    }
  ]);
  expect(apiRequestMock).toHaveBeenCalledWith('/api/learner-profiles/9/analysis-snapshots', {
    method: 'GET'
  });
});
