package com.example.restservice.exercises.annalyn;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AnnalynController.class)
class AnnalynControllerTest {
    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @CsvSource({"false,false,true,true,true,true,true,true", "true,true,false,false,false,true,false,false"})
    void evaluatesFavorableAndUnfavorableScenarios(String knight, String archer, String prisoner,
            String dog, boolean attack, boolean spy, boolean signal, boolean free) throws Exception {
        mvc.perform(get("/api/exercises/annalyn").param("knight", knight).param("archer", archer)
                        .param("prisoner", prisoner).param("dog", dog))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canFastAttack").value(attack))
                .andExpect(jsonPath("$.canSpy").value(spy))
                .andExpect(jsonPath("$.canSignalPrisoner").value(signal))
                .andExpect(jsonPath("$.canFreePrisoner").value(free))
                .andExpect(jsonPath("$.length()").value(4));
    }

    @ParameterizedTest
    @CsvSource({"knight,yes", "archer,1", "prisoner,awake", "dog,''", "dog,0"})
    void rejectsNonBooleanValues(String parameter, String value) throws Exception {
        var request = get("/api/exercises/annalyn");
        for (String name : new String[]{"knight", "archer", "prisoner", "dog"}) {
            request.param(name, name.equals(parameter) ? value : "false");
        }
        mvc.perform(request).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @Test
    void rejectsMissingParameter() throws Exception {
        mvc.perform(get("/api/exercises/annalyn").param("knight", "false")
                        .param("archer", "false").param("prisoner", "true"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void acceptsCaseInsensitiveBooleanValues() throws Exception {
        mvc.perform(get("/api/exercises/annalyn").param("knight", "FALSE")
                        .param("archer", "false").param("prisoner", "TRUE").param("dog", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canFreePrisoner").value(true));
    }
}
