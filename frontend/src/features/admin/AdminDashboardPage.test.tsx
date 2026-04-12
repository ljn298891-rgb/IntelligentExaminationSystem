import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, expect, test, vi } from 'vitest';

vi.mock('../../shared/api/admin', async () => {
  const actual = await vi.importActual<typeof import('../../shared/api/admin')>(
    '../../shared/api/admin'
  );

  return {
    ...actual,
    getAdminDashboardSummary: vi.fn(),
    createKnowledgePoint: vi.fn()
  };
});

import { createKnowledgePoint, getAdminDashboardSummary } from '../../shared/api/admin';
import { AdminDashboardPage } from './AdminDashboardPage';
import { KnowledgePointPage } from './knowledge/KnowledgePointPage';

const getAdminDashboardSummaryMock = vi.mocked(getAdminDashboardSummary);
const createKnowledgePointMock = vi.mocked(createKnowledgePoint);

beforeEach(() => {
  getAdminDashboardSummaryMock.mockReset();
  createKnowledgePointMock.mockReset();
});

test('renders dashboard summary cards and learner analytics snippet', async () => {
  getAdminDashboardSummaryMock.mockResolvedValue({
    knowledgePointCount: 18,
    questionCount: 46,
    templateCount: 5,
    generatedPaperCount: 7,
    examCount: 3,
    latestLearnerProfile: {
      studentId: 9,
      totalExamCount: 4,
      avgScore: 86.5,
      latestScore: 92,
      overallMastery: 0.72,
      weakKnowledgeCount: 2,
      lastAnalyzedAt: '2026-04-12T15:00:00'
    }
  });

  render(
    <MemoryRouter>
      <AdminDashboardPage />
    </MemoryRouter>
  );

  expect(screen.getByRole('status')).toHaveTextContent('Loading admin dashboard');

  await waitFor(() => {
    expect(screen.getByText('Build, assemble, and publish with one workspace')).toBeInTheDocument();
  });

  expect(screen.getByText('46')).toBeInTheDocument();
  expect(screen.getByText('Most recent analytics snapshot')).toBeInTheDocument();
  expect(screen.getByText('92')).toBeInTheDocument();
});

test('submits the knowledge point form and shows success feedback', async () => {
  const user = userEvent.setup();
  createKnowledgePointMock.mockResolvedValue({ id: 101 });

  render(
    <MemoryRouter>
      <KnowledgePointPage />
    </MemoryRouter>
  );

  await user.type(screen.getByLabelText('Code'), 'DB-NF');
  await user.type(screen.getByLabelText('Name'), 'Normal Forms');
  await user.click(screen.getByRole('button', { name: 'Create knowledge point' }));

  await waitFor(() => {
    expect(createKnowledgePointMock).toHaveBeenCalledWith({
      courseId: 1,
      parentId: null,
      code: 'DB-NF',
      name: 'Normal Forms',
      level: 1
    });
  });

  expect(screen.getByText('Knowledge point created (#101).')).toBeInTheDocument();
});
