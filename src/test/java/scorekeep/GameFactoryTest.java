package scorekeep;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameFactoryTest {

  private GameFactory factory;
  private GameModel mockModel;
  private SessionController mockSessionController;

  @BeforeEach
  void setUp() throws Exception {
    mockModel = mock(GameModel.class);
    mockSessionController = mock(SessionController.class);
    factory = new GameFactory();
    TestUtils.setField(factory, "model", mockModel);
    TestUtils.setField(factory, "sessionController", mockSessionController);
  }

  @Test
  void newGame_createsGameAndRegistersToSession() throws Exception {
    Game game = factory.newGame("s1");
    assertNotNull(game);
    assertNotNull(game.getId());
    assertEquals("s1", game.getSession());
    verify(mockModel).saveGame(any(Game.class));
    verify(mockSessionController).setSessionGame(eq("s1"), anyString());
  }

  @Test
  void getGame_delegatesToModel() throws Exception {
    Game expected = new Game("g1", "s1");
    when(mockModel.loadGame("g1")).thenReturn(expected);

    Game result = factory.getGame("s1", "g1");
    assertEquals("g1", result.getId());
  }

  @Test
  void getGames_delegatesToModel() throws Exception {
    List<Game> expected = Arrays.asList(new Game("g1", "s1"));
    when(mockModel.loadGames("s1")).thenReturn(expected);

    List<Game> result = factory.getGames("s1");
    assertEquals(1, result.size());
  }
}
