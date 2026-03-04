# API Documentation

## REST API Endpoints

### SessionController

#### Create Session
- **Method**: POST
- **Path**: /api/session
- **Purpose**: Create a new game session with a random ID
- **Controller Class**: scorekeep.SessionController
- **Handler Method**: newSession()
- **Path Variables**: None
- **Query Parameters**: None
- **Request Body**: None
- **Response Body**: `{"id": "string", "owner": "string|null", "name": "string|null", "users": ["string"]|null, "games": ["string"]|null}`
- **Success Status**: 200 OK
- **Error Responses**: None expected
- **Dependencies**: SessionFactory, SessionModel
- **Side Effects**: DynamoDB write to session table

#### Update Session
- **Method**: PUT
- **Path**: /api/session/{sessionId}
- **Purpose**: Update an existing session
- **Controller Class**: scorekeep.SessionController
- **Handler Method**: updateSession(String sessionId, Session session)
- **Path Variables**: sessionId (String)
- **Request Body**: `{"id": "string", "owner": "string", "name": "string", "users": ["string"], "games": ["string"]}`
- **Response Body**: Same as request body
- **Success Status**: 200 OK
- **Error Responses**: None (no validation on existence)
- **Dependencies**: SessionModel
- **Side Effects**: DynamoDB write to session table

#### Get All Sessions
- **Method**: GET
- **Path**: /api/session
- **Purpose**: Retrieve all sessions (DynamoDB scan)
- **Controller Class**: scorekeep.SessionController
- **Handler Method**: getSessions()
- **Request Body**: None
- **Response Body**: `[{"id": "string", "owner": "string", ...}]`
- **Success Status**: 200 OK
- **Error Responses**: None
- **Dependencies**: SessionFactory, SessionModel
- **Side Effects**: None

#### Get Session
- **Method**: GET
- **Path**: /api/session/{sessionId}
- **Purpose**: Retrieve a specific session by ID
- **Controller Class**: scorekeep.SessionController
- **Handler Method**: getSession(String sessionId)
- **Path Variables**: sessionId (String)
- **Request Body**: None
- **Response Body**: `{"id": "string", "owner": "string", "name": "string", "users": ["string"], "games": ["string"]}`
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException
- **Dependencies**: SessionFactory, SessionModel
- **Side Effects**: None

#### Delete Session
- **Method**: DELETE
- **Path**: /api/session/{sessionId}
- **Purpose**: Delete a session
- **Controller Class**: scorekeep.SessionController
- **Handler Method**: deleteSession(String sessionId)
- **Path Variables**: sessionId (String)
- **Request Body**: None
- **Response Body**: None
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException
- **Dependencies**: SessionModel
- **Side Effects**: DynamoDB delete from session table

#### Set Session Owner
- **Method**: PUT
- **Path**: /api/session/{sessionId}/owner/{ownerId}
- **Purpose**: Set the owner of a session
- **Controller Class**: scorekeep.SessionController
- **Handler Method**: setOwner(String sessionId, String ownerId)
- **Path Variables**: sessionId (String), ownerId (String)
- **Request Body**: None
- **Response Body**: Session object
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException
- **Dependencies**: SessionFactory, SessionModel
- **Side Effects**: DynamoDB update to session table

#### Add Game to Session
- **Method**: PUT
- **Path**: /api/session/{sessionId}/game/{gameId}
- **Purpose**: Register a game to a session
- **Controller Class**: scorekeep.SessionController
- **Handler Method**: setSessionGame(String sessionId, String gameId)
- **Path Variables**: sessionId (String), gameId (String)
- **Request Body**: None
- **Response Body**: None
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException
- **Dependencies**: SessionFactory, SessionModel
- **Side Effects**: DynamoDB update to session table

---

### GameController

#### Get Games
- **Method**: GET
- **Path**: /api/game/{sessionId}
- **Purpose**: Get all games in a session
- **Controller Class**: scorekeep.GameController
- **Handler Method**: getGames(String sessionId)
- **Path Variables**: sessionId (String)
- **Request Body**: None
- **Response Body**: `[{"id": "string", "session": "string", "name": "string", "users": ["string"], "rules": "string", "startTime": "date", "endTime": "date", "states": ["string"], "moves": ["string"]}]`
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException
- **Dependencies**: GameFactory, GameModel
- **Side Effects**: None

#### Create Game
- **Method**: POST
- **Path**: /api/game/{sessionId}
- **Purpose**: Create a new game in a session
- **Controller Class**: scorekeep.GameController
- **Handler Method**: newGame(String sessionId)
- **Path Variables**: sessionId (String)
- **Request Body**: None
- **Response Body**: Game object
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException, GameNotFoundException
- **Dependencies**: GameFactory, GameModel, SessionController
- **Side Effects**: DynamoDB write to game table, DynamoDB update to session table (adds game ID)

