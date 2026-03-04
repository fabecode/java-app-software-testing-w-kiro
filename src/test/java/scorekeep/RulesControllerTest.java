package scorekeep;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class RulesControllerTest {

  private MockMvc mockMvc;
  private RulesFactory mockRulesFactory;

  @BeforeEach
  void setUp() throws Exception {
    mockRulesFactory = mock(RulesFactory.class);

    RulesController controller = new RulesController();
    TestUtils.setField(controller, "rulesFactory", mockRulesFactory);

    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void getAllRules_returns200() throws Exception {
    Rules ttt = new Rules().setId("TicTacToe").setName("Tic Tac Toe");
    Collection<Rules> rules = Arrays.asList(ttt);
    when(mockRulesFactory.getAllRules()).thenReturn(rules);

    mockMvc.perform(get("/api/rules"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value("TicTacToe"));
  }

  @Test
  void getRulesById_returns200() throws Exception {
    Rules ttt = new Rules().setId("TicTacToe").setName("Tic Tac Toe");
    when(mockRulesFactory.getRules("TicTacToe")).thenReturn(ttt);

    mockMvc.perform(get("/api/rules/TicTacToe"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("TicTacToe"))
        .andExpect(jsonPath("$.name").value("Tic Tac Toe"));
  }

  @Test
  void getRulesById_notFound_returnsNull() throws Exception {
    when(mockRulesFactory.getRules("missing")).thenReturn(null);

    mockMvc.perform(get("/api/rules/missing"))
        .andExpect(status().isOk());
  }
}
