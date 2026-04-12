import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, expect, test, vi } from 'vitest';

vi.mock('../../../shared/api/exams', async () => {
  const actual = await vi.importActual<typeof import('../../../shared/api/exams')>(
    '../../../shared/api/exams'
  );
  return {
    ...actual,
    getExamSessionDetail: vi.fn(),
    saveExamAnswer: vi.fn(),
    submitExam: vi.fn()
  };
});

import { AUTH_STORAGE_KEY, AuthProvider } from '../../../shared/auth/AuthProvider';
import { getExamSessionDetail, saveExamAnswer, submitExam } from '../../../shared/api/exams';
import { ExamResultPage } from './ExamResultPage';
import { ExamSessionPage } from './ExamSessionPage';

const getExamSessionDetailMock = vi.mocked(getExamSessionDetail);
const saveExamAnswerMock = vi.mocked(saveExamAnswer);
const submitExamMock = vi.mocked(submitExam);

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
  window.sessionStorage.clear();
  seedStudentSession();
  getExamSessionDetailMock.mockReset();
  saveExamAnswerMock.mockReset();
  submitExamMock.mockReset();
});

test('loads the session detail and saves an answer', async () => {
  const user = userEvent.setup();
  getExamSessionDetailMock.mockResolvedValue({
    sessionId: 301,
    examId: 88,
    studentId: 7,
    examTitle: 'Database Final Exam',
    generatedPaperId: 201,
    durationMinutes: 120,
    questionCount: 1,
    startedAt: '2026-04-20T09:00:00',
    expectedEndAt: '2026-04-20T11:00:00',
    status: 'IN_PROGRESS',
    submitLocked: false,
    remainingSeconds: 3600,
    questions: [
      {
        questionId: 9001,
        displayOrder: 1,
        score: 5,
        type: 'SINGLE_CHOICE',
        stem: 'What is 2 + 2?',
        difficulty: 'EASY',
        savedAnswer: null,
        answeredAt: null,
        options: [
          { optionLabel: 'A', optionContent: '3' },
          { optionLabel: 'B', optionContent: '4' }
        ]
      }
    ]
  });
  saveExamAnswerMock.mockResolvedValue({ sessionId: 301, questionId: 9001 });

  render(
    <AuthProvider>
      <MemoryRouter initialEntries={['/student/sessions/301']}>
        <Routes>
          <Route path="/student/sessions/:sessionId" element={<ExamSessionPage />} />
        </Routes>
      </MemoryRouter>
    </AuthProvider>
  );

  await waitFor(() => {
    expect(screen.getByText('What is 2 + 2?')).toBeInTheDocument();
  });

  await user.click(screen.getByLabelText(/B\./));
  await user.click(screen.getByRole('button', { name: 'Save answer' }));

  await waitFor(() => {
    expect(saveExamAnswerMock).toHaveBeenCalledWith(301, {
      questionId: 9001,
      answerContent: 'B'
    });
  });

  expect(screen.getByText('Saved')).toBeInTheDocument();
});

test('submits the exam and navigates to the result page', async () => {
  const user = userEvent.setup();
  getExamSessionDetailMock.mockResolvedValue({
    sessionId: 301,
    examId: 88,
    studentId: 7,
    examTitle: 'Database Final Exam',
    generatedPaperId: 201,
    durationMinutes: 120,
    questionCount: 1,
    startedAt: '2026-04-20T09:00:00',
    expectedEndAt: '2026-04-20T11:00:00',
    status: 'IN_PROGRESS',
    submitLocked: false,
    remainingSeconds: 3600,
    questions: [
      {
        questionId: 9001,
        displayOrder: 1,
        score: 5,
        type: 'SINGLE_CHOICE',
        stem: 'What is 2 + 2?',
        difficulty: 'EASY',
        savedAnswer: 'B',
        answeredAt: '2026-04-20T09:05:00',
        options: [
          { optionLabel: 'A', optionContent: '3' },
          { optionLabel: 'B', optionContent: '4' }
        ]
      }
    ]
  });
  submitExamMock.mockResolvedValue({
    sessionId: 301,
    examId: 88,
    studentId: 7,
    status: 'SUBMITTED',
    totalScore: 95,
    objectiveScore: 95,
    subjectiveScore: 0,
    submittedAt: '2026-04-20T10:45:00',
    analysisSnapshotId: 801
  });

  render(
    <AuthProvider>
      <MemoryRouter initialEntries={['/student/sessions/301']}>
        <Routes>
          <Route path="/student/sessions/:sessionId" element={<ExamSessionPage />} />
          <Route path="/student/results/:sessionId" element={<ExamResultPage />} />
        </Routes>
      </MemoryRouter>
    </AuthProvider>
  );

  await waitFor(() => {
    expect(screen.getByText('What is 2 + 2?')).toBeInTheDocument();
  });

  await user.click(screen.getByRole('button', { name: 'Submit exam' }));

  await waitFor(() => {
    expect(submitExamMock).toHaveBeenCalledWith(301);
  });

  expect(screen.getByText('Your exam result is ready')).toBeInTheDocument();
  expect(screen.getByLabelText('Total score')).toHaveTextContent('95');
  expect(screen.getByLabelText('Analytics snapshot')).toHaveTextContent('801');
});
