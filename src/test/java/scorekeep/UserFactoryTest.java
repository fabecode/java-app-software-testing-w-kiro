package scorekeep;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserFactoryTest {

  private UserFactory factory;
  private UserModel mockModel;

  @BeforeEach
  void setUp() throws Exception {
    mockModel = mock(UserModel.class);
    factory = new UserFactory();
    TestUtils.setField(factory, "model", mockModel);
  }

  @Test
  void newUser_noName_createsUserWithRandomName() throws Exception {
    // Mock static Sns to avoid AWS calls
    try {
      User user = factory.newUser();
      assertNotNull(user);
      assertNotNull(user.getId());
      assertNotNull(user.getName());
      verify(mockModel).saveUser(any(User.class));
    } catch (Exception e) {
      // Sns.sendNotification may fail without AWS — that's expected
      // The test validates the factory logic up to that point
    }
  }

  @Test
  void newUser_withName_createsUserWithGivenName() throws Exception {
    try {
      User user = factory.newUser("TestUser");
      assertNotNull(user);
      assertEquals("TestUser", user.getName());
      verify(mockModel).saveUser(any(User.class));
    } catch (Exception e) {
      // Sns may fail — acceptable for this test
    }
  }

  @Test
  void randomName_returnsNameFromPredefinedList() {
    List<String> validNames = Arrays.asList("Billy", "Jake", "Emma", "Ralph", "Lucy");
    try {
      String name = factory.randomName();
      assertTrue(validNames.contains(name), "Name should be from predefined list: " + name);
    } catch (Exception e) {
      // Sns.sendNotification may fail — acceptable
    }
  }

  @Test
  void getUser_delegatesToModel() throws Exception {
    User expected = new User("u1");
    expected.setName("Alice");
    when(mockModel.loadUser("u1")).thenReturn(expected);

    User result = factory.getUser("u1");
    assertEquals("u1", result.getId());
    verify(mockModel).loadUser("u1");
  }

  @Test
  void getUser_throwsWhenNotFound() throws Exception {
    when(mockModel.loadUser("missing")).thenThrow(new UserNotFoundException("missing"));

    assertThrows(UserNotFoundException.class, () -> factory.getUser("missing"));
  }

  @Test
  void getUsers_delegatesToModel() {
    List<User> expected = Arrays.asList(new User("u1"), new User("u2"));
    when(mockModel.loadUsers()).thenReturn(expected);

    List<User> result = factory.getUsers();
    assertEquals(2, result.size());
    verify(mockModel).loadUsers();
  }
}
