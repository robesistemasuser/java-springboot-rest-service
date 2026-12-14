package com.example.restservice.exercises;

import com.example.restservice.exercises.helloworld.HelloWorldRunner;
import com.example.restservice.exercises.lasagna.LasagnaRunner;
import com.example.restservice.exercises.annalyn.AnnalynRunner;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ExercisesRunner {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("""
                        ====================================
                                 JAVA LEARNING LAB
                        ====================================
                        1. Hello World
                        2. Lasagna
                        3. Annalyn's Infiltration
                        4. Ejecutar todos los ejercicios
                        0. Salir
                        """);
                int option = ConsoleInput.readInt(scanner, "Seleccione una opcion: ", 0, 4);
                switch (option) {
                    case 0 -> { return; }
                    case 1 -> HelloWorldRunner.run(scanner);
                    case 2 -> LasagnaRunner.run(scanner);
                    case 3 -> AnnalynRunner.run(scanner);
                    case 4 -> {
                        HelloWorldRunner.run(scanner);
                        LasagnaRunner.run(scanner);
                        AnnalynRunner.run(scanner);
                    }
                    default -> throw new IllegalStateException("Opcion fuera del rango validado.");
                }
            }
        } catch (NoSuchElementException exception) {
            System.out.println("Fin de la entrada. Hasta pronto.");
        }
    }
}
