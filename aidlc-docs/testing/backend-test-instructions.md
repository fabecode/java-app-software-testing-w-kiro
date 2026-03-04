# Backend Test Instructions

## Running All Tests
```bash
./gradlew junitPlatformTest
```

## Expected Results
- Total: 105 tests
- Unit 1 (Pure Logic): 42 tests — TicTacToe, Identifiers, domain objects
- Unit 2 (Session & User APIs): 30 tests — controller contracts + factory logic
- Unit 3 (Game & Rules APIs): 21 tests — controller contracts + factory logic
- Unit 4 (Move & State APIs): 12 tests — controller contracts + factory logic

## Test Files Location
All tests are in `src/test/java/scorekeep/`:

| File | Type | Tests |
|------|------|-------|
| TicTacToeTest.java | Pure logic | 22 |
| IdentifiersTest.java | Pure logic | 4 |
| SessionTest.java | Domain object | 6 |
| GameTest.java | Domain object | 7 |
| MoveTest.java | Domain object | 2 |
| RulesTest.java | Domain object | 2 |
| SessionControllerTest.java | API contract (MockMvc) | 11 |
| UserControllerTest.java | API contract (MockMvc) | 8 |
| SessionFactoryTest.java | Business logic | 5 |
| UserFactoryTest.java | Business logic | 6 |
| GameControllerTest.java | API contract (MockMvc) | 12 |
| RulesControllerTest.java | API contract (MockMvc) | 3 |
| GameFactoryTest.java | Business logic | 3 |
| RulesFactoryTest.java | Business logic | 3 |
| MoveControllerTest.java | API contract (MockMvc) | 6 |
| StateControllerTest.java | API contract (MockMvc) | 3 |
| StateFactoryTest.java | Business logic | 3 |
| TestUtils.java | Test infrastructure | — |

## Test Approach
- API contract tests use standalone MockMvc with reflection-injected mocks (no Spring context boot)
- All DynamoDB Model classes are mocked — no AWS dependency
- All SNS calls are mocked — no AWS dependency
- Tests validate HTTP paths, methods, status codes, and JSON response shapes
