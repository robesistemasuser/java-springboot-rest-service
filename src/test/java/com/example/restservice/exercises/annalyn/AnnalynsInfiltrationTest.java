package com.example.restservice.exercises.annalyn;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

class AnnalynsInfiltrationTest {
    @ParameterizedTest
    @CsvSource({"false,true", "true,false"})
    void fastAttackRequiresSleepingKnight(boolean knight, boolean expected) {
        assertThat(AnnalynsInfiltration.canFastAttack(knight)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
        "false,false,false,false", "false,false,true,true",
        "false,true,false,true", "false,true,true,true",
        "true,false,false,true", "true,false,true,true",
        "true,true,false,true", "true,true,true,true"
    })
    void spyingRequiresSomeoneAwake(boolean knight, boolean archer, boolean prisoner, boolean expected) {
        assertThat(AnnalynsInfiltration.canSpy(knight, archer, prisoner)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"false,false,false", "false,true,true", "true,false,false", "true,true,false"})
    void signalingRequiresSleepingArcherAndAwakePrisoner(boolean archer, boolean prisoner, boolean expected) {
        assertThat(AnnalynsInfiltration.canSignalPrisoner(archer, prisoner)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
        "false,false,false,false,false", "false,false,false,true,true",
        "false,false,true,false,true", "false,false,true,true,true",
        "false,true,false,false,false", "false,true,false,true,false",
        "false,true,true,false,false", "false,true,true,true,false",
        "true,false,false,false,false", "true,false,false,true,true",
        "true,false,true,false,false", "true,false,true,true,true",
        "true,true,false,false,false", "true,true,false,true,false",
        "true,true,true,false,false", "true,true,true,true,false"
    })
    void freeingPrisonerFollowsExplicitTruthTable(boolean knight, boolean archer,
            boolean prisoner, boolean dog, boolean expected) {
        assertThat(AnnalynsInfiltration.canFreePrisoner(knight, archer, prisoner, dog)).isEqualTo(expected);
    }
}
