package com.example.restservice.exercises.lasagna;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

class LasagnaTest {
    private final Lasagna lasagna = new Lasagna();

    @Test
    void expectsFortyMinutes() {
        assertThat(lasagna.expectedMinutesInOven()).isEqualTo(40);
    }

    @ParameterizedTest
    @CsvSource({"0,40", "30,10", "40,0", "15,25"})
    void calculatesRemainingOvenTime(int elapsed, int expected) {
        assertThat(lasagna.remainingMinutesInOven(elapsed)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"0,0", "1,2", "2,4", "5,10"})
    void preparesEachLayerInTwoMinutes(int layers, int expected) {
        assertThat(lasagna.preparationTimeInMinutes(layers)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"2,30,34", "3,0,6", "0,0,0", "5,40,50"})
    void addsPreparationAndElapsedOvenTime(int layers, int elapsed, int expected) {
        assertThat(lasagna.totalTimeInMinutes(layers, elapsed)).isEqualTo(expected);
    }
}
