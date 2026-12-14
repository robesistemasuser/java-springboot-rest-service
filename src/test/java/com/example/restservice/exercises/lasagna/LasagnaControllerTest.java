package com.example.restservice.exercises.lasagna;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LasagnaController.class)
class LasagnaControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void calculatesAllResponseFields() throws Exception {
        mvc.perform(get("/api/exercises/lasagna").param("layers", "2").param("minutes", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numberOfLayers").value(2))
                .andExpect(jsonPath("$.actualMinutesInOven").value(30))
                .andExpect(jsonPath("$.expectedMinutesInOven").value(40))
                .andExpect(jsonPath("$.remainingMinutesInOven").value(10))
                .andExpect(jsonPath("$.preparationTimeInMinutes").value(4))
                .andExpect(jsonPath("$.totalTimeInMinutes").value(34))
                .andExpect(jsonPath("$.length()").value(6));
    }

    @ParameterizedTest
    @CsvSource({"-1,30", "2,-1", "2,41", "2147483647,0", "abc,30", "2,1.5", "'',30"})
    void rejectsInvalidInputsWithReadableProblem(String layers, String minutes) throws Exception {
        mvc.perform(get("/api/exercises/lasagna").param("layers", layers).param("minutes", minutes))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @ParameterizedTest
    @CsvSource({"layers,2", "minutes,30"})
    void requiresBothParameters(String parameter, String value) throws Exception {
        mvc.perform(get("/api/exercises/lasagna").param(parameter, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @Test
    void acceptsZeroLayersAndCompletedCooking() throws Exception {
        mvc.perform(get("/api/exercises/lasagna").param("layers", "0").param("minutes", "40"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.remainingMinutesInOven").value(0))
                .andExpect(jsonPath("$.totalTimeInMinutes").value(40));
    }
}
