package com.example.restservice.exercises.helloworld;

import com.example.restservice.exercises.ConsoleInput;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class HelloWorldRunner {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            run(scanner);
        } catch (NoSuchElementException exception) {
            System.out.println("Fin de la entrada.");
        }
    }

    public static void run(Scanner scanner) {
        System.out.println("===== EJERCICIO 01: HELLO WORLD =====");
        String name = ConsoleInput.readLine(scanner, "Ingrese su nombre (opcional): ");
        System.out.println(new Greeter().getGreeting(name));
    }
}
