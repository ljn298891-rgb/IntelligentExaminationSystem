import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test, vi } from 'vitest';
import { EmptyState } from './EmptyState';
import { ErrorState } from './ErrorState';
import { LoadingBlock } from './LoadingBlock';
import { StatCard } from './StatCard';

test('StatCard renders the stat summary content', () => {
  render(
    <StatCard
      label="Accuracy"
      value="92%"
      description="Across the last three exams"
      tone="positive"
    />
  );

  expect(screen.getByRole('article')).toHaveTextContent('Accuracy');
  expect(screen.getByRole('article')).toHaveTextContent('92%');
  expect(screen.getByRole('article')).toHaveTextContent('Across the last three exams');
});

test('EmptyState renders a primary action when provided', async () => {
  const user = userEvent.setup();
  const onAction = vi.fn();

  render(
    <EmptyState
      title="No exams yet"
      description="Publish the first exam to fill this space."
      actionLabel="Create exam"
      onAction={onAction}
    />
  );

  await user.click(screen.getByRole('button', { name: 'Create exam' }));

  expect(onAction).toHaveBeenCalledOnce();
  expect(screen.getByText('No exams yet')).toBeInTheDocument();
  expect(screen.getByText('Publish the first exam to fill this space.')).toBeInTheDocument();
});

test('LoadingBlock exposes a busy status and label', () => {
  render(<LoadingBlock label="Loading exam session" lines={4} />);

  expect(screen.getByRole('status')).toHaveTextContent('Loading exam session');
  expect(screen.getByRole('status')).toHaveAttribute('aria-busy', 'true');
});

test('ErrorState renders a retry button when a handler is provided', async () => {
  const user = userEvent.setup();
  const onRetry = vi.fn();

  render(
    <ErrorState
      title="Unable to load"
      description="The learner profile request failed."
      retryLabel="Try again"
      onRetry={onRetry}
    />
  );

  await user.click(screen.getByRole('button', { name: 'Try again' }));

  expect(onRetry).toHaveBeenCalledOnce();
  expect(screen.getByText('Unable to load')).toBeInTheDocument();
  expect(screen.getByText('The learner profile request failed.')).toBeInTheDocument();
});
