# Phase 4 Learner Analytics Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the Phase 4 backend learner analytics flow: learner profile persistence, knowledge mastery tracking, weak-point detection, adaptive difficulty recommendation, analytics APIs, and integration with exam submission.

**Architecture:** Extend the current Spring Boot modular monolith with a dedicated `analytics` module. MySQL stores both latest learner analytics state and per-submission historical snapshots. Exam submission remains the trigger point, and recommendation logic is encapsulated behind a replaceable strategy abstraction so later algorithm upgrades do not require redesigning the analytics pipeline.

**Tech Stack:** Java 20, Spring Boot 4, Spring MVC, Spring Data JPA, Flyway, MySQL, JUnit 5, MockMvc, Mockito

---

## File Structure

### Existing files to modify

- Modify: `src/main/resources/db/migration/V3__online_exam_foundation.sql` not used in Phase 4
- Modify: `src/test/java/com/example/intelligentexaminationsystem/RepositorySmokeTest.java`
- Modify: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/ExamSubmissionResponse.java`
- Modify: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionService.java`
- Modify: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionServiceTest.java`
- Modify: `src/test/java/com/example/intelligentexaminationsystem/exam/ExamSessionControllerTest.java`
- Modify: `docs/superpowers/project-progress-overview.md`

### New backend files to create

- Create: `src/main/resources/db/migration/V4__learner_analytics_foundation.sql`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/analytics/LearnerProfile.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/analytics/LearnerKnowledgeMastery.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/analytics/LearnerAnalysisSnapshot.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/analytics/LearnerRecommendation.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/analytics/LearnerProfileRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/analytics/LearnerKnowledgeMasteryRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/analytics/LearnerAnalysisSnapshotRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/analytics/LearnerRecommendationRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LearnerProfileResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LearnerKnowledgeMasteryItemResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LearnerRecommendationItemResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LatestLearnerRecommendationsResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LearnerAnalysisSnapshotResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/controller/LearnerProfileController.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/recommendation/RecommendationStrategy.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/recommendation/AdaptiveDifficultyRecommendationStrategy.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/service/LearnerAnalyticsService.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/service/LearnerMasteryService.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/service/LearnerProfileQueryService.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/service/LearnerRecommendationQueryService.java`

### New test files to create

- Create: `src/test/java/com/example/intelligentexaminationsystem/analytics/LearnerProfileControllerTest.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/analytics/service/LearnerAnalyticsServiceTest.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/analytics/service/LearnerMasteryServiceTest.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/analytics/recommendation/AdaptiveDifficultyRecommendationStrategyTest.java`

## Task 1: Add Learner Analytics Schema and Repository Baseline

**Files:**
- Create: `src/main/resources/db/migration/V4__learner_analytics_foundation.sql`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/analytics/LearnerProfile.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/analytics/LearnerKnowledgeMastery.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/analytics/LearnerAnalysisSnapshot.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/domain/analytics/LearnerRecommendation.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/analytics/LearnerProfileRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/analytics/LearnerKnowledgeMasteryRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/analytics/LearnerAnalysisSnapshotRepository.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/repository/analytics/LearnerRecommendationRepository.java`
- Modify: `src/test/java/com/example/intelligentexaminationsystem/RepositorySmokeTest.java`

- [ ] Add failing repository smoke assertions for `learner_profile`, `learner_knowledge_mastery`, `learner_analysis_snapshot`, and `learner_recommendation`
- [ ] Run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=RepositorySmokeTest" test`
- [ ] Confirm the new repository smoke assertions fail before implementation
- [ ] Implement `V4__learner_analytics_foundation.sql` with the four analytics tables, required unique keys, and foreign keys to `user`, `knowledge_point`, `exam_session`, and `exam_record`
- [ ] Implement analytics domain entities with static factory methods matching existing project style
- [ ] Implement repository interfaces for profile, mastery, snapshot, and recommendation queries
- [ ] Re-run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=RepositorySmokeTest" test`
- [ ] Confirm repository smoke test passes with `V4` migration applied
- [ ] Commit with message: `feat: add learner analytics persistence baseline`

