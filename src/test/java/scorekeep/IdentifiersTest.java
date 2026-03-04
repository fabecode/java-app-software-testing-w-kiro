package scorekeep;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class IdentifiersTest {

  @Test
  void random_returnsNonNullString() {
    String id = Identifiers.random();
    assertNotNull(id);
    assertFalse(id.isEmpty());
  }

  @Test
  void random_returnsUniqueValues() {
    Set<String> ids = new HashSet<>();
    for (int i = 0; i < 100; i++) {
      ids.add(Identifiers.random());
    }
    // All 100 should be unique
    assertTrue(ids.size() == 100);
  }

  @Test
  void random_returnsAlphanumericUppercase() {
    String id = Identifiers.random();
    // Base-32 uppercase: 0-9 and A-V
    assertTrue(id.matches("[0-9A-V]+"));
  }

  @Test
  void random_consecutiveCallsAreDifferent() {
    String id1 = Identifiers.random();
    String id2 = Identifiers.random();
    assertNotEquals(id1, id2);
  }
}
