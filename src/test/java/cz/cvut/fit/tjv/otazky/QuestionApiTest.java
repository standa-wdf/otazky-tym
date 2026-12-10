package cz.cvut.fit.tjv.otazky;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class QuestionApiTest {

    @Autowired MockMvc mvc;

    private void ask(String json) throws Exception {
        mvc.perform(post("/api/questions").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void createReturns201WithLocationAndAnonymousAuthor() throws Exception {
        mvc.perform(
                        post("/api/questions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
						{"text": "Počítá se čtení do limitu?"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/questions/1")))
                .andExpect(jsonPath("$.author").value("anonym"))
                .andExpect(jsonPath("$.votes").value(0));
    }

    @Test
    void blankTextReturns400ProblemDetail() throws Exception {
        mvc.perform(
                        post("/api/questions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
						{"text": "   "}"""))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/problem+json"));
    }

    @Test
    void listIsSortedByVotes() throws Exception {
        ask(
                """
				{"text": "První", "author": "Jana"}""");
        ask(
                """
				{"text": "Druhá"}""");
        mvc.perform(post("/api/questions/2/vote"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.votes").value(1));

        mvc.perform(get("/api/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("Druhá"))
                .andExpect(jsonPath("$[1].author").value("Jana"));
    }

    @Test
    void voteForMissingQuestionReturns404() throws Exception {
        mvc.perform(post("/api/questions/999/vote")).andExpect(status().isNotFound());
    }
}