#### Get Game
- **Method**: GET
- **Path**: /api/game/{sessionId}/{gameId}
- **Purpose**: Get a specific game
- **Controller Class**: scorekeep.GameController
- **Handler Method**: getGame(String sessionId, String gameId)
- **Path Variables**: sessionId (String), gameId (String)
- **Request Body**: None
- **Response Body**: Game object
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException, GameNotFoundException
- **Dependencies**: GameFactory, GameModel
- **Side Effects**: None

#### Update Game
- **Method**: PUT
- **Path**: /api/game/{sessionId}/{gameId}
- **Purpose**: Update a game
- **Controller Class**: scorekeep.GameController
- **Handler Method**: updateGame(String sessionId, String gameId, Game game)
- **Path Variables**: sessionId (String), gameId (String)
- **Request Body**: Game object
- **Response Body**: Game object
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException
- **Dependencies**: GameModel
- **Side Effects**: DynamoDB write to game table

#### Delete Game
- **Method**: DELETE
- **Path**: /api/game/{sessionId}/{gameId}
- **Purpose**: Delete a game and remove from session
- **Controller Class**: scorekeep.GameController
- **Handler Method**: deleteGame(String sessionId, String gameId)
- **Path Variables**: sessionId (String), gameId (String)
- **Request Body**: None
- **Response Body**: None
- **Success Status**: 200 OK
- **Error Responses**: 404 — GameNotFoundException
- **Dependencies**: GameModel
- **Side Effects**: DynamoDB delete from game table, DynamoDB update to session table

#### Set Game Rules
- **Method**: PUT
- **Path**: /api/game/{sessionId}/{gameId}/rules/{rulesId}
- **Purpose**: Assign rules to a game and create initial state
- **Controller Class**: scorekeep.GameController
- **Handler Method**: setGameRules(String sessionId, String gameId, String rulesId)
- **Path Variables**: sessionId (String), gameId (String), rulesId (String)
- **Request Body**: None
- **Response Body**: None
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException, GameNotFoundException
- **Dependencies**: GameFactory, RulesFactory, StateFactory, GameModel
- **Side Effects**: DynamoDB write to state table, DynamoDB update to game table

#### Set Game User
- **Method**: PUT
- **Path**: /api/game/{sessionId}/{gameId}/user/{user}
- **Purpose**: Add a user to a game
- **Path Variables**: sessionId (String), gameId (String), user (String)
- **Request Body**: None
- **Response Body**: None
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException, GameNotFoundException
- **Side Effects**: DynamoDB update to game table

#### Set Game Users (Bulk)
- **Method**: POST
- **Path**: /api/game/{sessionId}/{gameId}/users
- **Purpose**: Set all users for a game
- **Request Body**: `["userId1", "userId2"]`
- **Response Body**: None
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException, GameNotFoundException
- **Side Effects**: DynamoDB update to game table

#### Get/Set Game Name, Start Time, End Time, Move, State
- **Methods**: GET/PUT on sub-paths
- **Paths**: /api/game/{sessionId}/{gameId}/name, /name/{name}, /starttime/{startTime}, /endtime/{endTime}, /move/{moveId}, /state/{stateId}
- **Purpose**: Individual field getters/setters for game properties
- **Error Responses**: 404 — SessionNotFoundException, GameNotFoundException; NumberFormatException for time fields

---

### MoveController

#### Get Moves
- **Method**: GET
- **Path**: /api/move/{sessionId}/{gameId}
- **Purpose**: Get all moves for a game
- **Controller Class**: scorekeep.MoveController
- **Handler Method**: getMoves(String sessionId, String gameId)
- **Path Variables**: sessionId (String), gameId (String)
- **Request Body**: None
- **Response Body**: `[{"id": "string", "game": "string", "session": "string", "user": "string", "move": "string"}]`
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException, GameNotFoundException
- **Dependencies**: MoveFactory, MoveModel
- **Side Effects**: None

#### Create Move
- **Method**: POST
- **Path**: /api/move/{sessionId}/{gameId}/{userId}
- **Purpose**: Submit a new move, validate against rules, update game state
- **Controller Class**: scorekeep.MoveController
- **Handler Method**: newMove(String sessionId, String gameId, String userId, String move)
- **Path Variables**: sessionId (String), gameId (String), userId (String)
- **Request Body**: Move text string (e.g., "X5")
- **Response Body**: Move object
- **Success Status**: 200 OK
- **Error Responses**:
  - 404 — SessionNotFoundException, GameNotFoundException, StateNotFoundException
  - 400 — RulesException (invalid rules name or move invocation failure)
