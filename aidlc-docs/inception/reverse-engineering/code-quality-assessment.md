# Code Quality Assessment

## Test Coverage
- **Overall**: Poor — only 1 test file with 2 tests
- **Unit Tests**: Minimal — TicTacToeTest covers basic gameplay and win detection only
- **Integration Tests**: None
- **API Contract Tests**: None
- **Coverage of Controllers**: None
- **Coverage of Factories**: None
- **Coverage of Models**: None

## Code Quality Indicators
- **Linting**: Not configured (no checkstyle, PMD, or SpotBugs)
- **Code Style**: Mostly consistent within the project, but not enforced
- **Documentation**: Minimal — some Javadoc comments on GameController, StateModel; most classes undocumented
- **Logging**: Present via SLF4J in controllers, factories, and game engine

## Technical Debt

### High Priority
- **No dependency injection for factories/models**: All dependencies are manually instantiated with `new` rather than Spring-managed beans. This makes testing extremely difficult — you can't mock DynamoDB interactions without refactoring.
- **Controllers instantiated inside factories**: GameFactory creates SessionController, MoveFactory creates GameController and StateController. This creates tight coupling and makes unit testing nearly impossible without mocking DynamoDB.
- **No test coverage for business logic**: MoveFactory contains the most complex business logic (move validation, state transitions, win detection, reflection-based rule dispatch) but has zero test coverage.

### Medium Priority
- **Reflection-based rule dispatch**: MoveFactory uses Class.forName() and Method.invoke() to call game rules. This is fragile and bypasses compile-time type checking.
- **Environment variable coupling in models**: All Model classes read DynamoDB table names from environment variables at class initialization time, making them hard to test in isolation.
- **DynamoDB client initialization at field level**: AmazonDynamoDB clients are created as field initializers, meaning they attempt to connect to AWS on class instantiation.
- **TableNames constants vs environment variables**: TableNames.java defines hardcoded table names, but Model classes use System.getenv() for table name override — potential inconsistency.

### Low Priority
- **Unused imports**: Some files have unused imports (e.g., AtomicLong in controllers)
- **Raw type warnings**: HashMap usage without diamond operator in some places
- **SimpleCORSFilter hardcoded origin**: Only allows localhost:8080

## Patterns and Anti-patterns

### Good Patterns
- Consistent Controller-Factory-Model layering
- Custom exception classes with @ResponseStatus annotations for clean HTTP error responses
- Use of DynamoDB Global Secondary Indexes for efficient queries
- SecureRandom for ID generation
- Fluent builder pattern on Rules and Move classes

### Anti-patterns
- **God Factory**: MoveFactory.newMove() does too much — loads game, loads state, validates rules, applies move, checks win, sends notifications, saves move, saves state, updates game
- **Controller as Service**: Factories instantiate Controllers directly instead of using shared service layer
- **No Spring DI**: Manual `new` instantiation everywhere prevents testability
- **Static AWS clients**: Sns class uses static client, making it impossible to mock
- **Catch-all exception handling**: SessionModel.saveSession() catches Exception and re-throws, adding no value
