package scorekeep;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;

class MoveControllerTest {

  private MockMvc mockMvc;
  private MoveFactory mockMoveFactory;
  private MoveModel mockModel;

  @BeforeEach
  void setUp() throws Exception {
    mockMoveFactory = mock(MoveFactory.class);
    mockModel = mock(MoveModel.class);

    MoveController controller = new MoveController();
    TestUtils.setField(controller, "moveFactory", mockMoveFactory);
    TestUtils.setField(controller, "model", mockModel);

    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void getMoves_returns200WithArray() throws Exception {
    Move m1 = new Move().setId("m1").setSession("s1").setGame("g1").setUser("u1").setMove("X5");
    when(mockMoveFactory.getMoves("s1", "g1")).thenReturn(Arrays.asList(m1));

    mockMvc.perform(get("/api/move/s1/g1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value("m1"))
        .andExpect(jsonPath("$[0].move").value("X5"));
  }

  @Test
  void createMove_returns200() throws Exception {
    Move move = new Move().setId("m1").setSession("s1").setGame("g1").setUser("u1").setMove("X5");
    when(mockMoveFactory.newMove("s1", "g1", "u1", "X5")).thenReturn(move);

    mockMvc.perform(post("/api/move/s1/g1/u1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("X5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("m1"))
        .andExpect(jsonPath("$.move").value("X5"));
  }

  @Test
  void createMove_gameNotFound_returns404() throws Exception {
    when(mockMoveFactory.newMove("s1", "g1", "u1", "X5"))
        .thenThrow(new GameNotFoundException("g1"));

    mockMvc.perform(post("/api/move/s1/g1/u1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("X5"))
        .andExpect(status().isNotFound());
  }

  @Test
  void createMove_invalidRules_returns400() throws Exception {
    when(mockMoveFactory.newMove("s1", "g1", "u1", "X5"))
        .thenThrow(new RulesException("badRules"));

    mockMvc.perform(post("/api/move/s1/g1/u1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("X5"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void getMove_returns200() throws Exception {
    Move move = new Move().setId("m1").setSession("s1").setGame("g1").setUser("u1").setMove("X5");
    when(mockMoveFactory.getMove("s1", "g1", "m1")).thenReturn(move);

    mockMvc.perform(get("/api/move/s1/g1/m1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("m1"));
  }

  @Test
  void getMove_notFound_returns404() throws Exception {
    when(mockMoveFactory.getMove("s1", "g1", "missing"))
        .thenThrow(new MoveNotFoundException("missing"));

    mockMvc.perform(get("/api/move/s1/g1/missing"))
        .andExpect(status().isNotFound());
  }
}
