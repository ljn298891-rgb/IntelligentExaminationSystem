import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, expect, test, vi } from 'vitest';

vi.mock('../../shared/api/analytics', async () => {
  const actual = await vi.importActual<typeof import('../../shared/api/analytics')>(
    '../../shared/api/analytics'
  );
  return {
    ...actual,
    getLearnerProfile: vi.fn(),
    getLearnerMastery: vi.fn(),
    getLatestLearnerRecommendations: vi.fn(),
    getAnalysisSnapshots: vi.fn()
  };
});

import { AUTH_STORAGE_KEY, AuthProvider } from '../../shared/auth/AuthProvider';
import {
  getAnalysisSnapshots,
  getLatestLearnerRecommendations,
  getLearnerMastery,
  getLearnerProfile
} from '../../shared/api/analytics';
import { AdminAnalyticsPage } from '../admin/analytics/AdminAnalyticsPage';
import { StudentProfilePage } from './analytics/StudentProfilePage';
import { StudentRecommendationsPage } from './analytics/StudentRecommendationsPage';

const getLearnerProfileMock = vi.mocked(getLearnerProfile);
const getLearnerMasteryMock = vi.mocked(getLearnerMastery);
const getLatestLearnerRecommendationsMock = vi.mocked(getLatestLearnerRecommendations);
const getAnalysisSnapshotsMock = vi.mocked(getAnalysisSnapshots);

function seedStudentSession() {
  window.localStorage.setItem(
    AUTH_STORAGE_KEY,
    JSON.stringify({
      userId: 7,
      username: 'student1',
      role: 'student',
      token: 'student-token'
    })
  );
}

beforeEach(() => {
  window.localStorage.clear();
  seedStudentSession();
  getLearnerProfileMock.mockReset();
  getLearnerMasteryMock.mockReset();
  getLatestLearnerRecommendationsMock.mockReset();
  getAnalysisSnapshotsMock.mockReset();
});

test('renders the student profile and mastery data', async () => {
  getLearnerProfileMock.mockResolvedValue({
    studentId: 7,
    totalExamCount: 3,
    avgScore: 88,
    latestScore: 91,
    overallMastery: 0.73,
    weakKnowledgeCount: 2,
    lastAnalyzedAt: '2026-04-12T16:00:00'
  });
  getLearnerMasteryMock.mockResolvedValue([
    {
      knowledgeId: 101,
      knowledgeName: 'Transactions',
      attemptCount: 4,
      masteryScore: 0.45,
      weak: true,
      lastAnalyzedAt: '2026-04-12T16:00:00'
    }
  ]);
  getAnalysisSnapshotsMock.mockResolvedValue([
    {
      snapshotId: 801,
      totalScore: 91,
      overallMastery: 0.73,
      weakKnowledgeCount: 2,
      generatedAt: '2026-04-12T16:00:00'
    }
  ]);

  render(
    <AuthProvider>
      <MemoryRouter>
        <StudentProfilePage />
      </MemoryRouter>
    </AuthProvider>
  );

  await waitFor(() => {
    expect(screen.getByText('Your mastery snapshot')).toBeInTheDocument();
  });

  expect(screen.getByText('Transactions')).toBeInTheDocument();
  expect(screen.getByText('Snapshot #801')).toBeInTheDocument();
});

test('renders student recommendations and admin analytics lookup', async () => {
  const user = userEvent.setup();
  getLatestLearnerRecommendationsMock.mockResolvedValue({
    snapshotId: 801,
    recommendations: [
      {
        knowledgeId: 101,
        recommendationType: 'PRACTICE',
        status: 'ACTIVE',
        reasonText: 'Focus on transaction anomalies and locking patterns.',
        strategyCode: 'adaptive-difficulty',
        strategyVersion: 'v1',
        targetMasteryBand: '0_40_TO_0_59',
        difficultyPolicy: 'MEDIUM_THEN_LOW',
        questionIds: [9101, 9102]
      }
    ]
  });
  getLearnerProfileMock.mockResolvedValue({
    studentId: 7,
    totalExamCount: 3,
    avgScore: 88,
    latestScore: 91,
    overallMastery: 0.73,
    weakKnowledgeCount: 2,
    lastAnalyzedAt: '2026-04-12T16:00:00'
  });
  getLearnerMasteryMock.mockResolvedValue([
    {
      knowledgeId: 101,
      knowledgeName: 'Transactions',
      attemptCount: 4,
      masteryScore: 0.45,
      weak: true,
      lastAnalyzedAt: '2026-04-12T16:00:00'
    }
  ]);

  render(
    <AuthProvider>
      <MemoryRouter>
        <>
          <StudentRecommendationsPage />
          <AdminAnalyticsPage />
        </>
      </MemoryRouter>
    </AuthProvider>
  );

  await waitFor(() => {
    expect(screen.getByText('Targeted follow-up questions')).toBeInTheDocument();
  });

  expect(screen.getByText('Question IDs: 9101, 9102')).toBeInTheDocument();

  await user.click(screen.getByRole('button', { name: 'Load analytics' }));

  await waitFor(() => {
    expect(getLearnerProfileMock).toHaveBeenCalledWith(7);
  });

  expect(screen.getByText('Inspect a learner analytics snapshot')).toBeInTheDocument();
});
