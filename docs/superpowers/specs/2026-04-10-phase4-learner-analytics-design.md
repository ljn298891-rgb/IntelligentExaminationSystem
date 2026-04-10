# Phase 4 Learner Analytics Design

## 1. Scope

Phase 4 extends the existing backend-only examination system with learner analytics, knowledge-point mastery analysis, weakness detection, and personalized recommendation. This phase stays backend-only and does not introduce frontend pages.

The first Phase 4 release must deliver a complete closed loop:

- trigger learner analytics after exam submission
- compute learner profile and knowledge-point mastery from exam data
- persist latest learner analytics state in MySQL
- persist per-analysis historical snapshots in MySQL
- generate personalized recommendations with concrete question ID lists
- expose backend APIs for querying learner profile, mastery, and latest recommendations

Phase 4 does not include:

- frontend pages or visual dashboards
- subjective-question scoring intelligence
- machine-learning model training infrastructure
- asynchronous message queues or distributed jobs

## 2. Design Goals

- preserve the existing Phase 3 online-exam submission flow as the single source of truth
- keep the first analytics version explainable, stable, and demo-friendly
- persist enough analytics data so the system looks complete and queryable
- make recommendation strategy replaceable in later iterations without redesigning storage or APIs
- support future recommendation algorithm upgrades with minimal impact outside the analytics module

## 3. Recommended Architecture

Phase 4 introduces a dedicated `analytics` module layered beside the existing `exam`, `paper`, and `question` modules.

The analytics flow is synchronous and submission-driven:

1. `ExamSessionService.submit(...)` completes exam submission and scoring.
2. After `exam_record` is persisted, the submission flow invokes `LearnerAnalyticsService.analyzeAfterSubmission(sessionId)`.
3. The analytics service loads the submitted session, exam record, answers, generated paper questions, question metadata, and question-to-knowledge mappings.
4. The service computes:
   - latest learner profile
   - latest learner knowledge mastery
   - one historical analysis snapshot
   - one recommendation set for the snapshot
5. The analytics service persists all analytics results in MySQL.
6. Dedicated analytics APIs expose the latest learner state and latest recommendation results.

This architecture intentionally keeps the analytics computation inside the existing transaction-oriented backend and avoids introducing asynchronous infrastructure in the first release.

## 4. Data Sources

Phase 4 reuses the data already produced by earlier phases:

- `exam_session`
  identifies the student and the submitted session
- `exam_record`
  provides final scored submission results
- `exam_answer`
  provides student answers per question
- `exam`
  links the session to the generated paper
- `generated_paper_question`
  provides question order and question score
- `question`
  provides question type and difficulty metadata
- `question_knowledge`
  maps questions to knowledge points with weights
- `knowledge_point`
  provides knowledge-point identity and names

Phase 4 assumes the current Phase 3 scoring boundary remains true: only objectively scored questions already supported by the system contribute to mastery analytics in the first release.

## 5. Persistence Model

Phase 4 adds four MySQL tables. Two hold the latest learner state, and two hold per-analysis history.

### 5.1 `learner_profile`

Purpose: hold one latest learner profile per student.

Recommended fields:

- `id`
- `student_id`
- `total_exam_count`
- `avg_score`
- `latest_score`
- `overall_mastery`
- `weak_knowledge_count`
- `last_analyzed_at`

Constraints:

- unique key on `student_id`

Usage:

- queried by the learner profile summary API
- updated on each submission analysis

### 5.2 `learner_knowledge_mastery`

Purpose: hold one latest mastery record per student per knowledge point.

Recommended fields:

- `id`
- `student_id`
- `knowledge_id`
- `attempt_count`
- `weighted_score`
- `weighted_total`
- `mastery_score`
- `is_weak`
- `last_session_id`
- `last_analyzed_at`

Constraints:

- unique key on `(student_id, knowledge_id)`

Usage:

- queried by the mastery list API
- updated cumulatively on each submission analysis

### 5.3 `learner_analysis_snapshot`

Purpose: persist one historical analytics snapshot per analyzed submission.

Recommended fields:

- `id`
- `student_id`
- `session_id`
- `exam_record_id`
- `total_score`
- `overall_mastery`
- `weak_knowledge_count`
- `generated_at`

Constraints:

- unique key on `session_id`

Usage:

- historical evidence that analytics ran for a given submission
- source record for recommendation history

### 5.4 `learner_recommendation`

Purpose: persist generated recommendation results for each analytics snapshot.

Recommended fields:

