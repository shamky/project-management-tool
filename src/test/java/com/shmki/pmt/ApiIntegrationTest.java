package com.shmki.pmt;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class ApiIntegrationTest {
  @Container
  static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4");

  @DynamicPropertySource
  static void props(DynamicPropertyRegistry r) {
    r.add("spring.datasource.url", mysql::getJdbcUrl);
    r.add("spring.datasource.username", mysql::getUsername);
    r.add("spring.datasource.password", mysql::getPassword);
    r.add("app.jwt.secret", () -> java.util.Base64.getEncoder().encodeToString(new byte[32]));
  }

  @Autowired
  MockMvc mvc;
  @Autowired
  ObjectMapper json;

  @Test
  void projectLifecycle() throws Exception {
    String credentials = "{\"email\":\"owner@example.com\",\"password\":\"password123\"}";
    mvc.perform(post("/api/v1/auth/register").contentType("application/json")
        .content("{\"name\":\"Owner\",\"email\":\"owner@example.com\",\"password\":\"password123\"}"))
        .andExpect(status().isCreated());
    String token = json
        .readTree(mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(credentials))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString())
        .get("accessToken").asText();
    mvc.perform(get("/api/v1/projects")).andExpect(status().isUnauthorized());
    String auth = "Bearer " + token;
    long id = json
        .readTree(mvc
            .perform(post("/api/v1/projects").header("Authorization", auth).contentType("application/json")
                .content("{\"name\":\"Demo\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.myRole").value("OWNER")).andReturn().getResponse()
            .getContentAsString())
        .get("id").asLong();
    mvc.perform(post("/api/v1/projects/" + id + "/tasks").header("Authorization", auth).contentType("application/json")
        .content("{\"title\":\"Test\",\"priority\":\"HIGH\"}")).andExpect(status().isCreated());
    mvc.perform(get("/api/v1/projects/" + id + "/summary").header("Authorization", auth)).andExpect(status().isOk())
        .andExpect(jsonPath("$.totalTasks").value(1));
    mvc.perform(delete("/api/v1/projects/" + id).header("Authorization", auth)).andExpect(status().isNoContent());
  }
}
