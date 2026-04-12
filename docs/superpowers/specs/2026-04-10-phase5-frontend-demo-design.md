# Phase 5 Frontend Demo Design

> Date: 2026-04-10
> Scope: Build a complete frontend demonstration layer for the Intelligent Examination System on top of the existing Phase 1-4 backend.

---

## 1. Goal

Phase 5 will deliver a full frontend demonstration system that makes the project presentable as an end-to-end product rather than a backend-only platform. The frontend will be a separate application from the Spring Boot backend and will cover both supported user roles:

- Administrator/Teacher
- Student

The system must allow a complete demonstration of the full examination lifecycle:

1. administrators manage knowledge points and questions
2. administrators manage paper templates and generate papers
3. administrators publish exams
4. students start exams, answer questions, save progress, and submit
5. students view scores, learner profile, mastery, and recommendations
6. administrators review learner analytics results

Phase 5 may include a small amount of backend API refinement when needed for frontend usability, but it must not redesign the backend business architecture that was completed in Phases 1-4.

---

## 2. Product Direction

The project will use a single independent frontend application with role-based routing. This is the most practical balance between completeness, maintainability, and graduation-project presentation value.

### 2.1 Chosen Approach

- one standalone frontend project
- shared login, auth state, API layer, and design system
- separate route areas and layouts for administrator/teacher and student

### 2.2 Why This Approach

- It keeps the system architecture clean while avoiding duplicated code.
- It presents the project as a complete product rather than disconnected demos.
- It allows both roles to share a consistent visual identity while still having distinct UX patterns.
- It supports future extension without forcing a rewrite.

### 2.3 Explicit Non-Goals

- No mobile app
- No complex operations dashboard beyond what is needed for demonstration
- No redesign of the recommendation engine in Phase 5
- No new major backend domain model
- No advanced collaborative editing or real-time proctoring features

---

## 3. Frontend Architecture

### 3.1 Technology

The frontend should be implemented as a new React application created inside the Phase 5 worktree.

Recommended stack:

- React
- Vite
- TypeScript
- React Router
- a lightweight server-state/data-fetching layer
- a lightweight component and styling approach suitable for a custom visual language

The frontend must remain clearly separated from the Spring Boot backend while consuming its APIs over HTTP.

### 3.2 High-Level Structure

The frontend will be organized into:

- common application shell
- auth module
- shared API client layer
- administrator/teacher feature area
- student feature area
- shared design primitives and reusable components

Suggested top-level structure:

- `frontend/src/app`
- `frontend/src/features/auth`
- `frontend/src/features/admin`
- `frontend/src/features/student`
- `frontend/src/features/analytics`
- `frontend/src/shared/components`
- `frontend/src/shared/layouts`
- `frontend/src/shared/api`
- `frontend/src/shared/styles`

### 3.3 Routing Model

Public route:

- `/login`

Administrator/Teacher routes:

- `/admin`
- `/admin/knowledge-points`
- `/admin/questions`
- `/admin/paper-templates`
- `/admin/paper-generation`
- `/admin/exams`
- `/admin/analytics`

Student routes:

- `/student`
- `/student/exams`
- `/student/exams/:examId/start`
- `/student/sessions/:sessionId`
- `/student/results/:sessionId`
- `/student/profile`
- `/student/recommendations`

### 3.4 Authentication Model

The frontend will reuse the existing authentication backend and token-based login flow.

Requirements:

- login page authenticates against existing backend auth API
- authenticated state is persisted locally for page refresh continuity
- role determines post-login landing page and allowed routes
- unauthorized access redirects to login or the correct role home

---

## 4. Role Experience Design

### 4.1 Administrator/Teacher Experience

The administrator/teacher side should feel like a focused academic operations workspace.

Primary goals:

- manage question-bank assets
- configure paper-generation inputs
- publish exams
- inspect learner analytics

UX direction:

- denser information layout
- efficient navigation
- strong table, form, and summary-card patterns
- clear operational flow from content setup to result review

### 4.2 Student Experience

The student side should feel lighter, more guided, and more outcome-focused.

Primary goals:

- find available exams
- take an exam with low friction
- understand score and feedback
- view mastery and recommended practice

UX direction:

- strong step-by-step flow during exam participation
- more emphasis on clarity and guidance than data density
- visually distinct score and feedback presentation

---

## 5. Page Scope

### 5.1 Administrator/Teacher Pages

#### Login

- role-aware login entry

#### Admin Dashboard

- system overview cards
- counts for knowledge points, questions, templates, generated papers, and exams
- recent learner analytics summary

#### Knowledge Point Management

- list knowledge points
- create knowledge point
- edit knowledge point

#### Question Management

- list questions
- create question
- edit question
- view question detail including options, difficulty, and knowledge-point mapping

#### Paper Template Management

- list templates
- create template
- edit template rules

#### Intelligent Paper Generation

- submit generation request
- show generated paper summary
- show generated question composition

#### Exam Publishing and Management

- publish exam from generated paper
- list published exams
- view exam metadata

#### Learner Analytics View

- view learner profile summary
- view knowledge mastery table
- view weak knowledge points
- view recommendation groups and question ID lists

### 5.2 Student Pages

#### Login

- shared login page with role-based redirect

