package com.course.registration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CourseControllerTest {
    @Autowired MockMvc mvc;

    @Test void enrollAndDropThroughHttpApi() throws Exception {
        mvc.perform(post("/api/course/enroll")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"learnerId\":\"a\",\"hasPrerequisite\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ENROLLED"));

        mvc.perform(post("/api/course/drop")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"learnerId\":\"a\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DROPPED"));
    }

    @Test void chatEndpointWorksWithoutApiKey() throws Exception {
        mvc.perform(post("/api/course/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"What is the capacity status?\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.reply").exists());
    }
}
