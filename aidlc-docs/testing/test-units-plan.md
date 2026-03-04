# Test Units Plan

## Proposed Test Units

Given the monolithic package structure and the no-DI constraint, the work is split into 4 units ordered by dependency (foundational first) and tier priority (Tier 1 before Tier 2).

---

### Unit 1: Test Infrastructure & Pure Logic (Foundation)
**Tier**: 2 (pure logic) + infrastructure setup
**Scope**: TicTacToe game engine, Identifiers utility, domain object behavior, and the shared test configuration needed by all subsequent units
**Test Types**: Unit tests (no mocking needed for pure logic), Spring test config setup
**Estimated Tests**: ~20 tests
**Why first**: TicTacToe and Identifiers have zero dependencies — easiest to test, validates the build/test pipeline works. The Spring test config created here is reused by all API contract test units.

**Classes covered**:
- `TicTacToe.java` — game engine (expand existing 2 tests)
- `Identifiers.java` — random ID generation
- `Session.java`, `Game.java`, `User.java`, `Move.java`, `State.java`, `Rules.java` — domain object behavior
- Test infrastructure: Spring test configuration with mock beans for Models and Sns

---

### Unit 2: Session & User API Contracts
**Tier**: 1 (API contracts)
**Scope**: SessionController and UserController endpoints — these are the simplest controllers with no cross-controller dependencies
**Test Types**: MockMvc API contract tests with mocked factories/models
**Estimated Tests**: ~18 tests
**Why second**: SessionController and UserController are leaf controllers — they don't depend on other controllers. Good starting point for API contract testing pattern.

**Classes covered**:
- `SessionController.java` — 7 endpoints (create, get, getAll, update, delete, setOwner, addGame)
- `UserController.java` — 5 endpoints (create, getAll, get, update, delete)
- `SessionFactory.java` — business logic tests
- `UserFactory.java` — business logic tests (randomName, newUser)

---

### Unit 3: Game & Rules API Contracts
**Tier**: 1 (API contracts)
**Scope**: GameController and RulesController — GameController has the most endpoints and depends on GameFactory which cross-references SessionController
**Test Types**: MockMvc API contract tests
**Estimated Tests**: ~18 tests
**Why third**: Depends on the test patterns established in Unit 2. GameController is the most complex controller with ~15 endpoints.

**Classes covered**:
- `GameController.java` — ~15 endpoints (CRUD + rules, users, timing, moves, states)
- `RulesController.java` — 2 endpoints (getAll, getById)
- `GameFactory.java` — business logic tests
- `RulesFactory.java` — business logic tests

---

### Unit 4: Move & State API Contracts
**Tier**: 1 (API contracts)
**Scope**: MoveController and StateController — MoveController has the most complex business logic (reflection-based rule dispatch, win detection, SNS notifications)
**Test Types**: MockMvc API contract tests
**Estimated Tests**: ~10 tests
**Why last**: MoveFactory depends on GameController, StateController, and RulesFactory. Most complex test setup. Tests the reflection path end-to-end.

**Classes covered**:
- `MoveController.java` — 3 endpoints (create, getAll, getById) — but create is the most complex endpoint in the app
- `StateController.java` — 2 endpoints (getAll, getById)
- `MoveFactory.java` — business logic tests (reflection dispatch, win detection, SNS notification)
- `StateFactory.java` — business logic tests

---

## Summary

| Unit | Tier | Scope | Est. Tests | Dependencies |
|------|------|-------|------------|--------------|
| 1 | 2 + infra | Pure logic + test config | ~20 | None |
| 2 | 1 | Session & User APIs | ~18 | Unit 1 (test config) |
| 3 | 1 | Game & Rules APIs | ~18 | Unit 1 (test config) |
| 4 | 1 | Move & State APIs | ~10 | Unit 1 (test config) |
| **Total** | | | **~66** | |

---

## Questions

### Q1: Does this unit grouping make sense for your codebase?

- A) Yes, proceed with this breakdown *(Kiro recommended)*
- B) I'd prefer different grouping (please specify)

[Answer]: A

### Q2: Should we execute units in this order (foundation → simple APIs → complex APIs)?

- A) Yes, this order works *(Kiro recommended)*
- B) Different order (please specify)

[Answer]: A
