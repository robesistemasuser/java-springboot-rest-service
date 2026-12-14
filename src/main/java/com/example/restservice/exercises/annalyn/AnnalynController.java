package com.example.restservice.exercises.annalyn;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AnnalynController {
    @GetMapping("/api/exercises/annalyn")
    public AnnalynResponse evaluate(@RequestParam("knight") String knight,
            @RequestParam("archer") String archer, @RequestParam("prisoner") String prisoner,
            @RequestParam("dog") String dog) {
        boolean knightAwake = parseBoolean(knight, "knight");
        boolean archerAwake = parseBoolean(archer, "archer");
        boolean prisonerAwake = parseBoolean(prisoner, "prisoner");
        boolean dogPresent = parseBoolean(dog, "dog");
        return new AnnalynResponse(AnnalynsInfiltration.canFastAttack(knightAwake),
                AnnalynsInfiltration.canSpy(knightAwake, archerAwake, prisonerAwake),
                AnnalynsInfiltration.canSignalPrisoner(archerAwake, prisonerAwake),
                AnnalynsInfiltration.canFreePrisoner(knightAwake, archerAwake, prisonerAwake, dogPresent));
    }

    private static boolean parseBoolean(String value, String parameter) {
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, parameter + " debe ser true o false.");
        }
        return Boolean.parseBoolean(value);
    }
}
