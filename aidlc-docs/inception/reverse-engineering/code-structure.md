# Code Structure

## Build System
- **Type**: Gradle
- **Configuration**: `build.gradle` — Spring Boot 1.4.0, JUnit 5.0.3, AWS SDK BOM 1.11.761
- **Build Command**: `./gradlew build`
- **Output**: `build/libs/scorekeep-api-1.0.0.jar`

## Key Classes/Modules

```mermaid
classDiagram
    class Application {
        +main(String[] args)
    }

    class SessionController {
        -SessionFactory sessionFactory
        -SessionModel model
        +newSession() Session
        +updateSession(sessionId, session) Session
        +getSessions() List~Session~
        +getSession(sessionId) Session
        +deleteSession(sessionId)
        +setOwner(sessionId, ownerId) Session
        +setSessionGame(sessionId, gameId)
    }

    class GameController {
        -GameFactory gameFactory
        -RulesFactory rulesFactory
        -StateFactory stateFactory
        -GameModel model
        +getGames(sessionId) List~Game~
        +newGame(sessionId) Game
        +getGame(sessionId, gameId) Game
        +updateGame(sessionId, gameId, game) Game
        +deleteGame(sessionId, gameId)
        +setGameRules(sessionId, gameId, rulesId)
        +setGameUser(sessionId, gameId, user)
        +setGameMove(sessionId, gameId, moveId)
        +setGameState(sessionId, gameId, stateId)
    }

    class MoveController {
        -MoveFactory moveFactory
        -MoveModel model
        +getMoves(sessionId, gameId) List~Move~
        +newMove(sessionId, gameId, userId, move) Move
        +getMove(sessionId, gameId, moveId) Move
    }

    class StateController {
        -StateFactory stateFactory
        -StateModel model
        +getStates(sessionId, gameId) List~State~
        +getState(sessionId, gameId, stateId) State
    }

    class UserController {
        -UserFactory factory
        -UserModel model
        +newUser(userbody) User
        +updateUser(userId, user) User
        +getUsers() List~User~
        +getUser(userId) User
        +deleteUser(userId)
    }

    class RulesController {
        -RulesFactory rulesFactory
        +rules() Collection~Rules~
        +rules(rulesId) Rules
    }

    class TicTacToe {
        +getRules() Rules
        +move(oldState, moveText) String
        +toInt(state, turn) int
        +checkWin(state) boolean
    }

    SessionController --> SessionFactory
    GameController --> GameFactory
    MoveController --> MoveFactory
    StateController --> StateFactory
    UserController --> UserFactory
    RulesController --> RulesFactory
    MoveFactory --> RulesFactory
    GameFactory --> SessionController
```

### Existing Files Inventory

**Domain Objects:**
- `src/main/java/scorekeep/Session.java` — Session entity with DynamoDB mapping (id, owner, name, users, games)
- `src/main/java/scorekeep/Game.java` — Game entity with DynamoDB mapping (id, session, name, users, rules, times, states, moves)
- `src/main/java/scorekeep/User.java` — User entity with DynamoDB mapping (id, name)
- `src/main/java/scorekeep/Move.java` — Move entity with DynamoDB mapping (id, game, session, user, move)
- `src/main/java/scorekeep/State.java` — State entity with DynamoDB mapping (id, game, session, state, turn)
- `src/main/java/scorekeep/Rules.java` — Rules POJO (id, name, categories, users, teams, phases, moves, initialState)

**Controllers:**
- `src/main/java/scorekeep/SessionController.java` — REST endpoints for /api/session
- `src/main/java/scorekeep/GameController.java` — REST endpoints for /api/game/{sessionId}
- `src/main/java/scorekeep/MoveController.java` — REST endpoints for /api/move/{sessionId}/{gameId}
- `src/main/java/scorekeep/StateController.java` — REST endpoints for /api/state/{sessionId}/{gameId}
- `src/main/java/scorekeep/UserController.java` — REST endpoints for /api/user
- `src/main/java/scorekeep/RulesController.java` — REST endpoints for /api/rules

