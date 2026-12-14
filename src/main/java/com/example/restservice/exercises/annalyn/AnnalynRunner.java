package com.example.restservice.exercises.annalyn;

import com.example.restservice.exercises.ConsoleInput;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class AnnalynRunner {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            run(scanner);
        } catch (NoSuchElementException exception) {
            System.out.println("Fin de la entrada.");
        }
    }

    public static void run(Scanner scanner) {
        System.out.println("===== EJERCICIO 03: ANNALYN =====");
        boolean knight = ConsoleInput.readBoolean(scanner, "Caballero despierto (true/false): ");
        boolean archer = ConsoleInput.readBoolean(scanner, "Arquero despierto (true/false): ");
        boolean prisoner = ConsoleInput.readBoolean(scanner, "Prisionero despierto (true/false): ");
        boolean dog = ConsoleInput.readBoolean(scanner, "Perro presente (true/false): ");
        System.out.println("Ataque rapido: " + describe(AnnalynsInfiltration.canFastAttack(knight)));
        System.out.println("Espiar: " + describe(AnnalynsInfiltration.canSpy(knight, archer, prisoner)));
        System.out.println("Enviar senal: " + describe(AnnalynsInfiltration.canSignalPrisoner(archer, prisoner)));
        System.out.println("Liberar al prisionero: " + describe(AnnalynsInfiltration.canFreePrisoner(knight, archer, prisoner, dog)));
    }

    private static String describe(boolean allowed) {
        return allowed ? "Permitido" : "No permitido";
    }
}