## Task 2: Build Mastery Aggregation and Weakness Detection Services

**Files:**
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/service/LearnerMasteryService.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/analytics/service/LearnerMasteryServiceTest.java`

- [ ] Write failing unit tests covering weighted score aggregation, cumulative merge behavior, low-sample handling, and weak-point threshold logic
- [ ] Run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=LearnerMasteryServiceTest" test`
- [ ] Confirm the mastery service tests fail before implementation
- [ ] Implement mastery aggregation logic using `generated_paper_question.score`, `question_knowledge.weight`, answer correctness, and cumulative profile state
- [ ] Recalculate `mastery_score` as `weighted_score / weighted_total`, normalized to `0.00 - 1.00`
- [ ] Mark mastery rows weak when `mastery_score < 0.60`
- [ ] Preserve low-sample rows with `attempt_count < 2` while keeping them lower-priority candidates for recommendation
- [ ] Re-run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=LearnerMasteryServiceTest" test`
- [ ] Confirm the mastery service tests pass
- [ ] Commit with message: `feat: add learner mastery aggregation`

## Task 3: Implement Adaptive Difficulty Recommendation Strategy

**Files:**
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/recommendation/RecommendationStrategy.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/recommendation/AdaptiveDifficultyRecommendationStrategy.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/analytics/recommendation/AdaptiveDifficultyRecommendationStrategyTest.java`

- [ ] Write failing unit tests covering mastery-band difficulty selection, latest-exam question exclusion, unseen-question preference, and fallback behavior when unseen questions are insufficient
- [ ] Run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=AdaptiveDifficultyRecommendationStrategyTest" test`
- [ ] Confirm the recommendation strategy tests fail before implementation
- [ ] Implement `RecommendationStrategy` as a replaceable abstraction returning recommendation groups per weak knowledge point
- [ ] Implement `AdaptiveDifficultyRecommendationStrategy` with these mastery bands:
- [ ] `mastery_score < 0.40`: mostly low difficulty, some medium
- [ ] `0.40 <= mastery_score < 0.60`: mostly medium difficulty, some low
- [ ] exclude latest-exam questions first, prefer never-answered questions next, and allow fallback to older answered questions when needed
- [ ] Persist strategy metadata values such as `strategy_code`, `strategy_version`, `target_mastery_band`, and `difficulty_policy`
- [ ] Re-run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=AdaptiveDifficultyRecommendationStrategyTest" test`
- [ ] Confirm the recommendation strategy tests pass
- [ ] Commit with message: `feat: add adaptive learner recommendation strategy`

## Task 4: Implement Analytics Orchestration and Persistence

**Files:**
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/service/LearnerAnalyticsService.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/analytics/service/LearnerAnalyticsServiceTest.java`

- [ ] Write failing service tests proving that one submission creates a snapshot, updates latest profile state, updates mastery rows, and persists recommendation rows
- [ ] Add a failing test for duplicate analysis protection on the same `session_id`
- [ ] Run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=LearnerAnalyticsServiceTest" test`
- [ ] Confirm the analytics orchestration tests fail before implementation
- [ ] Implement `LearnerAnalyticsService.analyzeAfterSubmission(sessionId)` to load session, record, answers, generated paper questions, knowledge mappings, and learner answer history
- [ ] Reject duplicate analysis when `learner_analysis_snapshot` already exists for the same session
- [ ] Skip questions with no knowledge mappings instead of failing the entire analysis
- [ ] Persist:
- [ ] one `learner_analysis_snapshot`
- [ ] updated `learner_profile`
- [ ] merged `learner_knowledge_mastery` rows
- [ ] generated `learner_recommendation` rows
- [ ] Re-run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=LearnerAnalyticsServiceTest" test`
- [ ] Confirm the analytics orchestration tests pass
- [ ] Commit with message: `feat: add learner analytics orchestration`

