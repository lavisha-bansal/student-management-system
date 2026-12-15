package dev.studentrecords.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:apistudents;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=file:../database/schema.sql"
})
@AutoConfigureMockMvc
class StudentApiTest {
    private static final String STUDENTS = "/api/students";
    private static final String ASHA = """
            {"name":"Asha Sharma","email":"asha@example.com","program":"CSE"}
            """;
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;
    @Autowired StudentRepository students;

    @BeforeEach
    void clearTestDatabase() {
        students.deleteAll();
    }

    @Test
    void completeCrudFlow() throws Exception {
        String body = http.perform(post(STUDENTS).contentType(MediaType.APPLICATION_JSON).content(ASHA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Asha Sharma"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();
        String resource = STUDENTS + "/" + id;
        http.perform(get(resource)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.com"));
        http.perform(get(STUDENTS)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value((int) id));
        http.perform(put(resource).contentType(MediaType.APPLICATION_JSON).content(ASHA.replace("CSE", "IT")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.program").value("IT"));
        http.perform(get(resource)).andExpect(jsonPath("$.program").value("IT"));
        http.perform(delete(resource)).andExpect(status().isNoContent());
        http.perform(get(resource)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidBody() throws Exception {
        http.perform(post(STUDENTS).contentType(MediaType.APPLICATION_JSON)
                        .content(ASHA.replace("asha@example.com", "invalid")))
                .andExpect(status().isBadRequest());
        http.perform(get(STUDENTS)).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void updateAndDeleteReturnNotFoundForMissingId() throws Exception {
        String resource = STUDENTS + "/123456";
        http.perform(put(resource).contentType(MediaType.APPLICATION_JSON).content(ASHA))
                .andExpect(status().isNotFound());
        http.perform(delete(resource)).andExpect(status().isNotFound());
    }
}