- `id`
- `snapshot_id`
- `student_id`
- `knowledge_id`
- `recommendation_type`
- `strategy_code`
- `strategy_version`
- `target_mastery_band`
- `difficulty_policy`
- `reason_text`
- `question_ids_json`
- `status`
- `created_at`

Usage:

- powers latest recommendation queries
- preserves strategy metadata for future algorithm evolution

Design choice:

- `question_ids_json` stores the recommended question ID list as JSON in the first release
- a separate recommendation-item child table is intentionally not introduced yet to keep Phase 4 focused and lightweight

## 6. Mastery Computation Model

The first release uses a weighted, explainable mastery model driven by question-to-knowledge mappings.

### 6.1 Per-Question Contribution

For each question in the submitted paper:

- read the question score from `generated_paper_question.score`
- read all related knowledge points from `question_knowledge`
- use `question_knowledge.weight` as the contribution ratio for that knowledge point

For each `(question, knowledge)` pair:

- `knowledge_total_contribution = question_score * knowledge_weight`
- if the student answered correctly:
  `knowledge_score_contribution = question_score * knowledge_weight`
- otherwise:
  `knowledge_score_contribution = 0`

### 6.2 Per-Knowledge Aggregation

For one analyzed submission, aggregate per student and knowledge point:

- `attempt_count`
  count of analyzed questions mapped to that knowledge point
- `weighted_total`
  sum of `knowledge_total_contribution`
- `weighted_score`
  sum of `knowledge_score_contribution`
- `mastery_score`
  `weighted_score / weighted_total`, normalized to `0.00 - 1.00`

### 6.3 Overall Learner Mastery

The learner-level `overall_mastery` is computed as:

- sum of all mastery `weighted_score`
- divided by sum of all mastery `weighted_total`

This keeps the learner summary consistent with the per-knowledge calculations.

### 6.4 Cumulative State Update

The latest mastery state is cumulative across analyzed submissions:

- new submission contributions are merged into existing `learner_knowledge_mastery`
- `weighted_score`, `weighted_total`, and `attempt_count` increase over time
- `mastery_score` is recalculated after the merge
- `learner_profile` summary fields are recalculated from the current latest state

## 7. Weakness Detection

The first release uses explicit thresholds.

Weakness rule:

- if `mastery_score < 0.60`, mark the knowledge point as weak

Low-sample rule:

- if `attempt_count < 2`, still persist mastery
- but low-sample knowledge points should not be treated as top-priority recommendations unless no better candidates exist

Weakness ranking rule:

- weaker `mastery_score` ranks higher
- if mastery ties, larger `weighted_total` ranks higher

This favors knowledge points that are both weak and more important in covered score weight.

## 8. Recommendation Strategy

The first Phase 4 algorithm is an adaptive, explainable recommendation strategy:

- input: learner mastery state + question difficulty + historical question exposure
- output: concrete question ID lists grouped by weak knowledge point

### 8.1 Strategy Abstraction

The recommendation engine must be abstracted behind a replaceable strategy interface.

Recommended interface:

- `RecommendationStrategy`

First implementation:

- `AdaptiveDifficultyRecommendationStrategy`

This keeps the rest of the analytics system stable when later algorithms are introduced.

### 8.2 Difficulty-Aware Recommendation Logic

The first implementation must use both weak knowledge points and question difficulty as core decision inputs.

Recommended mastery bands:

- `mastery_score < 0.40`
  recommend mostly low-difficulty questions and a small number of medium-difficulty questions
- `0.40 <= mastery_score < 0.60`
  recommend mostly medium-difficulty questions and a small number of low-difficulty questions
- `0.60 <= mastery_score < 0.75`
  optional light extension recommendations only, not weak-priority recommendations
- `mastery_score >= 0.75`
  exclude from weak-point recommendation generation in the first release

### 8.3 Candidate Filtering Rules

Candidates are obtained by looking up questions linked to the weak knowledge point in `question_knowledge`.

Filtering priority:

1. exclude questions that appeared in the just-submitted exam
2. prefer questions the learner has never answered before
3. if not enough unseen questions exist, allow fallback to previously answered questions outside the just-submitted exam

### 8.4 Candidate Ranking Inputs

Recommended ranking factors:

- knowledge-point match
- difficulty-to-mastery match
- unseen-question preference
- recency exclusion from the latest exam
- stable secondary ordering such as question ID or creation time

### 8.5 Recommendation Output

For each selected weak knowledge point, store:

- `knowledge_id`
- explanation text
- recommendation strategy metadata
- ordered `question_ids_json`

Recommended explanation template:

- "This knowledge point shows low recent mastery. The recommended questions focus on reinforcing the weak area with gradually appropriate difficulty."

