import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, expect, test, vi } from 'vitest';

vi.mock('../../shared/api/student', async () => {
  const actual = await vi.importActual<typeof import('../../shared/api/student')>(
    '../../shared/api/student'
  );
  return {
    ...actual,
    getStudentDashboardSummary: vi.fn(),
    getAvailableExams: vi.fn()
  };
});

vi.mock('../../shared/api/exams', async () => {
  const actual = await vi.importActual<typeof import('../../shared/api/exams')>(
    '../../shared/api/exams'
  );
  return {
    ...actual,
    getExamDetail: vi.fn(),
    startExamSession: vi.fn()
  };
});

import { StudentHomePage } from './StudentHomePage';
import { ExamStartPage } from './exams/ExamStartPage';
import { StudentExamListPage } from './exams/StudentExamListPage';
import { getStudentDashboardSummary, getAvailableExams } from '../../shared/api/student';
import { getExamDetail, startExamSession } from '../../shared/api/exams';
import { AUTH_STORAGE_KEY, AuthProvider } from '../../shared/auth/AuthProvider';

const getStudentDashboardSummaryMock = vi.mocked(getStudentDashboardSummary);
const getAvailableExamsMock = vi.mocked(getAvailableExams);
const getExamDetailMock = vi.mocked(getExamDetail);
const startExamSessionMock = vi.mocked(startExamSession);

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
  getStudentDashboardSummaryMock.mockReset();
  getAvailableExamsMock.mockReset();
  getExamDetailMock.mockReset();
  startExamSessionMock.mockReset();
});

test('renders the student dashboard summary cards', async () => {
  getStudentDashboardSummaryMock.mockResolvedValue({
    studentId: 7,
    availableExamCount: 2,
    latestResult: {
      totalExamCount: 3,
      avgScore: 88,
      latestScore: 91,
      overallMastery: 0.73,
      weakKnowledgeCount: 2,
      lastAnalyzedAt: '2026-04-12T10:00:00'
    },
    latestRecommendation: {
      snapshotId: 5,
      recommendationCount: 4,
      generatedAt: '2026-04-12T10:05:00'
    }
  });

  render(
    <AuthProvider>
      <MemoryRouter>
        <StudentHomePage />
      </MemoryRouter>
    </AuthProvider>
  );

  await waitFor(() => {
    expect(screen.getByText('Stay ready for your next exam session')).toBeInTheDocument();
  });

  expect(screen.getByText('2')).toBeInTheDocument();
  expect(screen.getByText('91')).toBeInTheDocument();
});

test('lists available exams and starts a session from the exam start page', async () => {
  const user = userEvent.setup();
  getAvailableExamsMock.mockResolvedValue([
    {
      examId: 88,
      title: 'Database Final Exam',
      status: 'PUBLISHED',
      startTime: '2026-04-20T09:00:00',
      endTime: '2026-04-20T11:00:00',
      durationMinutes: 120,
      questionCount: 12
    }
  ]);
  getExamDetailMock.mockResolvedValue({
    title: 'Database Final Exam',
    durationMinutes: 120,
    generatedPaperId: 201,
    questionCount: 12
  });
  startExamSessionMock.mockResolvedValue({ sessionId: 301 });

  render(
    <AuthProvider>
      <MemoryRouter initialEntries={['/student/exams']}>
        <Routes>
          <Route path="/student/exams" element={<StudentExamListPage />} />
          <Route path="/student/exams/:examId/start" element={<ExamStartPage />} />
          <Route path="/student/sessions/:sessionId" element={<p>Session page stub</p>} />
        </Routes>
      </MemoryRouter>
    </AuthProvider>
  );

  await waitFor(() => {
    expect(screen.getByText('Database Final Exam')).toBeInTheDocument();
  });

  await user.click(screen.getByRole('link', { name: 'Review and start' }));

  await waitFor(() => {
    expect(screen.getByText('Review the exam basics below, then launch your session when you are ready.')).toBeInTheDocument();
  });

  await user.click(screen.getByRole('button', { name: 'Start exam session' }));

  await waitFor(() => {
    expect(startExamSessionMock).toHaveBeenCalledWith({
      examId: 88,
      studentId: 7
    });
  });

  expect(screen.getByText('Session page stub')).toBeInTheDocument();
});