**Factories (Business Logic):**
- `src/main/java/scorekeep/SessionFactory.java` — Session creation and retrieval
- `src/main/java/scorekeep/GameFactory.java` — Game creation, registers games to sessions
- `src/main/java/scorekeep/MoveFactory.java` — Move processing with rules validation via reflection
- `src/main/java/scorekeep/StateFactory.java` — State creation and retrieval
- `src/main/java/scorekeep/UserFactory.java` — User creation with random name generation
- `src/main/java/scorekeep/RulesFactory.java` — Rules registry (currently only TicTacToe)

**Models (Data Access):**
- `src/main/java/scorekeep/SessionModel.java` — DynamoDB CRUD for sessions
- `src/main/java/scorekeep/GameModel.java` — DynamoDB CRUD for games with session-index GSI queries
- `src/main/java/scorekeep/MoveModel.java` — DynamoDB CRUD for moves with game-index GSI queries
- `src/main/java/scorekeep/StateModel.java` — DynamoDB CRUD for states with game-index GSI queries
- `src/main/java/scorekeep/UserModel.java` — DynamoDB CRUD for users

**Game Engine:**
- `src/main/java/scorekeep/TicTacToe.java` — TicTacToe game logic (move validation, state transitions, win detection)

**Utilities & Config:**
- `src/main/java/scorekeep/Application.java` — Spring Boot entry point
- `src/main/java/scorekeep/Identifiers.java` — Random ID generation using SecureRandom
- `src/main/java/scorekeep/TableNames.java` — DynamoDB table name constants
- `src/main/java/scorekeep/Sns.java` — SNS notification utility
- `src/main/java/scorekeep/WebConfig.java` — Spring configuration, CORS filter bean, SNS subscription init
- `src/main/java/scorekeep/SimpleCORSFilter.java` — CORS filter for localhost:8080

**Exceptions:**
- `src/main/java/scorekeep/SessionNotFoundException.java` — 404 for missing sessions
- `src/main/java/scorekeep/GameNotFoundException.java` — 404 for missing games
- `src/main/java/scorekeep/MoveNotFoundException.java` — 404 for missing moves
- `src/main/java/scorekeep/StateNotFoundException.java` — 404 for missing states
- `src/main/java/scorekeep/UserNotFoundException.java` — 404 for missing users
- `src/main/java/scorekeep/RulesException.java` — 400 for rules invocation failures

**Tests:**
- `src/test/java/scorekeep/TicTacToeTest.java` — 2 unit tests for TicTacToe game logic

**Infrastructure:**
- `template.yml` — CloudFormation template for Elastic Beanstalk, DynamoDB, SNS, IAM
- `.ebextensions/dev.config` — Elastic Beanstalk configuration
- `Buildfile` — EB build command
- `Procfile` — EB process command

**Frontend (Static):**
- `public/` — AngularJS single-page application with controllers, services, and HTML views

## Design Patterns

### Controller-Factory-Model Pattern
- **Location**: All domain areas (Session, Game, Move, State, User)
- **Purpose**: Separation of concerns between HTTP handling, business logic, and data access
- **Implementation**: Controllers handle HTTP, Factories orchestrate business logic, Models handle DynamoDB persistence

### DynamoDB Mapper Pattern
- **Location**: All Model classes
- **Purpose**: Object-relational mapping for DynamoDB
- **Implementation**: AWS SDK DynamoDBMapper with annotated domain objects, table name override via environment variables

### Reflection-Based Rule Dispatch
- **Location**: MoveFactory.newMove()
- **Purpose**: Dynamically invoke game-specific move logic
- **Implementation**: Uses Class.forName() and Method.invoke() to call the appropriate rules class move method

### Builder/Fluent Pattern
- **Location**: Rules, Move classes
- **Purpose**: Readable object construction
- **Implementation**: Setter methods return `this` for chaining

## Critical Dependencies

### Spring Boot 1.4.0
- **Version**: 1.4.0.RELEASE
- **Usage**: Web framework, auto-configuration, embedded Tomcat
- **Purpose**: REST API foundation

### AWS SDK for Java 1.11.761
- **Version**: 1.11.761 (via BOM)
- **Usage**: DynamoDB client, SNS client
- **Purpose**: Data persistence and notifications

### JUnit Jupiter 5.0.3
- **Version**: 5.0.3
- **Usage**: Test framework
- **Purpose**: Unit testing

### Jackson Databind 2.8.11
- **Version**: 2.8.11
- **Usage**: JSON serialization/deserialization
- **Purpose**: REST API request/response handling
