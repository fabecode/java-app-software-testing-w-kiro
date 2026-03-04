package scorekeep;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collection;
import org.junit.jupiter.api.Test;

class RulesFactoryTest {

  @Test
  void getRules_returnsTicTacToe() {
    RulesFactory factory = new RulesFactory();
    Rules rules = factory.getRules("TicTacToe");
    assertNotNull(rules);
    assertEquals("TicTacToe", rules.getId());
    assertEquals("Tic Tac Toe", rules.getName());
  }

  @Test
  void getRules_returnsNullForUnknown() {
    RulesFactory factory = new RulesFactory();
    Rules rules = factory.getRules("unknown");
    assertNull(rules);
  }

  @Test
  void getAllRules_containsTicTacToe() {
    RulesFactory factory = new RulesFactory();
    Collection<Rules> all = factory.getAllRules();
    assertNotNull(all);
    assertEquals(1, all.size());
  }
}
