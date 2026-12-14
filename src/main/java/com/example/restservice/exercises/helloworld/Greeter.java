package com.example.restservice.exercises.helloworld;

public class Greeter {

    private static final String TEMPLATE = "Hello, %s!";

    public String getGreeting() {
        return getGreeting("World");
    }

    public String getGreeting(String name) {
        return String.format(TEMPLATE, name == null || name.isBlank() ? "World" : name.strip());
    }
}
