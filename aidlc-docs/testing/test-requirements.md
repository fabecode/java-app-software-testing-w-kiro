# Test Requirements

## Context

### Application Summary
Scorekeep is a monolithic Spring Boot 1.4.0 REST API (Java 8) that manages multiplayer game sessions, users, and game state (currently Tic-Tac-Toe). Data is persisted in DynamoDB (5 tables), notifications sent via SNS. The frontend is a static AngularJS 1.x SPA served from `public/`.

### Upgrade Path
- **Backend**: Java 8 → Java 21, Spring Boot 1.4.0 → 3.x (includes javax → jakarta namespace migration)
- **Frontend**: AngularJS 1.x → React

### Chosen Frameworks
- **Backend**: JUnit 5 (Jupiter) + Mockito + Spring Boot Test (MockMvc)
- **Frontend E2E**: Playwright (framework-agnostic browser tests)

### Coverage Target
~80% line coverage — all REST endpoints (happy path + error paths) + factory business logic

### Test Organization
One test class per source class, mirroring the source structure (e.g., `SessionControllerTest`, `GameFactoryTest`)

### Mocking Strategy
- Mock all Model classes (no DynamoDB dependency in tests)
- Mock Sns class (no AWS SNS dependency in tests)
- Test reflection-based rule dispatch through API contract tests (POST /api/move)

---

## Critical Testability Constraint

The codebase does NOT use Spring dependency injection. All factories and models are instantiated with `new` inside controllers and factories. This means:

1. **API contract tests (MockMvc)** require refactoring controllers to accept injected dependencies, OR using a test-specific Spring configuration that provides mock beans
2. **The recommended approach**: Create a minimal Spring test configuration that overrides the manually-instantiated dependencies with mocks. This keeps production code unchanged while enabling testability.
3. **Alternative**: Use PowerMockito or similar to mock `new` calls — but this is fragile and not recommended for upgrade survival

The test generation phase (Stage 6) must address this constraint by introducing the minimal Spring wiring needed for MockMvc tests to work with mocked backends.

---

## Tier 1: API Contract Tests (REQUIRED)

These validate the HTTP contract that external consumers (including the AngularJS/React frontend) depend on. Highest priority — write these first.

### SessionController API Contract Tests
| Scenario | Method | Path | Expected Status | Validate |
|----------|--------|------|-----------------|----------|
| Create session | POST | /api/session | 200 | Response has id, JSON shape matches Session model |
| Get all sessions | GET | /api/session | 200 | Returns JSON array of Session objects |
| Get session by ID | GET | /api/session/{id} | 200 | Returns Session JSON with correct fields |
| Get session — not found | GET | /api/session/{id} | 404 | SessionNotFoundException mapped correctly |
| Update session | PUT | /api/session/{id} | 200 | Returns updated Session JSON |
| Delete session | DELETE | /api/session/{id} | 200 | Successful deletion |
| Delete session — not found | DELETE | /api/session/{id} | 404 | SessionNotFoundException |
| Set session owner | PUT | /api/session/{id}/owner/{ownerId} | 200 | Returns Session with owner set |
| Set session owner — not found | PUT | /api/session/{id}/owner/{ownerId} | 404 | SessionNotFoundException |
| Add game to session | PUT | /api/session/{id}/game/{gameId} | 200 | Successful |
| Add game to session — not found | PUT | /api/session/{id}/game/{gameId} | 404 | SessionNotFoundException |

### GameController API Contract Tests
| Scenario | Method | Path | Expected Status | Validate |
|----------|--------|------|-----------------|----------|
| Get games in session | GET | /api/game/{sessionId} | 200 | Returns JSON array of Game objects |
| Create game | POST | /api/game/{sessionId} | 200 | Response has id, session field matches |
| Get game by ID | GET | /api/game/{sessionId}/{gameId} | 200 | Returns Game JSON |
| Get game — not found | GET | /api/game/{sessionId}/{gameId} | 404 | GameNotFoundException |
| Update game | PUT | /api/game/{sessionId}/{gameId} | 200 | Returns updated Game JSON |
| Delete game | DELETE | /api/game/{sessionId}/{gameId} | 200 | Successful |
| Delete game — not found | DELETE | /api/game/{sessionId}/{gameId} | 404 | GameNotFoundException |
| Set game rules | PUT | /api/game/{sessionId}/{gameId}/rules/{rulesId} | 200 | Creates initial state |
| Set game user | PUT | /api/game/{sessionId}/{gameId}/user/{user} | 200 | Successful |
| Set game users bulk | POST | /api/game/{sessionId}/{gameId}/users | 200 | Accepts Set<String> body |

