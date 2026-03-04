package scorekeep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class RulesTest {

  @Test
  void fluentBuilder_chainsSetters() {
    Rules rules = new Rules()
        .setId("r1")
        .setName("TestGame")
        .setCategories(new String[]{"cat1"})
        .setUsers(new Integer[]{2})
        .setTeams(0)
        .setPhases(new String[]{"phase1"})
        .setMoves(new String[]{"move1"})
        .setInitialState("initial");

    assertEquals("r1", rules.getId());
    assertEquals("TestGame", rules.getName());
    assertArrayEquals(new String[]{"cat1"}, rules.getCategories());
    assertArrayEquals(new Integer[]{2}, rules.getUsers());
    assertEquals(Integer.valueOf(0), rules.getTeams());
    assertArrayEquals(new String[]{"phase1"}, rules.getPhases());
    assertArrayEquals(new String[]{"move1"}, rules.getMoves());
    assertEquals("initial", rules.getInitialState());
  }

  @Test
  void fluentBuilder_returnsThis() {
    Rules rules = new Rules();
    Rules returned = rules.setId("r1");
    assertEquals(rules, returned);
  }
}
