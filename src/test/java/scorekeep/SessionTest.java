package scorekeep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SessionTest {

  @Test
  void constructor_setsId() {
    Session session = new Session("test-id");
    assertEquals("test-id", session.getId());
  }

  @Test
  void defaultConstructor_fieldsAreNull() {
    Session session = new Session();
    assertNull(session.getId());
    assertNull(session.getOwner());
    assertNull(session.getName());
    assertNull(session.getUsers());
    assertNull(session.getGames());
  }

  @Test
  void addGame_lazyInitializesGamesSet() {
    Session session = new Session("s1");
    assertNull(session.getGames());
    session.addGame("game1");
    assertNotNull(session.getGames());
    assertTrue(session.getGames().contains("game1"));
  }

  @Test
  void addGame_addsToExistingSet() {
    Session session = new Session("s1");
    session.addGame("game1");
    session.addGame("game2");
    assertEquals(2, session.getGames().size());
  }

  @Test
  void clearGames_setsToNull() {
    Session session = new Session("s1");
    session.addGame("game1");
    session.clearGames();
    assertNull(session.getGames());
  }

  @Test
  void setOwner_setsAndGets() {
    Session session = new Session("s1");
    session.setOwner("user1");
    assertEquals("user1", session.getOwner());
  }
}
