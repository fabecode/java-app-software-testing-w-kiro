package scorekeep;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.HashSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class StateControllerTest {

  private MockMvc mockMvc;
  private StateFactory mockStateFactory;
  private StateModel mockModel;

  @BeforeEach
  void setUp() throws Exception {
    mockStateFactory = mock(StateFactory.class);
    mockModel = mock(StateModel.class);

    StateController controller = new StateController();
    TestUtils.setField(controller, "stateFactory", mockStateFactory);
    TestUtils.setField(controller, "model", mockModel);

    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void getStates_returns200WithArray() throws Exception {
    State s1 = new State("st1", "s1", "g1", "X         ", new HashSet<>(Arrays.asList("u1")));
    when(mockStateFactory.getStates("s1", "g1")).thenReturn(Arrays.asList(s1));

    mockMvc.perform(get("/api/state/s1/g1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value("st1"))
        .andExpect(jsonPath("$[0].state").value("X         "));
  }

  @Test
  void getState_returns200() throws Exception {
    State state = new State("st1", "s1", "g1", "X         ", new HashSet<>(Arrays.asList("u1")));
    when(mockStateFactory.getState("s1", "g1", "st1")).thenReturn(state);

    mockMvc.perform(get("/api/state/s1/g1/st1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("st1"))
        .andExpect(jsonPath("$.state").value("X         "));
  }

  @Test
  void getState_notFound_returns404() throws Exception {
    when(mockStateFactory.getState("s1", "g1", "missing"))
        .thenThrow(new StateNotFoundException("missing"));

    mockMvc.perform(get("/api/state/s1/g1/missing"))
        .andExpect(status().isNotFound());
  }
}
