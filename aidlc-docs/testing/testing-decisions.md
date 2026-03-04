# Testing Decisions

> **Instructions**: For each question below, replace `[Answer]:` with your chosen option letter.
> If you select "Other", please provide details after the letter.

---

## Q1: What is the planned upgrade path?

Understanding the target stack helps us write tests that will survive the upgrade.

- A) Java 8 → Java 17, keep Spring Boot 1.4.x
- B) Java 8 → Java 17, upgrade Spring Boot to 2.7.x
- C) Java 8 → Java 21, upgrade Spring Boot to 3.x (includes javax → jakarta migration) *(Kiro recommended — Spring Boot 3.x is the current LTS line and gives you the longest runway before the next major upgrade)*
- D) Java 8 → Java 17 or 21, upgrade Spring Boot to 3.x, AND migrate AWS SDK v1 → v2
- E) Other (please specify)

[Answer]:
C
---

## Q2: What backend test framework should we use?

The project currently uses JUnit Jupiter 5.0.3. We need to decide on the test stack for the new regression tests.

- A) JUnit 5 (Jupiter) only — matches existing setup, minimal friction *(Kiro recommended — already in the project, well-supported across all Spring Boot versions)*
- B) JUnit 5 + Mockito — adds mocking for factory/model isolation
- C) JUnit 5 + Mockito + Spring Boot Test (MockMvc) — full stack including HTTP-layer contract tests
- D) Other (please specify)

[Answer]:
C
---

## Q3: What test scope and priority should we focus on?

Based on the regression testing strategy tiers. The codebase has 6 REST controllers (27 endpoints), 6 factories, 5 models, 1 game engine, and utility classes.

- A) Tier 1 only — API contract tests (MockMvc) for all 27 REST endpoints. Highest upgrade survival rate. *(Kiro recommended — these tests validate the HTTP contract that external consumers depend on, and they survive framework upgrades best)*
- B) Tier 1 + Tier 2 — API contract tests + pure business logic tests (TicTacToe engine, Identifiers, domain object behavior)
- C) Tier 1 + Tier 2 + Tier 3 — All of the above + factory integration tests with mocked models
- D) Tier 2 only — Business logic unit tests only (cheapest to write, zero framework coupling)
- E) Other (please specify)

[Answer]:
B
---

## Q4: How should we handle DynamoDB dependencies in tests?

The Model classes all use DynamoDBMapper directly. API contract tests need to decide how to handle this.

- A) Mock all Model classes — tests run without any AWS dependency, fastest execution *(Kiro recommended — keeps tests fast, portable, and focused on HTTP contract behavior rather than DynamoDB wiring)*
- B) Use DynamoDB Local (embedded) — more realistic but adds test infrastructure complexity
- C) Mock at the DynamoDBMapper level — one level deeper, tests the Model query logic too
- D) Other (please specify)

[Answer]:
A
---

## Q5: How should we handle the SNS dependency in tests?

UserFactory and MoveFactory send SNS notifications. These need to be handled in tests.

- A) Mock the Sns class entirely — simplest approach, SNS is a side effect not a core behavior *(Kiro recommended — SNS notifications are fire-and-forget side effects; mocking keeps tests focused on core logic)*
- B) Verify SNS interactions (mock + verify calls) — ensures notification contracts are maintained
- C) Other (please specify)

[Answer]:
A
---

## Q6: What coverage target should we aim for?

The current codebase has near-zero test coverage (2 tests for TicTacToe only).

- A) Cover all REST endpoints (happy path + error paths) — ~60-70% line coverage
- B) Cover all REST endpoints + all business logic in factories — ~80% line coverage *(Kiro recommended — gives strong regression confidence without diminishing returns from testing boilerplate)*
- C) Cover everything including model layer and utilities — ~90%+ line coverage
- D) Other (please specify)

[Answer]:
B
---

## Q7: Test naming and organization conventions?

- A) Test classes mirror source classes: `SessionControllerTest`, `GameControllerTest`, etc. One test class per source class. *(Kiro recommended — easy to find tests, clear 1:1 mapping, standard Java convention)*
- B) Test classes organized by feature: `SessionApiContractTest`, `GameApiContractTest` (contract tests) + `TicTacToeLogicTest` (logic tests)
- C) Single large test class per tier: `ApiContractTests`, `BusinessLogicTests`
- D) Other (please specify)

[Answer]:
A
---

## Q8: Should we test the AngularJS frontend?

The `public/` directory contains an AngularJS 1.x SPA. If a frontend framework migration is planned, framework-specific tests would be thrown away.

- A) Skip frontend testing entirely — focus on backend API contracts which the frontend depends on
- B) Add E2E browser tests (Playwright/Cypress) — framework-agnostic, survives any frontend rewrite *(Kiro recommended — since you're planning an AngularJS → React migration, E2E browser tests are the only frontend tests that will survive the rewrite. They validate user-visible behavior regardless of the underlying framework.)*
- C) Other (please specify)

[Answer]:
A
---

## Q9: How should we handle the reflection-based rule dispatch in MoveFactory?

MoveFactory uses `Class.forName()` and `Method.invoke()` to dynamically call game rule classes. This is a known upgrade risk area (Java module system restrictions in Java 9+).

- A) Test the reflection path end-to-end via API contract tests (POST /api/move) — validates the full flow including reflection *(Kiro recommended — testing through the API catches reflection failures naturally without coupling tests to the reflection implementation)*
- B) Add a dedicated unit test for the reflection dispatch mechanism in MoveFactory
- C) Both A and B
- D) Other (please specify)

[Answer]:
A
---

## Q10: Should we add any test infrastructure dependencies to build.gradle?

The current build uses the legacy `org.junit.platform.gradle.plugin`. Modern Gradle has built-in JUnit 5 support.

- A) Keep the current build.gradle as-is — add only test dependencies needed (e.g., Mockito, spring-boot-starter-test) *(Kiro recommended — minimize build changes before the upgrade; modernizing the build system is part of the upgrade itself)*
- B) Modernize the test setup first (switch to `useJUnitPlatform()` in test task) then add dependencies
- C) Other (please specify)

[Answer]: A