### MoveController API Contract Tests
| Scenario | Method | Path | Expected Status | Validate |
|----------|--------|------|-----------------|----------|
| Get moves for game | GET | /api/move/{sessionId}/{gameId} | 200 | Returns JSON array of Move objects |
| Create move (happy path) | POST | /api/move/{sessionId}/{gameId}/{userId} | 200 | Returns Move JSON, reflection dispatch works |
| Create move — game not found | POST | /api/move/{sessionId}/{gameId}/{userId} | 404 | GameNotFoundException |
| Create move — invalid rules | POST | /api/move/{sessionId}/{gameId}/{userId} | 400 | RulesException |
| Get move by ID | GET | /api/move/{sessionId}/{gameId}/{moveId} | 200 | Returns Move JSON |
| Get move — not found | GET | /api/move/{sessionId}/{gameId}/{moveId} | 404 | MoveNotFoundException |

### StateController API Contract Tests
| Scenario | Method | Path | Expected Status | Validate |
|----------|--------|------|-----------------|----------|
| Get states for game | GET | /api/state/{sessionId}/{gameId} | 200 | Returns JSON array of State objects |
| Get state by ID | GET | /api/state/{sessionId}/{gameId}/{stateId} | 200 | Returns State JSON |
| Get state — not found | GET | /api/state/{sessionId}/{gameId}/{stateId} | 404 | StateNotFoundException |

### UserController API Contract Tests
| Scenario | Method | Path | Expected Status | Validate |
|----------|--------|------|-----------------|----------|
| Create user | POST | /api/user | 200 | Returns User JSON with id and name |
| Get all users | GET | /api/user | 200 | Returns JSON array of User objects |
| Get user by ID | GET | /api/user/{userId} | 200 | Returns User JSON |
| Get user — not found | GET | /api/user/{userId} | 404 | UserNotFoundException |
| Update user | PUT | /api/user/{userId} | 200 | Returns updated User JSON |
| Delete user | DELETE | /api/user/{userId} | 200 | Successful |
| Delete user — not found | DELETE | /api/user/{userId} | 404 | UserNotFoundException |

### RulesController API Contract Tests
| Scenario | Method | Path | Expected Status | Validate |
|----------|--------|------|-----------------|----------|
| Get all rules | GET | /api/rules | 200 | Returns collection with TicTacToe rules |
| Get rules by ID | GET | /api/rules/{rulesId} | 200 | Returns Rules JSON with correct fields |
| Get rules — not found | GET | /api/rules/{rulesId} | 200 | Returns null (no 404 — current behavior) |

### JSON Serialization Contract Tests
For each domain object, validate that the JSON response shape matches the expected contract:
- **Session**: id, owner, name, users (array), games (array) — all nullable except id
- **Game**: id, session, name, users, rules, startTime, endTime, states, moves — date format for times
- **User**: id, name
- **Move**: id, game, session, user, move
- **State**: id, game, session, state, turn (array)
- **Rules**: id, name, categories, users, teams, phases, moves, initialState

---

## Tier 2: Business Logic Unit Tests (SHOULD HAVE)

Pure logic tests with zero framework dependency. These survive any upgrade.

### TicTacToe Game Engine
Expand the existing 2 tests to comprehensive coverage:
- **getRules()**: Returns valid Rules object with correct initial state ("         " — 9 spaces + turn indicator)
- **move()**: Valid moves update state correctly (X and O placement)
- **move()**: State string format is preserved after moves
- **checkWin()**: All 8 winning patterns (3 rows, 3 columns, 2 diagonals)
- **checkWin()**: Non-winning states return false
- **toInt()**: Correctly converts char array state to bitmask for X and O

### Identifiers
- **randomId()**: Returns non-null, non-empty string
- **randomId()**: Returns unique values across multiple calls
- **randomId()**: Returns valid format (alphanumeric)

### Domain Object Behavior
- **Session**: Lazy initialization of users/games sets (null → new HashSet on add)
- **Game**: Lazy initialization of users, states, moves collections
- **Game**: Start/end time getters/setters
- **Rules**: Builder/fluent pattern — setters return `this`
- **Move**: Builder/fluent pattern — setters return `this`

### Factory Business Logic (with mocked Models)
- **SessionFactory.newSession()**: Creates session with random ID, saves to model
- **UserFactory.randomName()**: Returns a name from the predefined list
- **GameFactory.newGame()**: Creates game, registers to session via SessionController
- **RulesFactory.getRules()**: Returns TicTacToe rules for "tictactoe" ID
- **RulesFactory.getAllRules()**: Returns collection containing TicTacToe

---

## Explicit Test Exclusions

| What | Why |
|------|-----|
| Model layer (DynamoDB CRUD) | Mocked in all tests; DynamoDB wiring is not at risk from Java/Spring upgrade |
| Sns notification delivery | Mocked; SNS integration is a side effect, not core behavior |
| CloudFormation template | Infrastructure-as-code, not testable via unit/contract tests |
| WebConfig / SimpleCORSFilter | CORS configuration will likely change during upgrade anyway |
| AngularJS component tests | Frontend migration to React makes these throwaway |
| Frontend E2E tests | Customer uses split repos — E2E tests belong in the frontend repo |
| TableNames constants | Trivial static strings, no logic to test |
