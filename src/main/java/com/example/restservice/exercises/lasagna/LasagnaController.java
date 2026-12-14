package com.example.restservice.exercises.lasagna;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LasagnaController {
    // Evita overflow en 2 * layers + minutes, incluso con 40 minutos de coccion.
    public static final int MAX_LAYERS = (Integer.MAX_VALUE - 40) / 2;
    private final Lasagna lasagna = new Lasagna();

    @GetMapping("/api/exercises/lasagna")
    public LasagnaResponse calculate(@RequestParam("layers") int layers, @RequestParam("minutes") int minutes) {
        if (layers < 0 || layers > MAX_LAYERS || minutes < 0 || minutes > lasagna.expectedMinutesInOven()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "layers debe estar entre 0 y " + MAX_LAYERS + "; minutes entre 0 y 40.");
        }
        return new LasagnaResponse(layers, minutes, lasagna.expectedMinutesInOven(),
                lasagna.remainingMinutesInOven(minutes), lasagna.preparationTimeInMinutes(layers),
                lasagna.totalTimeInMinutes(layers, minutes));
    }
}