## 9. API Design

Phase 4 remains backend-only, so analytics results are exposed through dedicated APIs.

### 9.1 Latest Learner Profile

`GET /api/learner-profiles/{studentId}`

Returns:

- student summary profile
- total exams
- average score
- latest score
- overall mastery
- weak knowledge count
- last analyzed time

### 9.2 Latest Knowledge Mastery List

`GET /api/learner-profiles/{studentId}/mastery`

Returns:

- knowledge-point list
- knowledge ID
- knowledge name
- attempt count
- mastery score
- weak flag
- last analyzed time

### 9.3 Latest Recommendations

`GET /api/learner-profiles/{studentId}/recommendations/latest`

Returns:

- latest `snapshotId`
- strategy metadata
- weak knowledge points
- per-knowledge recommendation reason
- per-knowledge recommended question ID list

### 9.4 Snapshot History

`GET /api/learner-profiles/{studentId}/analysis-snapshots`

Returns:

- historical analysis snapshot list
- generated time
- total score
- overall mastery
- weak knowledge count

This endpoint is included because it improves demo completeness and shows that analytics accumulates over time.

## 10. Module Structure

Phase 4 code should be isolated in a dedicated analytics module.

Recommended package layout:

- `src/main/java/com/example/intelligentexaminationsystem/domain/analytics`
- `src/main/java/com/example/intelligentexaminationsystem/repository/analytics`
- `src/main/java/com/example/intelligentexaminationsystem/analytics/controller`
- `src/main/java/com/example/intelligentexaminationsystem/analytics/dto`
- `src/main/java/com/example/intelligentexaminationsystem/analytics/service`
- `src/main/java/com/example/intelligentexaminationsystem/analytics/recommendation`

Recommended service responsibilities:

- `LearnerAnalyticsService`
  orchestrates post-submission analysis
- `LearnerMasteryService`
  computes and merges mastery state
- `LearnerProfileService`
  computes learner-level summary fields
- `RecommendationStrategy`
  recommendation abstraction
- `AdaptiveDifficultyRecommendationStrategy`
  first recommendation implementation

## 11. Integration with Phase 3

Phase 4 must integrate into the existing Phase 3 submission flow with minimal disruption.

Recommended integration point:

- after `ExamScoringService.scoreAndPersist(session)` returns and `exam_record` is saved
- before the submission request fully returns

Recommended submission response extension:

- add `analysisSnapshotId` to the submission response

This allows the client or later frontend to immediately query analytics results tied to the submission without overloading the submission response with analytics payloads.

## 12. Error Handling

The first release must remain conservative.

Rules:

- if the submission session or exam record cannot be found, analytics must fail fast with a clear exception
- if a question lacks knowledge mappings, skip that question for mastery computation rather than failing the whole submission
- if recommendation candidates are insufficient, persist the recommendation with a shorter `question_ids_json` list rather than failing
- if analytics has already run for a session, reject duplicate analytics snapshot generation for that session

Design intent:

- submission data integrity errors should surface clearly
- sparse data should degrade gracefully

## 13. Testing Strategy

Phase 4 must follow the existing backend testing style and verify both analytics correctness and persistence.

Minimum coverage:

- repository smoke coverage for new analytics tables and repositories
- service tests for mastery aggregation
- service tests for learner profile summary recomputation
- service tests for weakness detection thresholds
- service tests for recommendation candidate filtering and difficulty adaptation
- controller tests for the new analytics APIs
- end-to-end submission flow test proving that submission now generates analytics records

Key behavioral assertions:

- weak knowledge points are identified consistently
- mastery is updated cumulatively across multiple submissions
- recommendations exclude questions from the latest exam
- recommendations prefer unseen questions when available
- persisted strategy metadata matches the active strategy implementation

## 14. Future Algorithm Upgrade Path

The system is intentionally designed so later recommendation algorithms can be swapped in without redesigning the analytics foundation.

Future upgrades may replace only the strategy implementation while preserving:

- analytics tables
- learner profile APIs
- mastery computation storage
- snapshot history
- recommendation query contracts

Expected future algorithm directions:

- richer rule-based scoring
- collaborative filtering
- knowledge tracing
- hybrid recommendation models

The database already stores enough strategy metadata to support algorithm comparisons and versioned rollout in future iterations.

## 15. Final Design Decision

Phase 4 will be implemented as a backend-only learner analytics module that synchronously runs after exam submission, persists both latest and historical analytics results, computes knowledge-point mastery with weighted explainable rules, and generates concrete question ID recommendations using an adaptive strategy driven by weak knowledge points and question difficulty.
