package scorekeep;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;

class GameControllerTest {

  private MockMvc mockMvc;
  private GameFactory mockGameFactory;
  private RulesFactory mockRulesFactory;
  private StateFactory mockStateFactory;
  private GameModel mockModel;

  @BeforeEach
  void setUp() throws Exception {
    mockGameFactory = mock(GameFactory.class);
    mockRulesFactory = mock(RulesFactory.class);
    mockStateFactory = mock(StateFactory.class);
    mockModel = mock(GameModel.class);

    GameController controller = new GameController();
    TestUtils.setField(controller, "gameFactory", mockGameFactory);
    TestUtils.setField(controller, "rulesFactory", mockRulesFactory);
    TestUtils.setField(controller, "stateFactory", mockStateFactory);
    TestUtils.setField(controller, "model", mockModel);

    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void getGames_returns200WithArray() throws Exception {
    Game g1 = new Game("g1", "s1");
    when(mockGameFactory.getGames("s1")).thenReturn(Arrays.asList(g1));

    mockMvc.perform(get("/api/game/s1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value("g1"));
  }

  @Test
  void createGame_returns200() throws Exception {
    Game game = new Game("g1", "s1");
    when(mockGameFactory.newGame("s1")).thenReturn(game);

    mockMvc.perform(post("/api/game/s1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("g1"))
        .andExpect(jsonPath("$.session").value("s1"));
  }

  @Test
  void getGame_returns200() throws Exception {
    Game game = new Game("g1", "s1");
    game.setName("Test Game");
    when(mockGameFactory.getGame("s1", "g1")).thenReturn(game);

    mockMvc.perform(get("/api/game/s1/g1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("g1"))
        .andExpect(jsonPath("$.name").value("Test Game"));
  }

  @Test
  void getGame_notFound_returns404() throws Exception {
    when(mockGameFactory.getGame("s1", "missing")).thenThrow(new GameNotFoundException("missing"));

    mockMvc.perform(get("/api/game/s1/missing"))
        .andExpect(status().isNotFound());
  }

  @Test
  void updateGame_returns200() throws Exception {
    Game game = new Game("g1", "s1");
    game.setName("Updated");
    ObjectMapper mapper = new ObjectMapper();

    mockMvc.perform(put("/api/game/s1/g1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(game)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated"));

    verify(mockModel).saveGame(any(Game.class));
  }

  @Test
  void deleteGame_returns200() throws Exception {
    mockMvc.perform(delete("/api/game/s1/g1"))
        .andExpect(status().isOk());

    verify(mockModel).deleteGame("s1", "g1");
  }

  @Test
  void deleteGame_notFound_returns404() throws Exception {
    doThrow(new GameNotFoundException("missing")).when(mockModel).deleteGame("s1", "missing");

    mockMvc.perform(delete("/api/game/s1/missing"))
        .andExpect(status().isNotFound());
  }

  @Test
  void setGameRules_returns200() throws Exception {
    Game game = new Game("g1", "s1");
    game.setUsers(new HashSet<>(Arrays.asList("u1", "u2")));
    when(mockGameFactory.getGame("s1", "g1")).thenReturn(game);

    Rules rules = new Rules().setId("TicTacToe").setInitialState("X         ");
    when(mockRulesFactory.getRules("TicTacToe")).thenReturn(rules);

    State state = new State("st1", "s1", "g1", "X         ", game.getUsers());
    when(mockStateFactory.newState(eq("s1"), eq("g1"), eq("X         "), any())).thenReturn(state);

    mockMvc.perform(put("/api/game/s1/g1/rules/TicTacToe"))
        .andExpect(status().isOk());

    verify(mockModel).saveGame(any(Game.class));
  }

  @Test
  void setGameUser_returns200() throws Exception {
    Game game = new Game("g1", "s1");
    when(mockGameFactory.getGame("s1", "g1")).thenReturn(game);

    mockMvc.perform(put("/api/game/s1/g1/user/u1"))
        .andExpect(status().isOk());

    verify(mockModel).saveGame(any(Game.class));
  }

  @Test
  void setGameUsers_bulk_returns200() throws Exception {
    Game game = new Game("g1", "s1");
    when(mockGameFactory.getGame("s1", "g1")).thenReturn(game);

    mockMvc.perform(post("/api/game/s1/g1/users")
            .contentType(MediaType.APPLICATION_JSON)
            .content("[\"u1\",\"u2\"]"))
        .andExpect(status().isOk());

    verify(mockModel).saveGame(any(Game.class));
  }

  @Test
  void setGameMove_returns200() throws Exception {
    Game game = new Game("g1", "s1");
    when(mockGameFactory.getGame("s1", "g1")).thenReturn(game);

    mockMvc.perform(put("/api/game/s1/g1/move/m1"))
        .andExpect(status().isOk());

    verify(mockModel).saveGame(any(Game.class));
  }

  @Test
  void setGameState_returns200() throws Exception {
    Game game = new Game("g1", "s1");
    when(mockGameFactory.getGame("s1", "g1")).thenReturn(game);

    mockMvc.perform(put("/api/game/s1/g1/state/st1"))
        .andExpect(status().isOk());

    verify(mockModel).saveGame(any(Game.class));
  }
}
