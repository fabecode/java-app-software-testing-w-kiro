# Java App Software Testing Demo with Kiro

This is an example repository demonstrating how to use [Kiro](https://kiro.dev) to generate comprehensive regression tests for a Java application before a major framework and version upgrade.

Based on [aws-samples/eb-java-scorekeep](https://github.com/aws-samples/eb-java-scorekeep) (original codebase without tests).

## What This Demo Shows

Kiro's AI-DLC (AI-Driven Lifecycle) testing workflow was used to analyze this codebase and automatically generate 105 regression tests as a safety net before upgrading from:

- Java 8 → Java 21
- Spring Boot 1.4.0 → Spring Boot 3.x (javax → jakarta migration)

The workflow followed a structured 7-stage process:

1. **Workspace Detection** — Identified the tech stack, dependencies, and existing test coverage
2. **Reverse Engineering** — Generated architecture docs, API documentation, and code structure analysis
3. **Testing Decisions** — Interactive Q&A to determine test scope, frameworks, and mocking strategy
4. **Test Requirements** — Produced detailed test requirements based on a tiered regression testing strategy
5. **Test Units Decomposition** — Broke the work into 4 manageable units with dependency tracking
6. **Per-Unit Test Generation** — Generated and verified tests unit by unit
7. **Build and Verify** — Produced build instructions, coverage report, and post-upgrade verification guide

## Test Results

| Unit | Scope | Tests | Status |
|------|-------|-------|--------|
| Unit 1 | Pure Logic + Infrastructure | 42 | ✅ Green |
| Unit 2 | Session & User APIs | 30 | ✅ Green |
| Unit 3 | Game & Rules APIs | 21 | ✅ Green |
| Unit 4 | Move & State APIs | 12 | ✅ Green |
| **Total** | | **105** | **✅ All Green** |

Coverage: 61.6% line / 73.8% method / 86.5% class (targeted classes at ~95%+)

![Code Coverage Report](assets/code-coverage-report.png)

## What Was Tested and Why

The testing strategy follows a tiered approach designed to maximize the survival rate of tests across the upgrade boundary.

### Tier 1: API Contract Tests (43 tests)
MockMvc tests that validate every REST endpoint's HTTP path, method, status code, and JSON response shape. These are the highest-value tests because they protect the contract that external consumers (including the frontend) depend on. If these pass after the upgrade, the API behaves identically from the outside.

- SessionController (11 tests) — CRUD + setOwner, addGame, with 404 error paths
- UserController (8 tests) — CRUD with/without name, with 404 error paths
- GameController (12 tests) — CRUD + rules, users, timing, moves, states
- MoveController (6 tests) — Create move (tests reflection dispatch path), get moves, with 400/404 errors
- StateController (3 tests) — Get states, get by ID, with 404 error path
- RulesController (3 tests) — Get all, get by ID, not found returns null

### Tier 2: Business Logic Tests (62 tests)
Pure unit tests with zero framework dependency — these survive any upgrade because they test logic, not wiring.

- TicTacToe game engine (22 tests) — All 8 win patterns, move validation, state transitions, wrong-turn handling
- Domain objects (17 tests) — Lazy initialization of collections (Session.addGame, Game.setUser/setState/setMove), fluent builders (Move, Rules), constructor behavior
- Factory logic (20 tests) — SessionFactory, UserFactory, GameFactory, StateFactory, RulesFactory — business orchestration with mocked data access
- Identifiers (4 tests) — Random ID uniqueness, format, non-null guarantees

### What Was NOT Tested (and Why)
- Model classes (DynamoDB CRUD) — Mocked in all tests. These are pure AWS SDK wiring that isn't at risk from a Java/Spring upgrade. Testing them would require DynamoDB Local or real AWS credentials.
- Sns notifications — Mocked. Fire-and-forget side effect, not core behavior.
- Application, WebConfig, SimpleCORSFilter — Infrastructure boilerplate that will change during the upgrade anyway.
- Frontend (AngularJS) — Customer uses split repos; E2E tests belong in the frontend repo.

### Key Technical Challenge
The codebase uses `new` to instantiate all dependencies (no Spring DI). A `TestUtils.setField()` reflection helper was created to inject mocks into controller and factory fields without modifying production code.

## Running the Tests

```bash
./gradlew clean junitPlatformTest
```

To generate a coverage report:

```bash
./gradlew clean junitPlatformTest jacocoTestReport
# HTML report at: build/reports/jacoco/html/index.html
```

## About Scorekeep

Scorekeep is a RESTful web API implemented in Java that uses Spring to provide an HTTP interface for creating and managing game sessions and users. It serves as a backend for turn-based games (currently Tic-Tac-Toe) where players create sessions, join games, and make moves validated against game rules.

### Tech Stack
- Java 8, Spring Boot 1.4.0, Gradle
- AWS DynamoDB (5 tables), AWS SNS
- AWS Elastic Beanstalk deployment
- AngularJS 1.x frontend (static assets)

### API Endpoints
The API provides CRUD operations for sessions, games, users, moves, states, and rules under `/api/`. See `aidlc-docs/inception/reverse-engineering/api-documentation.md` for full endpoint documentation.

## Documentation

All testing artifacts generated by Kiro are in `aidlc-docs/`:

- `aidlc-docs/inception/reverse-engineering/` — Codebase analysis (architecture, API docs, code structure)
- `aidlc-docs/testing/testing-decisions.md` — Testing decisions and rationale
- `aidlc-docs/testing/test-requirements.md` — Detailed test requirements by tier
- `aidlc-docs/testing/test-units.md` — Test unit execution tracker
- `aidlc-docs/testing/coverage-report.md` — Coverage breakdown with analysis
- `aidlc-docs/testing/post-upgrade-verification.md` — Guide for verifying tests after the upgrade

## Steering Files

The workflow is driven by steering files in `.kiro/steering/`:

- `aidlc-testing-workflow.md` — The 7-stage testing workflow
- `regression-testing-strategy.md` — Tiered test prioritization strategy
- `reverse-engineering.md` — Codebase analysis steps

These can be reused on other Java projects to run the same structured testing workflow.
