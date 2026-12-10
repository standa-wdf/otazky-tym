package cz.cvut.fit.tjv.otazky;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Profil dev: migrace do vlastního schématu a ukázková data. */
@SpringBootTest(
        properties = "spring.datasource.url=jdbc:h2:mem:env;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class EnvironmentTest {

    @Autowired MockMvc mvc;

    @Test
    void devHasItsNameAndSampleData() throws Exception {
        mvc.perform(get("/api/info")).andExpect(jsonPath("$.env").value("dev"));
        mvc.perform(get("/api/questions")).andExpect(jsonPath("$.length()").value(3));
    }
}
