package scorekeep;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.Collections;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;

class SessionControllerTest {

  private MockMvc mockMvc;
  private SessionFactory mockFactory;
  private SessionModel mockModel;

  @BeforeEach
  void setUp() throws Exception {
    mockFactory = mock(SessionFactory.class);
    mockModel = mock(SessionModel.class);

    SessionController controller = new SessionController();
    TestUtils.setField(controller, "sessionFactory", mockFactory);
    TestUtils.setField(controller, "model", mockModel);

    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void createSession_returns200WithSessionJson() throws Exception {
    Session session = new Session("s1");
    when(mockFactory.newSession()).thenReturn(session);

    mockMvc.perform(post("/api/session"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("s1"));
  }

  @Test
  void getAllSessions_returns200WithArray() throws Exception {
    Session s1 = new Session("s1");
    Session s2 = new Session("s2");
    when(mockFactory.getSessions()).thenReturn(Arrays.asList(s1, s2));

    mockMvc.perform(get("/api/session"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].id").value("s1"));
  }

  @Test
  void getAllSessions_emptyList() throws Exception {
    when(mockFactory.getSessions()).thenReturn(Collections.emptyList());

    mockMvc.perform(get("/api/session"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  void getSession_returns200() throws Exception {
    Session session = new Session("s1");
    session.setName("Test Session");
    when(mockFactory.getSession("s1")).thenReturn(session);

    mockMvc.perform(get("/api/session/s1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("s1"))
        .andExpect(jsonPath("$.name").value("Test Session"));
  }

  @Test
  void getSession_notFound_returns404() throws Exception {
    when(mockFactory.getSession("missing")).thenThrow(new SessionNotFoundException("missing"));

    mockMvc.perform(get("/api/session/missing"))
        .andExpect(status().isNotFound());
  }

  @Test
  void updateSession_returns200() throws Exception {
    Session session = new Session("s1");
    session.setName("Updated");
    ObjectMapper mapper = new ObjectMapper();

    mockMvc.perform(put("/api/session/s1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(session)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated"));

    verify(mockModel).saveSession(any(Session.class));
  }

  @Test
  void deleteSession_returns200() throws Exception {
    mockMvc.perform(delete("/api/session/s1"))
        .andExpect(status().isOk());

    verify(mockModel).deleteSession("s1");
  }

  @Test
  void deleteSession_notFound_returns404() throws Exception {
    doThrow(new SessionNotFoundException("missing")).when(mockModel).deleteSession("missing");

    mockMvc.perform(delete("/api/session/missing"))
        .andExpect(status().isNotFound());
  }

  @Test
  void setOwner_returns200WithUpdatedSession() throws Exception {
    Session session = new Session("s1");
    when(mockFactory.getSession("s1")).thenReturn(session);

    mockMvc.perform(put("/api/session/s1/owner/user1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.owner").value("user1"));

    verify(mockModel).saveSession(any(Session.class));
  }

  @Test
  void setOwner_notFound_returns404() throws Exception {
    when(mockFactory.getSession("missing")).thenThrow(new SessionNotFoundException("missing"));

    mockMvc.perform(put("/api/session/missing/owner/user1"))
        .andExpect(status().isNotFound());
  }

  @Test
  void addGameToSession_returns200() throws Exception {
    Session session = new Session("s1");
    when(mockFactory.getSession("s1")).thenReturn(session);

    mockMvc.perform(put("/api/session/s1/game/g1"))
        .andExpect(status().isOk());

    verify(mockModel).saveSession(any(Session.class));
  }
}
