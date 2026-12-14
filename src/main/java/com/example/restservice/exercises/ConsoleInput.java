package com.example.restservice.exercises;

import java.util.NoSuchElementException;
import java.util.Scanner;

public final class ConsoleInput {
    private ConsoleInput() { }

    public static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Fin de la entrada.");
        }
        return scanner.nextLine().strip();
    }

    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            String value = readLine(scanner, prompt);
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException exception) {
                // Se solicita otra entrada; el contrato de los ejercicios no cambia.
            }
            System.out.printf("Ingrese un entero entre %d y %d.%n", min, max);
        }
    }

    public static boolean readBoolean(Scanner scanner, String prompt) {
        while (true) {
            String value = readLine(scanner, prompt);
            if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
                return Boolean.parseBoolean(value);
            }
            System.out.println("Ingrese true o false.");
        }
    }
}
