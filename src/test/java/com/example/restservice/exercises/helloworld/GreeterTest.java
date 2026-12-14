package com.example.restservice.exercises.helloworld;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

class GreeterTest {
    private final Greeter greeter = new Greeter();

    @Test
    void returnsWorldByDefault() {
        assertThat(greeter.getGreeting()).isEqualTo("Hello, World!");
    }

    @ParameterizedTest
    @CsvSource(value = {"Roberto|Hello, Roberto!", "Ana Maria|Hello, Ana Maria!", "''|Hello, World!", "'   '|Hello, World!", "' Roberto '|Hello, Roberto!"}, delimiter = '|')
    void greetsNamesAndNormalizesBlankInput(String name, String expected) {
        assertThat(greeter.getGreeting(name)).isEqualTo(expected);
    }

    @Test
    void treatsNullAsDefault() {
        assertThat(greeter.getGreeting(null)).isEqualTo("Hello, World!");
    }
}