- **Dependencies**: MoveFactory, GameController, StateController, RulesFactory, TicTacToe (via reflection), MoveModel, StateModel
- **Side Effects**: DynamoDB writes to move and state tables, DynamoDB updates to game table, SNS notification on win

#### Get Move
- **Method**: GET
- **Path**: /api/move/{sessionId}/{gameId}/{moveId}
- **Purpose**: Get a specific move
- **Path Variables**: sessionId (String), gameId (String), moveId (String)
- **Request Body**: None
- **Response Body**: Move object
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException, MoveNotFoundException

---

### StateController

#### Get States
- **Method**: GET
- **Path**: /api/state/{sessionId}/{gameId}
- **Purpose**: Get all states for a game
- **Path Variables**: sessionId (String), gameId (String)
- **Response Body**: `[{"id": "string", "game": "string", "session": "string", "state": "string", "turn": ["string"]}]`
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException, GameNotFoundException

#### Get State
- **Method**: GET
- **Path**: /api/state/{sessionId}/{gameId}/{stateId}
- **Purpose**: Get a specific state
- **Path Variables**: sessionId (String), gameId (String), stateId (String)
- **Response Body**: State object
- **Success Status**: 200 OK
- **Error Responses**: 404 — SessionNotFoundException, GameNotFoundException, StateNotFoundException

---

### UserController

#### Create User
- **Method**: POST
- **Path**: /api/user
- **Purpose**: Create a new user (with optional name)
- **Controller Class**: scorekeep.UserController
- **Handler Method**: newUser(User userbody)
- **Request Body**: Optional `{"name": "string"}` or empty
- **Response Body**: `{"id": "string", "name": "string"}`
- **Success Status**: 200 OK
- **Error Responses**: None expected (IOException possible)
- **Dependencies**: UserFactory, UserModel
- **Side Effects**: DynamoDB write to user table, SNS notification with user name

#### Update User
- **Method**: PUT
- **Path**: /api/user/{userId}
- **Request Body**: User object
- **Response Body**: User object
- **Success Status**: 200 OK

#### Get All Users
- **Method**: GET
- **Path**: /api/user
- **Response Body**: `[{"id": "string", "name": "string"}]`
- **Success Status**: 200 OK

#### Get User
- **Method**: GET
- **Path**: /api/user/{userId}
- **Response Body**: User object
- **Success Status**: 200 OK
- **Error Responses**: 404 — UserNotFoundException

#### Delete User
- **Method**: DELETE
- **Path**: /api/user/{userId}
- **Success Status**: 200 OK
- **Error Responses**: 404 — UserNotFoundException

---

### RulesController

#### Get All Rules
- **Method**: GET
- **Path**: /api/rules
- **Response Body**: Collection of Rules objects
- **Success Status**: 200 OK

#### Get Rules
- **Method**: GET
- **Path**: /api/rules/{rulesId}
- **Path Variables**: rulesId (String)
- **Response Body**: Rules object
- **Success Status**: 200 OK
- **Error Responses**: Returns null if not found

---

## API Contract Summary Table

| Method | Path | Request Body | Response Body | Success | Error Codes |
|--------|------|-------------|---------------|---------|-------------|
| POST | /api/session | none | Session | 200 | — |
| PUT | /api/session/{sessionId} | Session | Session | 200 | — |
| GET | /api/session | none | List\<Session\> | 200 | — |
| GET | /api/session/{sessionId} | none | Session | 200 | 404 |
| DELETE | /api/session/{sessionId} | none | void | 200 | 404 |
| PUT | /api/session/{sessionId}/owner/{ownerId} | none | Session | 200 | 404 |
| PUT | /api/session/{sessionId}/game/{gameId} | none | void | 200 | 404 |
| GET | /api/game/{sessionId} | none | List\<Game\> | 200 | 404 |
| POST | /api/game/{sessionId} | none | Game | 200 | 404 |
| GET | /api/game/{sessionId}/{gameId} | none | Game | 200 | 404 |
| PUT | /api/game/{sessionId}/{gameId} | Game | Game | 200 | 404 |
| DELETE | /api/game/{sessionId}/{gameId} | none | void | 200 | 404 |
| PUT | /api/game/{sessionId}/{gameId}/rules/{rulesId} | none | void | 200 | 404 |
| PUT | /api/game/{sessionId}/{gameId}/user/{user} | none | void | 200 | 404 |
| POST | /api/game/{sessionId}/{gameId}/users | Set\<String\> | void | 200 | 404 |
| GET | /api/move/{sessionId}/{gameId} | none | List\<Move\> | 200 | 404 |
| POST | /api/move/{sessionId}/{gameId}/{userId} | String | Move | 200 | 400, 404 |
| GET | /api/move/{sessionId}/{gameId}/{moveId} | none | Move | 200 | 404 |
| GET | /api/state/{sessionId}/{gameId} | none | List\<State\> | 200 | 404 |
| GET | /api/state/{sessionId}/{gameId}/{stateId} | none | State | 200 | 404 |
| POST | /api/user | User (optional) | User | 200 | — |
| PUT | /api/user/{userId} | User | User | 200 | — |
| GET | /api/user | none | List\<User\> | 200 | — |
| GET | /api/user/{userId} | none | User | 200 | 404 |
| DELETE | /api/user/{userId} | none | void | 200 | 404 |
| GET | /api/rules | none | Collection\<Rules\> | 200 | — |
| GET | /api/rules/{rulesId} | none | Rules | 200 | — |

