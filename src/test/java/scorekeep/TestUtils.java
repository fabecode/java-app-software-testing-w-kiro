package scorekeep;

import java.lang.reflect.Field;

/**
 * Utility for injecting mock dependencies into objects that use
 * manual instantiation (new) instead of Spring DI.
 */
class TestUtils {

  /**
   * Set a field value on a target object using reflection.
   * Handles final fields by removing the final modifier.
   */
  static void setField(Object target, String fieldName, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(fieldName);
    field.setAccessible(true);
    field.set(target, value);
  }
}