#### Student Home

- available exams
- recent results summary
- latest recommendation summary

#### My Exams

- available exams list
- completed exams list

#### Exam Start Page

- exam overview
- title, duration, question count, and entry action

#### Exam Session Page

- show questions
- answer questions
- save answers
- submit exam
- show timer and save/submission status

#### Result Page

- score
- submission result summary
- analytics snapshot reference

#### Learner Profile Page

- overall mastery
- weak knowledge count
- mastery list by knowledge point

#### Recommendations Page

- latest recommendation groups
- recommendation reason
- recommended question ID list

---

## 6. Data Flow and API Usage

### 6.1 Existing Backend Capabilities to Reuse

Phase 5 should directly consume existing APIs from:

- authentication
- question bank
- knowledge points
- paper templates
- paper generation
- exam publishing
- exam session runtime
- learner analytics

### 6.2 Allowed Backend Refinements

Phase 5 may add thin, frontend-oriented backend endpoints where existing APIs are not sufficient for a clean UI.

Allowed examples:

- administrator dashboard summary endpoint
- student home summary endpoint
- exam detail summary endpoint
- exam session detail endpoint shaped for page rendering
- analytics display DTO refinements

These additions must stay presentation-oriented. They should not replace or redesign the underlying Phase 1-4 services and persistence model.

### 6.3 Frontend API Layer

The frontend must not scatter request logic across page components.

Requirements:

- centralized API client setup
- feature-scoped request functions
- unified handling for auth headers, base URL, and common errors
- clear mapping between backend DTOs and frontend view models where useful

---

## 7. UI and Visual Direction

The frontend should not look like a generic scaffolded admin template.

### 7.1 Overall Design Language

- one coherent visual system across the product
- distinct admin and student layouts within that shared system
- stronger typography and spacing choices than default boilerplate
- expressive but disciplined color usage
- page backgrounds and visual depth that feel designed rather than flat

### 7.2 Admin Visual Tone

- structured
- operational
- information-rich
- calm and professional

### 7.3 Student Visual Tone

- guided
- approachable
- feedback-oriented
- slightly more visual and motivational than the admin side

### 7.4 Responsive Behavior

The system is desktop-first but must remain usable on smaller screens. Phase 5 does not need a mobile-native design, but it must not break on laptop or tablet-sized viewports.

---

## 8. Exam Frontend Behavior

The exam-taking flow is the most important student interaction and must be robust.

Requirements:

- student can start an exam from an available exam entry
- session page loads current questions and any saved answers
- answer changes can be saved without final submission
- submission is distinct from save
- UI prevents accidental double-submit as much as practical
- result page is shown after successful submission
- result page links naturally into learner profile and recommendations

The frontend exam experience should stay aligned with Phase 3 backend reality. It should not invent unsupported capabilities such as rich subjective-question grading or collaborative exam monitoring.

---

## 9. Analytics Presentation

Phase 5 should make Phase 4 visible and understandable.

Student-facing analytics presentation:

- overall mastery summary
- weak knowledge count
- mastery list by knowledge point
- recommendation groups by weak knowledge point
- recommendation reasons
- recommended question IDs

Administrator-facing analytics presentation:

- learner-level summary view
- mastery inspection for a selected learner
- latest recommendation visibility

The frontend should present analytics as learning guidance, not as an opaque data dump.

---

## 10. Error Handling and Empty States

The frontend must explicitly handle:

- login failure
- unauthorized route access
- API request failure
- empty data lists
- no available exams
- no recommendations yet
- no learner analytics snapshot yet

These states should be intentionally designed, not left as raw error text.

---

## 11. Testing Strategy

Phase 5 testing should prioritize the highest-value demo flows.

### 11.1 Core Coverage

- key page render tests
- API-layer tests where logic is non-trivial
- route and auth-guard behavior tests
- core interaction tests for the exam flow

### 11.2 Priority End-to-End Demo Paths

- administrator manages content, generates a paper, and publishes an exam
- student starts an exam, saves answers, submits, and views results
- student opens learner profile and recommendation pages
- administrator reviews learner analytics

### 11.3 Verification Standard

Before Phase 5 is declared complete:

- frontend build must pass
- key frontend tests must pass
- backend startup and API integration must still work
- the full demo path must be manually validated

---

## 12. Implementation Boundaries

Phase 5 completes the visible frontend layer for the current system but does not attempt to solve every future product concern.

In scope:

- separate frontend app
- complete admin and student UI coverage
- integration with existing backend capabilities
- a small amount of backend API refinement for frontend usability
- end-to-end demonstration readiness

Out of scope:

- mobile app
- advanced analytics algorithm upgrades
- subjective-question scoring expansion
- large-scale backend refactoring
- non-demo enterprise features such as audit workflows or operational reporting suites

---

## 13. Delivery Outcome

When Phase 5 is complete, the project should be demonstrable as a complete intelligent examination system with:

- backend foundation
- intelligent paper generation
- online examination
- learner analytics and adaptive recommendation
- full administrator/teacher frontend
- full student frontend

At that point, later work should mostly be iterative improvement:

- better visual polish
- richer recommendation algorithms
- broader analytics depth
- additional convenience features

The architecture should make those future upgrades additive rather than requiring a system rewrite.