## Internal Service Interfaces

### SessionFactory
- **Methods**: `newSession()`, `getSession(String sessionId)`, `getSessions()`
- **Exceptions**: SessionNotFoundException

### GameFactory
- **Methods**: `newGame(String sessionId)`, `getGame(String sessionId, String gameId)`, `getGames(String sessionId)`
- **Exceptions**: SessionNotFoundException, GameNotFoundException

### MoveFactory
- **Methods**: `newMove(String sessionId, String gameId, String userId, String moveText)`, `getMove(String sessionId, String gameId, String moveId)`, `getMoves(String sessionId, String gameId)`
- **Exceptions**: SessionNotFoundException, GameNotFoundException, StateNotFoundException, RulesException, MoveNotFoundException

### StateFactory
- **Methods**: `newState(String sessionId, String gameId, String stateText, Set<String> turn)`, `getState(String sessionId, String gameId, String stateId)`, `getStates(String sessionId, String gameId)`
- **Exceptions**: SessionNotFoundException, GameNotFoundException, StateNotFoundException

### UserFactory
- **Methods**: `newUser()`, `newUser(String name)`, `getUser(String userId)`, `getUsers()`, `randomName()`
- **Exceptions**: IOException, UserNotFoundException

### RulesFactory
- **Methods**: `getRules(String id)`, `getAllRules()`
- **Exceptions**: None

### TicTacToe
- **Methods**: `getRules()`, `move(String oldState, String moveText)`, `toInt(char[] state, char turn)`, `checkWin(int state)`
- **Exceptions**: None (pure logic)

## Data Models (Request/Response Contracts)

### Session
- **DynamoDB Table**: scorekeep-session (env: SESSION_TABLE)
- **Fields**:
  - id — String — "id" — required (hash key)
  - owner — String — "owner" — optional
  - name — String — "name" — optional
  - users — Set\<String\> — "users" — optional
  - games — Set\<String\> — "games" — optional

### Game
- **DynamoDB Table**: scorekeep-game (env: GAME_TABLE)
- **Fields**:
  - id — String — "id" — required (hash key)
  - session — String — "session" — required (GSI: session-index)
  - name — String — "name" — optional
  - users — Set\<String\> — "users" — optional
  - rules — String — "rules" — optional
  - startTime — Date — "startTime" — optional
  - endTime — Date — "endTime" — optional
  - states — List\<String\> — "states" — optional
  - moves — List\<String\> — "moves" — optional

### User
- **DynamoDB Table**: scorekeep-user (env: USER_TABLE)
- **Fields**:
  - id — String — "id" — required (hash key)
  - name — String — "name" — optional

### Move
- **DynamoDB Table**: scorekeep-move (env: MOVE_TABLE)
- **Fields**:
  - id — String — "id" — required (hash key)
  - game — String — "game" — required (GSI: game-index)
  - session — String — "session" — required
  - user — String — "user" — required
  - move — String — "move" — required

### State
- **DynamoDB Table**: scorekeep-state (env: STATE_TABLE)
- **Fields**:
  - id — String — "id" — required (hash key)
  - game — String — "game" — required (GSI: game-index)
  - session — String — "session" — required
  - state — String — "state" — required
  - turn — Set\<String\> — "turn" — optional

### Rules (not persisted — in-memory only)
- **Fields**:
  - id — String — required
  - name — String — required
  - categories — String[] — optional
  - users — Integer[] — optional
  - teams — Integer — optional
  - phases — String[] — optional
  - moves — String[] — optional
  - initialState — String — optional
