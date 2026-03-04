package scorekeep;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SessionFactoryTest {

  private SessionFactory factory;
  private SessionModel mockModel;

  @BeforeEach
  void setUp() throws Exception {
    mockModel = mock(SessionModel.class);
    factory = new SessionFactory();
    TestUtils.setField(factory, "model", mockModel);
  }

  @Test
  void newSession_createsSessionWithIdAndSaves() {
    Session session = factory.newSession();
    assertNotNull(session);
    assertNotNull(session.getId());
    assertFalse(session.getId().isEmpty());
    verify(mockModel).saveSession(any(Session.class));
  }

  @Test
  void newSession_generatesUniqueIds() {
    Session s1 = factory.newSession();
    Session s2 = factory.newSession();
    assertNotEquals(s1.getId(), s2.getId());
  }

  @Test
  void getSession_delegatesToModel() throws Exception {
    Session expected = new Session("s1");
    when(mockModel.loadSession("s1")).thenReturn(expected);

    Session result = factory.getSession("s1");
    assertEquals("s1", result.getId());
    verify(mockModel).loadSession("s1");
  }

  @Test
  void getSession_throwsWhenNotFound() throws Exception {
    when(mockModel.loadSession("missing")).thenThrow(new SessionNotFoundException("missing"));

    assertThrows(SessionNotFoundException.class, () -> factory.getSession("missing"));
  }

  @Test
  void getSessions_delegatesToModel() {
    List<Session> expected = Arrays.asList(new Session("s1"), new Session("s2"));
    when(mockModel.loadSessions()).thenReturn(expected);

    List<Session> result = factory.getSessions();
    assertEquals(2, result.size());
    verify(mockModel).loadSessions();
  }
}
