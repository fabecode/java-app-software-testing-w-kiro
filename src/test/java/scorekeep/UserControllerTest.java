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

class UserControllerTest {

  private MockMvc mockMvc;
  private UserFactory mockFactory;
  private UserModel mockModel;

  @BeforeEach
  void setUp() throws Exception {
    mockFactory = mock(UserFactory.class);
    mockModel = mock(UserModel.class);

    UserController controller = new UserController();
    TestUtils.setField(controller, "factory", mockFactory);
    TestUtils.setField(controller, "model", mockModel);

    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void createUser_withNoBody_returns200() throws Exception {
    User user = new User("u1");
    user.setName("Billy");
    when(mockFactory.newUser()).thenReturn(user);

    mockMvc.perform(post("/api/user")
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("u1"))
        .andExpect(jsonPath("$.name").value("Billy"));
  }

  @Test
  void createUser_withName_returns200() throws Exception {
    User user = new User("u1");
    user.setName("CustomName");
    when(mockFactory.newUser("CustomName")).thenReturn(user);

    mockMvc.perform(post("/api/user")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"CustomName\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("u1"))
        .andExpect(jsonPath("$.name").value("CustomName"));
  }

  @Test
  void getAllUsers_returns200WithArray() throws Exception {
    User u1 = new User("u1");
    u1.setName("Alice");
    User u2 = new User("u2");
    u2.setName("Bob");
    when(mockFactory.getUsers()).thenReturn(Arrays.asList(u1, u2));

    mockMvc.perform(get("/api/user"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].id").value("u1"));
  }

  @Test
  void getUser_returns200() throws Exception {
    User user = new User("u1");
    user.setName("Alice");
    when(mockFactory.getUser("u1")).thenReturn(user);

    mockMvc.perform(get("/api/user/u1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("u1"))
        .andExpect(jsonPath("$.name").value("Alice"));
  }

  @Test
  void getUser_notFound_returns404() throws Exception {
    when(mockFactory.getUser("missing")).thenThrow(new UserNotFoundException("missing"));

    mockMvc.perform(get("/api/user/missing"))
        .andExpect(status().isNotFound());
  }

  @Test
  void updateUser_returns200() throws Exception {
    User user = new User("u1");
    user.setName("Updated");
    ObjectMapper mapper = new ObjectMapper();

    mockMvc.perform(put("/api/user/u1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(user)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated"));

    verify(mockModel).saveUser(any(User.class));
  }

  @Test
  void deleteUser_returns200() throws Exception {
    mockMvc.perform(delete("/api/user/u1"))
        .andExpect(status().isOk());

    verify(mockModel).deleteUser("u1");
  }

  @Test
  void deleteUser_notFound_returns404() throws Exception {
    doThrow(new UserNotFoundException("missing")).when(mockModel).deleteUser("missing");

    mockMvc.perform(delete("/api/user/missing"))
        .andExpect(status().isNotFound());
  }
}
