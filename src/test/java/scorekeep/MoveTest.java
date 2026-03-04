package scorekeep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class MoveTest {

  @Test
  void fluentBuilder_chainsSetters() {
    Move move = new Move()
        .setId("m1")
        .setSession("s1")
        .setGame("g1")
        .setUser("u1")
        .setMove("X5");

    assertEquals("m1", move.getId());
    assertEquals("s1", move.getSession());
    assertEquals("g1", move.getGame());
    assertEquals("u1", move.getUser());
    assertEquals("X5", move.getMove());
  }

  @Test
  void fluentBuilder_returnsThis() {
    Move move = new Move();
    Move returned = move.setId("m1");
    assertEquals(move, returned);
  }
}
