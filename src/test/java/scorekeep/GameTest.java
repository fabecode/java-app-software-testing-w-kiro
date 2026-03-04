package scorekeep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import org.junit.jupiter.api.Test;

class GameTest {

  @Test
  void constructor_setsIdAndSession() {
    Game game = new Game("g1", "s1");
    assertEquals("g1", game.getId());
    assertEquals("s1", game.getSession());
  }

  @Test
  void defaultConstructor_fieldsAreNull() {
    Game game = new Game();
    assertNull(game.getId());
    assertNull(game.getSession());
    assertNull(game.getUsers());
    assertNull(game.getStates());
    assertNull(game.getMoves());
  }

  @Test
  void setUser_lazyInitializesUsersSet() {
    Game game = new Game("g1", "s1");
    assertNull(game.getUsers());
    game.setUser("user1");
    assertNotNull(game.getUsers());
    assertTrue(game.getUsers().contains("user1"));
  }

  @Test
  void setState_lazyInitializesStatesList() {
    Game game = new Game("g1", "s1");
    assertNull(game.getStates());
    game.setState("state1");
    assertNotNull(game.getStates());
    assertEquals(1, game.getStates().size());
    assertEquals("state1", game.getStates().get(0));
  }

  @Test
  void setMove_lazyInitializesMovesList() {
    Game game = new Game("g1", "s1");
    assertNull(game.getMoves());
    game.setMove("move1");
    assertNotNull(game.getMoves());
    assertEquals(1, game.getMoves().size());
    assertEquals("move1", game.getMoves().get(0));
  }

  @Test
  void setStartTime_setsAndGets() {
    Game game = new Game("g1", "s1");
    Date now = new Date();
    game.setStartTime(now);
    assertEquals(now, game.getStartTime());
  }

  @Test
  void setEndTime_setsAndGets() {
    Game game = new Game("g1", "s1");
    Date now = new Date();
    game.setEndTime(now);
    assertEquals(now, game.getEndTime());
  }
}
