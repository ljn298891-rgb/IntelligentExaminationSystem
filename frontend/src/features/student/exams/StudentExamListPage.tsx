import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getAvailableExams, type StudentAvailableExamResponse } from '../../../shared/api/student';
import { EmptyState } from '../../../shared/components/EmptyState';
import { ErrorState } from '../../../shared/components/ErrorState';
import { LoadingBlock } from '../../../shared/components/LoadingBlock';

export function StudentExamListPage() {
  const [exams, setExams] = useState<StudentAvailableExamResponse[]>([]);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    let active = true;

    async function loadExams() {
      try {
        setIsLoading(true);
        setErrorMessage(null);
        const nextExams = await getAvailableExams();

        if (active) {
          setExams(nextExams);
        }
      } catch (error) {
        if (active) {
          setErrorMessage(error instanceof Error ? error.message : 'Unable to load exams.');
        }
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    }

    void loadExams();

    return () => {
      active = false;
    };
  }, []);

  if (isLoading) {
    return <LoadingBlock label="Loading available exams" lines={3} />;
  }

  if (errorMessage) {
    return <ErrorState title="Unable to load exams" description={errorMessage} />;
  }

  if (exams.length === 0) {
    return (
      <EmptyState
        title="No published exams right now"
        description="Your instructors have not released an exam yet. Check back after the next publishing cycle."
      />
    );
  }

  return (
    <section className="workspace-stack">
      <div>
        <p className="eyebrow">Exam entry</p>
        <h2 className="section-title">Available exams</h2>
      </div>
      <div className="panel-grid">
        {exams.map((exam) => (
          <article key={exam.examId} className="panel-card">
            <h3 className="panel-title">{exam.title}</h3>
            <p className="section-copy">Duration: {exam.durationMinutes ?? 'N/A'} minutes</p>
            <p className="section-copy">Question count: {exam.questionCount ?? 'N/A'}</p>
            <Link className="primary-link" to={`/student/exams/${exam.examId}/start`}>
              Review and start
            </Link>
          </article>
        ))}
      </div>
    </section>
  );
}
