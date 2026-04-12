# Online Examination Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the Phase 3 backend online-examination flow: exam publishing, exam session lifecycle, answer persistence, Redis-backed runtime state, submission, and basic scoring.

**Architecture:** Extend the current Spring Boot modular monolith with a dedicated `exam` module that sits on top of the existing paper-generation results. MySQL stores durable exam definitions, sessions, answers, and records; Redis stores real-time per-session state such as remaining time and submission locks so the runtime flow stays responsive without complicating the persistence model.

**Tech Stack:** Java 20, Spring Boot 4, Spring MVC, Spring Data JPA, Spring Data Redis, Flyway, MySQL, Redis, JUnit 5, MockMvc, Mockito

---

## File Structure

### Existing files to modify

- Modify: `src/main/resources/application.yml` only if exam runtime properties are required
- Modify: `src/test/java/com/example/intelligentexaminationsystem/RepositorySmokeTest.java`

### New backend files to create

- Create: `src/main/resources/db/migration/V3__online_exam_foundation.sql`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/exam/Exam.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/exam/ExamSession.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/exam/ExamAnswer.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/exam/ExamRecord.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/exam/ExamRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/exam/ExamSessionRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/exam/ExamAnswerRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/exam/ExamRecordRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/CreateExamRequest.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/StartExamRequest.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/SaveAnswerRequest.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/SubmitExamRequest.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/ExamSessionResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/ExamSubmissionResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/controller/ExamController.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/controller/ExamSessionController.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamService.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionService.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamRuntimeStateService.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamScoringService.java`

### New test files to create

- Create: `src/test/java/com/example/intelligentexaminationsystem/exam/ExamControllerTest.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/exam/ExamSessionControllerTest.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamServiceTest.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionServiceTest.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamScoringServiceTest.java`

## Task 1: Add Online-Exam Schema and Persistence Baseline

**Files:**
- Create: `src/main/resources/db/migration/V3__online_exam_foundation.sql`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/exam/Exam.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/exam/ExamSession.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/exam/ExamAnswer.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/exam/ExamRecord.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/exam/ExamRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/exam/ExamSessionRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/exam/ExamAnswerRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/exam/ExamRecordRepository.java`
- Test: `src/test/java/com/example/intelligentexaminationsystem/RepositorySmokeTest.java`

- [ ] Add failing repository smoke assertions for `exam`, `exam_session`, `exam_answer`, and `exam_record`
- [ ] Run `.\mvnw.cmd -Dmaven.repo.local=.m2repo -Dtest=RepositorySmokeTest test` and confirm the new assertions fail
- [ ] Implement `V3` migration plus exam-domain entities and repositories
- [ ] Re-run the focused repository smoke test and confirm it passes
- [ ] Commit with message: `feat: add online exam persistence baseline`

## Task 2: Implement Exam Publishing API

**Files:**
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/CreateExamRequest.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/controller/ExamController.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamService.java`
- Test: `src/test/java/com/example/intelligentexaminationsystem/exam/ExamControllerTest.java`
- Test: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamServiceTest.java`

- [ ] Write the failing MVC and service tests for creating/publishing an exam from a generated paper
- [ ] Run the focused tests and confirm they fail before implementation
- [ ] Implement `POST /api/exams` so a teacher can publish an exam based on an existing generated paper
- [ ] Persist exam metadata including start time, end time, status, and scoring policy
- [ ] Re-run the focused tests and confirm they pass
- [ ] Commit with message: `feat: add exam publishing api`

## Task 3: Implement Exam Session Start and Redis Runtime State

**Files:**
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/StartExamRequest.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/ExamSessionResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/controller/ExamSessionController.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionService.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamRuntimeStateService.java`
- Test: `src/test/java/com/example/intelligentexaminationsystem/exam/ExamSessionControllerTest.java`
- Test: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionServiceTest.java`

- [ ] Write failing tests for starting an exam session for a student
- [ ] Run the focused tests and confirm they fail
- [ ] Implement `POST /api/exam-sessions/start` and create a session row in MySQL
- [ ] Store runtime state in Redis: session status, start timestamp, expected end timestamp, and submit lock
- [ ] Re-run the focused tests and confirm they pass
- [ ] Commit with message: `feat: add exam session runtime flow`

## Task 4: Implement Answer Save API

**Files:**
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/SaveAnswerRequest.java`
- Modify: `src/main/java/com/example/intelligentexaminationsystem/exam/controller/ExamSessionController.java`
- Modify: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionService.java`
- Test: `src/test/java/com/example/intelligentexaminationsystem/exam/ExamSessionControllerTest.java`
- Test: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionServiceTest.java`

- [ ] Write failing tests for saving answers during an active exam session
- [ ] Run the focused tests and confirm they fail
- [ ] Implement `POST /api/exam-sessions/{sessionId}/answers`
- [ ] Persist latest answers in MySQL and refresh the runtime state in Redis
- [ ] Reject saves for nonexistent, expired, or submitted sessions
- [ ] Re-run the focused tests and confirm they pass
- [ ] Commit with message: `feat: add exam answer save api`

## Task 5: Implement Submission and Basic Scoring

**Files:**
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/SubmitExamRequest.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/ExamSubmissionResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamScoringService.java`
- Modify: `src/main/java/com/example/intelligentexaminationsystem/exam/controller/ExamSessionController.java`
- Modify: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionService.java`
- Test: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamScoringServiceTest.java`
- Test: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionServiceTest.java`

- [ ] Write failing tests for submission, final scoring, and record generation
- [ ] Run the focused tests and confirm they fail
- [ ] Implement `POST /api/exam-sessions/{sessionId}/submit`
- [ ] Calculate objective-question score, mark the session submitted, and persist an `exam_record`
- [ ] Freeze Redis runtime state so duplicate submission is blocked
- [ ] Re-run the focused tests and confirm they pass
- [ ] Commit with message: `feat: add exam submission and scoring`

## Task 6: Phase Verification

**Files:**
- Verify only

- [ ] Run `.\mvnw.cmd -Dmaven.repo.local=.m2repo -Dtest=RepositorySmokeTest,ExamControllerTest,ExamSessionControllerTest,ExamServiceTest,ExamSessionServiceTest,ExamScoringServiceTest test`
- [ ] Run `.\mvnw.cmd -Dmaven.repo.local=.m2repo test`
- [ ] Run `.\mvnw.cmd -Dmaven.repo.local=.m2repo -DskipTests spring-boot:run -Dspring-boot.run.arguments=--server.port=18083`
- [ ] Confirm MySQL migration `V3` and Redis-backed exam runtime flow start successfully
- [ ] Update `docs/superpowers/project-progress-overview.md` to mark Phase 3 complete and summarize delivered scope
