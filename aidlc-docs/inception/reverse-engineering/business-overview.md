# Business Overview

## Business Context Diagram

```mermaid
graph TB
    subgraph Users
        Player[Player/User]
    end
    subgraph Scorekeep Application
        API[REST API - Spring Boot]
        TicTacToe[TicTacToe Game Engine]
    end
    subgraph AWS Services
        DDB[(DynamoDB Tables)]
        SNS[SNS Notifications]
    end
    Player -->|HTTP Requests| API
    API -->|CRUD Operations| DDB
    API -->|Game Events| SNS
    API -->|Game Logic| TicTacToe
```

## Business Description
- **Business Description**: Scorekeep is a RESTful web API that provides an HTTP interface for creating and managing multiplayer game sessions, users, and game state. It serves as a backend for turn-based games (currently Tic-Tac-Toe) where players create sessions, join games, and make moves that are validated against game rules.
- **Business Transactions**:
  - **User Management**: Create, retrieve, update, and delete users. Random name assignment with SNS notification on creation.
  - **Session Management**: Create, retrieve, update, and delete game sessions. Sessions group games and track ownership.
  - **Game Management**: Create games within sessions, assign rules, manage players, track start/end times, and record moves/states.
  - **Move Processing**: Submit moves that are validated against game rules, update game state, detect win conditions, and send notifications on game completion.
  - **State Tracking**: Maintain game state history, track whose turn it is, and persist state transitions.
  - **Rules Management**: Retrieve available game rules (currently only TicTacToe).
- **Business Dictionary**:
  - **Session**: A container for one or more games, owned by a user.
  - **Game**: A single game instance within a session, with assigned rules, players, and state history.
  - **Move**: A player action within a game (e.g., placing X on position 5).
  - **State**: A snapshot of the game board at a point in time, including whose turn it is.
  - **Rules**: The game logic definition (e.g., TicTacToe) that validates moves and determines win conditions.
  - **Turn**: The set of users who can make the next move.

## Component Level Business Descriptions

### Application (Spring Boot REST API)
- **Purpose**: Entry point for the application, bootstraps the Spring Boot web server.
- **Responsibilities**: Serve REST API on port 5000, configure CORS, initialize SNS subscriptions.

### Session Domain
- **Purpose**: Manage game sessions that group related games together.
- **Responsibilities**: Create sessions with unique IDs, track session ownership, maintain list of games per session.

### Game Domain
- **Purpose**: Manage individual game instances within sessions.
- **Responsibilities**: Create games, assign rules and players, track game timing, maintain move and state history.

### Move Domain
- **Purpose**: Process player moves within games.
- **Responsibilities**: Validate moves against game rules via reflection, update game state, detect win conditions, trigger notifications.

### State Domain
- **Purpose**: Track game state transitions.
- **Responsibilities**: Persist state snapshots, track turn order, provide state history for games.

### User Domain
- **Purpose**: Manage player identities.
- **Responsibilities**: Create users with random or specified names, persist user data.

### Rules/TicTacToe Engine
- **Purpose**: Define and execute game logic.
- **Responsibilities**: Provide game rules metadata, validate and apply moves, check win conditions using bitwise operations.

### Notification Service (SNS)
- **Purpose**: Send notifications for key events.
- **Responsibilities**: Notify on user creation and game completion via SNS topic.
