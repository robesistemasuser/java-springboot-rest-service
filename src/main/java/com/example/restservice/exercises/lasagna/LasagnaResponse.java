package com.example.restservice.exercises.lasagna;

public record LasagnaResponse(int numberOfLayers, int actualMinutesInOven,
        int expectedMinutesInOven, int remainingMinutesInOven,
        int preparationTimeInMinutes, int totalTimeInMinutes) { }