## Task 5: Integrate Phase 4 Analytics Into Exam Submission Flow

**Files:**
- Modify: `src/main/java/com/example/intelligentexaminationsystem/exam/dto/ExamSubmissionResponse.java`
- Modify: `src/main/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionService.java`
- Modify: `src/test/java/com/example/intelligentexaminationsystem/exam/service/ExamSessionServiceTest.java`
- Modify: `src/test/java/com/example/intelligentexaminationsystem/exam/ExamSessionControllerTest.java`

- [ ] Add failing tests proving that submission triggers learner analytics and returns `analysisSnapshotId`
- [ ] Run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=ExamSessionServiceTest,ExamSessionControllerTest" test`
- [ ] Confirm the submission integration tests fail before implementation
- [ ] Extend `ExamSubmissionResponse` with `analysisSnapshotId`
- [ ] Inject `LearnerAnalyticsService` into `ExamSessionService`
- [ ] Invoke analytics immediately after scoring and session status update
- [ ] Return the generated `analysisSnapshotId` in the submission response while preserving existing score fields
- [ ] Re-run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=ExamSessionServiceTest,ExamSessionControllerTest" test`
- [ ] Confirm submission integration tests pass
- [ ] Commit with message: `feat: integrate learner analytics into submission flow`

## Task 6: Add Analytics Query APIs

**Files:**
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LearnerProfileResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LearnerKnowledgeMasteryItemResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LearnerRecommendationItemResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LatestLearnerRecommendationsResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/dto/LearnerAnalysisSnapshotResponse.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/controller/LearnerProfileController.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/service/LearnerProfileQueryService.java`
- Create: `src/main/java/com/example/intelligentexaminationsystem/analytics/service/LearnerRecommendationQueryService.java`
- Create: `src/test/java/com/example/intelligentexaminationsystem/analytics/LearnerProfileControllerTest.java`

- [ ] Write failing MVC tests for:
- [ ] `GET /api/learner-profiles/{studentId}`
- [ ] `GET /api/learner-profiles/{studentId}/mastery`
- [ ] `GET /api/learner-profiles/{studentId}/recommendations/latest`
- [ ] `GET /api/learner-profiles/{studentId}/analysis-snapshots`
- [ ] Run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=LearnerProfileControllerTest" test`
- [ ] Confirm the analytics controller tests fail before implementation
- [ ] Implement query services that load latest profile, mastery rows with knowledge names, latest snapshot recommendation groups, and snapshot history
- [ ] Implement `LearnerProfileController` with the four endpoints and `NoSuchElementException` handling consistent with other controllers
- [ ] Re-run `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=LearnerProfileControllerTest" test`
- [ ] Confirm the analytics controller tests pass
- [ ] Commit with message: `feat: add learner analytics query apis`

## Task 7: Phase Verification and Progress Documentation

**Files:**
- Modify: `docs/superpowers/project-progress-overview.md`

- [ ] Run targeted analytics verification:
- [ ] `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-Dtest=RepositorySmokeTest,LearnerMasteryServiceTest,AdaptiveDifficultyRecommendationStrategyTest,LearnerAnalyticsServiceTest,ExamSessionServiceTest,ExamSessionControllerTest,LearnerProfileControllerTest" test`
- [ ] Run the full test suite:
- [ ] `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" test`
- [ ] Run startup verification with migrations:
- [ ] `cmd /c .\\mvnw.cmd "-Dmaven.repo.local=.m2repo" "-DskipTests" spring-boot:run "-Dspring-boot.run.arguments=--server.port=18084"`
- [ ] Confirm logs show `V4 - learner analytics foundation` migration applied successfully
- [ ] Confirm the application starts with analytics repositories and controllers loaded
- [ ] Update `docs/superpowers/project-progress-overview.md` to mark Phase 4 complete and summarize learner analytics, mastery, and recommendation capabilities
- [ ] Commit with message: `docs: update progress for phase4 learner analytics`
