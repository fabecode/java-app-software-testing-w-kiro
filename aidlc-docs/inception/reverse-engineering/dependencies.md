# Dependencies

## Internal Dependencies

```mermaid
graph TD
    subgraph Controllers
        SC[SessionController]
        GC[GameController]
        MC[MoveController]
        StC[StateController]
        UC[UserController]
        RC[RulesController]
    end

    subgraph Factories
        SF[SessionFactory]
        GF[GameFactory]
        MF[MoveFactory]
        StF[StateFactory]
        UF[UserFactory]
        RF[RulesFactory]
    end

    subgraph Models
        SM[SessionModel]
        GM[GameModel]
        MM[MoveModel]
        StM[StateModel]
        UM[UserModel]
    end

    subgraph Engine
        TTT[TicTacToe]
    end

    subgraph Utilities
        ID[Identifiers]
        SNS[Sns]
    end

    SC --> SF
    SC --> SM
    GC --> GF
    GC --> RF
    GC --> StF
    GC --> GM
    MC --> MF
    MC --> GC
    StC --> StF
    StC --> StM
    StC --> GC
    UC --> UF
    UC --> UM
    RC --> RF

    SF --> SM
    SF --> ID
    GF --> GM
    GF --> SC
    GF --> ID
    MF --> MM
    MF --> StM
    MF --> GC
    MF --> StC
    MF --> RF
    MF --> ID
    MF --> SNS
    StF --> StM
    StF --> ID
    UF --> UM
    UF --> ID
    UF --> SNS
    RF --> TTT

    GM --> SM
    MM --> SM
    MM --> GM
    StM --> SM
    StM --> GM
```

### Notable Cross-Dependencies
- **GameFactory depends on SessionController** — Calls setSessionGame() to register new games
- **MoveFactory depends on GameController and StateController** — Loads game and state data through controllers rather than models directly
- **MoveController depends on GameController** — Direct instantiation (not injected)
- **StateController depends on GameController** — Direct instantiation
- **GameModel depends on SessionModel** — Validates session existence before saving games
- **MoveModel depends on SessionModel and GameModel** — Validates both before saving moves
- **StateModel depends on SessionModel and GameModel** — Validates both before saving states

### Circular Dependency Risk
- Controllers instantiate Factories which instantiate Controllers (e.g., GameFactory creates SessionController, MoveFactory creates GameController and StateController). These are not Spring-managed beans — they are manually instantiated with `new`, so no Spring circular dependency error occurs, but it creates tight coupling.

## External Dependencies

### org.springframework.boot:spring-boot-starter-web
- **Version**: 1.4.0.RELEASE (managed by plugin)
- **Purpose**: REST API framework, embedded Tomcat, auto-configuration
- **License**: Apache 2.0

### org.springframework.boot:spring-boot-starter-test
- **Version**: 1.4.0.RELEASE (managed by plugin)
- **Purpose**: Test utilities (MockMvc, etc.) — currently underutilized
- **License**: Apache 2.0

### com.amazonaws:aws-java-sdk-dynamodb
- **Version**: 1.11.761 (via BOM)
- **Purpose**: DynamoDB client and DynamoDBMapper ORM
- **License**: Apache 2.0

### com.amazonaws:aws-java-sdk-sns
- **Version**: 1.11.761 (via BOM)
- **Purpose**: SNS client for notifications
- **License**: Apache 2.0

### com.fasterxml.jackson.core:jackson-databind
- **Version**: 2.8.11
- **Purpose**: JSON serialization/deserialization for REST endpoints
- **License**: Apache 2.0

### org.junit.jupiter:junit-jupiter-api
- **Version**: 5.0.3
- **Purpose**: JUnit 5 test API
- **License**: EPL 2.0

### org.junit.jupiter:junit-jupiter-engine
- **Version**: 5.0.3
- **Purpose**: JUnit 5 test runtime engine
- **License**: EPL 2.0
