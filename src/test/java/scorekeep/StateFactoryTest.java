package scorekeep;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StateFactoryTest {

  private StateFactory factory;
  private StateModel mockModel;

  @BeforeEach
  void setUp() throws Exception {
    mockModel = mock(StateModel.class);
    factory = new StateFactory();
    TestUtils.setField(factory, "model", mockModel);
  }

  @Test
  void newState_createsStateAndSaves() throws Exception {
    Set<String> turn = new HashSet<>(Arrays.asList("u1"));
    State state = factory.newState("s1", "g1", "X         ", turn);
    assertNotNull(state);
    assertNotNull(state.getId());
    assertEquals("s1", state.getSession());
    assertEquals("g1", state.getGame());
    assertEquals("X         ", state.getState());
    verify(mockModel).saveState(any(State.class));
  }

  @Test
  void getState_delegatesToModel() throws Exception {
    State expected = new State("st1", "s1", "g1", "X         ", null);
    when(mockModel.loadState("st1")).thenReturn(expected);

    State result = factory.getState("s1", "g1", "st1");
    assertEquals("st1", result.getId());
  }

  @Test
  void getStates_delegatesToModel() throws Exception {
    List<State> expected = Arrays.asList(new State("st1", "s1", "g1", "X         ", null));
    when(mockModel.loadStates("s1", "g1")).thenReturn(expected);

    List<State> result = factory.getStates("s1", "g1");
    assertEquals(1, result.size());
  }
}
