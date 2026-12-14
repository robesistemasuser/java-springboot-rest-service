package com.example.restservice.exercises.lasagna;

import com.example.restservice.exercises.ConsoleInput;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class LasagnaRunner {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            run(scanner);
        } catch (NoSuchElementException exception) {
            System.out.println("Fin de la entrada.");
        }
    }

    public static void run(Scanner scanner) {
        System.out.println("===== EJERCICIO 02: LASAGNA =====");
        int layers = ConsoleInput.readInt(scanner, "Numero de capas: ", 0, LasagnaController.MAX_LAYERS);
        int minutes = ConsoleInput.readInt(scanner, "Minutos transcurridos en el horno: ", 0, 40);
        Lasagna lasagna = new Lasagna();
        System.out.printf("Tiempo esperado: %d minutos%n", lasagna.expectedMinutesInOven());
        System.out.printf("Tiempo restante: %d minutos%n", lasagna.remainingMinutesInOven(minutes));
        System.out.printf("Tiempo de preparacion: %d minutos%n", lasagna.preparationTimeInMinutes(layers));
        System.out.printf("Tiempo total: %d minutos%n", lasagna.totalTimeInMinutes(layers, minutes));
    }
}
