import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, expect, test, vi } from 'vitest';

vi.mock('../../../shared/api/admin', async () => {
  const actual = await vi.importActual<typeof import('../../../shared/api/admin')>(
    '../../../shared/api/admin'
  );

  return {
    ...actual,
    createQuestion: vi.fn()
  };
});

import { createQuestion } from '../../../shared/api/admin';
import { QuestionPage } from './QuestionPage';

const createQuestionMock = vi.mocked(createQuestion);

beforeEach(() => {
  createQuestionMock.mockReset();
});

test('submits a single-choice question with options and correct answer metadata', async () => {
  const user = userEvent.setup();
  createQuestionMock.mockResolvedValue({ id: 201 });

  render(
    <MemoryRouter>
      <QuestionPage />
    </MemoryRouter>
  );

  await user.type(screen.getByLabelText('Stem'), 'Which keyword creates an object in Java?');
  await user.clear(screen.getByLabelText('Option A'));
  await user.type(screen.getByLabelText('Option A'), 'make');
  await user.clear(screen.getByLabelText('Option B'));
  await user.type(screen.getByLabelText('Option B'), 'new');
  await user.clear(screen.getByLabelText('Option C'));
  await user.type(screen.getByLabelText('Option C'), 'class');
  await user.clear(screen.getByLabelText('Option D'));
  await user.type(screen.getByLabelText('Option D'), 'create');
  await user.click(screen.getByLabelText('Correct option B'));
  await user.click(screen.getByRole('button', { name: 'Create question' }));

  await waitFor(() => {
    expect(createQuestionMock).toHaveBeenCalledWith({
      courseId: 1,
      type: 'SINGLE_CHOICE',
      stem: 'Which keyword creates an object in Java?',
      difficulty: 0.3,
      score: 5,
      discrimination: 0.5,
      status: 'PUBLISHED',
      knowledgeIds: [1],
      options: [
        { label: 'A', content: 'make', isCorrect: false },
        { label: 'B', content: 'new', isCorrect: true },
        { label: 'C', content: 'class', isCorrect: false },
        { label: 'D', content: 'create', isCorrect: false }
      ]
    });
  });

  expect(screen.getByText('Question created (#201).')).toBeInTheDocument();
});
