package ru.aston.hazova.hometask.console;

import org.junit.jupiter.api.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MenuTest {
    @AfterEach
    void tearDown() {
        System.setOut(System.out);
    }

    @Test
    @DisplayName("Все пункты меню выводятся")
    void menu_printMenu_allMenuItemsInput(){
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        Menu menu = new Menu();
        menu.printMenu();

        String output = outContent.toString();

        assertTrue(output.contains("What would you like to do?"));
        assertTrue(output.contains("1. Enter user"));
        assertTrue(output.contains("2. Find user by ID"));
        assertTrue(output.contains("3. Print all users"));
        assertTrue(output.contains("4. Delete user by ID"));
        assertTrue(output.contains("5. Update the user"));
        assertTrue(output.contains("0. Exit"));
    }


}
