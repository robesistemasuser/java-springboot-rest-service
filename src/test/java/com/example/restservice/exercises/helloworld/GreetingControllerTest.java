package com.example.restservice.exercises.helloworld;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GreetingController.class)
class GreetingControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void returnsDefaultGreetingAndPositiveId() throws Exception {
        mvc.perform(get("/greeting"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.id", greaterThan(0)))
                .andExpect(jsonPath("$.content").value("Hello, World!"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void greetsPersonalizedName() throws Exception {
        mvc.perform(get("/greeting").param("name", "Roberto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Hello, Roberto!"));
    }

    @Test
    void blankNameUsesDefault() throws Exception {
        mvc.perform(get("/greeting").param("name", "  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Hello, World!"));
    }
}
