# System Architecture

## System Overview
Scorekeep is a monolithic Spring Boot REST API deployed on AWS Elastic Beanstalk. It exposes CRUD endpoints for managing game sessions, games, users, moves, and states. Data is persisted in DynamoDB tables, and SNS is used for event notifications. The application includes a static AngularJS frontend served from the `public/` directory.

## Architecture Diagram

```mermaid
graph TB
    subgraph "Client Layer"
        FE[AngularJS Frontend<br/>public/]
    end

    subgraph "REST API Layer (Controllers)"
        SC[SessionController<br/>/api/session]
        GC[GameController<br/>/api/game/{sessionId}]
        MC[MoveController<br/>/api/move/{sessionId}/{gameId}]
        StC[StateController<br/>/api/state/{sessionId}/{gameId}]
        UC[UserController<br/>/api/user]
        RC[RulesController<br/>/api/rules]
    end

    subgraph "Business Logic Layer (Factories)"
        SF[SessionFactory]
        GF[GameFactory]
        MF[MoveFactory]
        StF[StateFactory]
        UF[UserFactory]
        RF[RulesFactory]
    end

    subgraph "Game Engine"
        TTT[TicTacToe]
    end

    subgraph "Data Access Layer (Models)"
        SM[SessionModel]
        GM[GameModel]
        MM[MoveModel]
        StM[StateModel]
        UM[UserModel]
    end

    subgraph "AWS Services"
        DDB[(DynamoDB<br/>5 Tables)]
        SNS[SNS Topic]
    end

    FE -->|HTTP| SC
    FE -->|HTTP| GC
    FE -->|HTTP| MC
    FE -->|HTTP| StC
    FE -->|HTTP| UC
    FE -->|HTTP| RC

    SC --> SF
    GC --> GF
    MC --> MF
    StC --> StF
    UC --> UF
    RC --> RF

    SF --> SM
    GF --> GM
    MF --> MM
    StF --> StM
    UF --> UM

    MF --> RF
    RF --> TTT

    SM --> DDB
    GM --> DDB
    MM --> DDB
    StM --> DDB
    UM --> DDB

    UF --> SNS
    MF --> SNS
```

## Component Descriptions

### Application
- **Purpose**: Spring Boot application entry point
- **Responsibilities**: Bootstrap web server on port 5000
- **Dependencies**: Spring Boot
- **Type**: Application

### Controllers (SessionController, GameController, MoveController, StateController, UserController, RulesController)
- **Purpose**: REST API endpoints
- **Responsibilities**: Route HTTP requests, delegate to factories, return responses
- **Dependencies**: Factories, Models
- **Type**: Application

### Factories (SessionFactory, GameFactory, MoveFactory, StateFactory, UserFactory, RulesFactory)
- **Purpose**: Business logic and object creation
- **Responsibilities**: Create domain objects, orchestrate operations, enforce business rules
- **Dependencies**: Models, Controllers (cross-references), Game Engine
- **Type**: Application

### Models (SessionModel, GameModel, MoveModel, StateModel, UserModel)
- **Purpose**: Data access layer
- **Responsibilities**: CRUD operations against DynamoDB using DynamoDBMapper
- **Dependencies**: AWS SDK DynamoDB, Domain objects
- **Type**: Application

### Domain Objects (Session, Game, Move, State, User, Rules)
- **Purpose**: Data transfer objects with DynamoDB annotations
- **Responsibilities**: Hold entity data, map to/from DynamoDB
- **Dependencies**: AWS SDK DynamoDB annotations
- **Type**: Model

### TicTacToe
- **Purpose**: Game engine for Tic-Tac-Toe
- **Responsibilities**: Define rules, apply moves, check win conditions
- **Dependencies**: None (pure logic)
- **Type**: Application

### Sns
- **Purpose**: SNS notification utility
- **Responsibilities**: Send notifications, create subscriptions
- **Dependencies**: AWS SDK SNS
- **Type**: Application

### WebConfig / SimpleCORSFilter
- **Purpose**: Web configuration
- **Responsibilities**: CORS configuration for localhost:8080
- **Dependencies**: Spring Web
- **Type**: Application

## Data Flow

```mermaid
sequenceDiagram
    participant Client
    participant MoveController
    participant MoveFactory
    participant GameController
    participant StateController
    participant RulesFactory
    participant TicTacToe
    participant MoveModel
    participant StateModel
    participant SNS

    Client->>MoveController: POST /api/move/{session}/{game}/{user}
    MoveController->>MoveFactory: newMove(session, game, user, moveText)
    MoveFactory->>GameController: getGame(session, game)
    GameController-->>MoveFactory: Game (with states, rules)
    MoveFactory->>StateController: getState(session, game, lastStateId)
    StateController-->>MoveFactory: State (current board)
    MoveFactory->>RulesFactory: getRules(rulesName)
    Note over MoveFactory: Uses reflection to call TicTacToe.move()
    MoveFactory->>TicTacToe: move(oldState, moveText)
    TicTacToe-->>MoveFactory: newStateText
    alt Win detected
        MoveFactory->>SNS: sendNotification("Game completed")
    end
    MoveFactory->>GameController: setGameMove(), setGameState()
    MoveFactory->>MoveModel: saveMove(move)
    MoveFactory->>StateModel: saveState(newState)
    MoveFactory-->>MoveController: Move
    MoveController-->>Client: Move (JSON)
```

## Integration Points
- **External APIs**: None (self-contained REST API)
- **Databases**: DynamoDB — 5 tables (scorekeep-session, scorekeep-game, scorekeep-user, scorekeep-move, scorekeep-state)
- **Third-party Services**: AWS SNS for email notifications on user creation and game completion

## Infrastructure Components
- **CloudFormation Stack**: `template.yml` — Elastic Beanstalk application, DynamoDB tables, SNS topic, IAM roles
- **Deployment Model**: AWS Elastic Beanstalk with Corretto 8 on Amazon Linux 2
- **Networking**: Default Elastic Beanstalk VPC configuration
