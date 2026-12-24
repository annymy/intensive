package ru.aston.hazova.hometask.console;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import ru.aston.hazova.hometask.dao.UserDao;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class ConsoleAppOperationsTest {
    ConsoleApp consoleApp;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    @Mock
    private Scanner scanner;

    @Mock
    private UserDao userDao;

    @BeforeEach
    void setUp() {
        consoleApp = new ConsoleApp(scanner, userDao);
        System.setOut(new PrintStream(outContent));
    }


    @Test
    @DisplayName("1 - вызывает inputUser")
    void operations_one_callsInputUser() {
        ConsoleApp spyApp = spy(consoleApp);

        doNothing().when(spyApp).inputUser();

        spyApp.operations(1);

        verify(spyApp).inputUser();

        verify(spyApp, never()).outOneUser();
        verify(spyApp, never()).outAllUsers();
        verify(spyApp, never()).deleteOneUser();
        verify(spyApp, never()).updateUser();
    }

    @Test
    @DisplayName("2 - вызывает outOneUser")
    void operations_two_callsOutOneUser() {
        ConsoleApp spyApp = spy(consoleApp);
        doNothing().when(spyApp).outOneUser();

        spyApp.operations(2);

        verify(spyApp).outOneUser();

        verify(spyApp, never()).inputUser();
        verify(spyApp, never()).outAllUsers();
        verify(spyApp, never()).deleteOneUser();
        verify(spyApp, never()).updateUser();
    }

    @Test
    @DisplayName("3 - вызывает outAllUsers")
    void operations_one_callsOutAllUsers() {
        ConsoleApp spyApp = spy(consoleApp);
        doNothing().when(spyApp).outAllUsers();

        spyApp.operations(3);

        verify(spyApp).outAllUsers();

        verify(spyApp, never()).outOneUser();
        verify(spyApp, never()).inputUser();
        verify(spyApp, never()).deleteOneUser();
        verify(spyApp, never()).updateUser();
    }

    @Test
    @DisplayName("4 - вызывает deleteOneUser")
    void operations_one_callsDeleteOneUser() {
        ConsoleApp spyApp = spy(consoleApp);

        doNothing().when(spyApp).deleteOneUser();

        spyApp.operations(4);

        verify(spyApp).deleteOneUser();

        verify(spyApp, never()).outOneUser();
        verify(spyApp, never()).outAllUsers();
        verify(spyApp, never()).inputUser();
        verify(spyApp, never()).updateUser();
    }

    @Test
    @DisplayName("5 - вызывает updateUser")
    void operations_one_callsUpdateUse() {
        ConsoleApp spyApp = spy(consoleApp);
        doNothing().when(spyApp).updateUser();

        spyApp.operations(5);

        verify(spyApp).updateUser();

        verify(spyApp, never()).outOneUser();
        verify(spyApp, never()).outAllUsers();
        verify(spyApp, never()).inputUser();
        verify(spyApp, never()).deleteOneUser();
    }

    @Test
    @DisplayName("Неправильный пункт меню просит ввести правильный")
    void operations_invalidMenuItem_printMessage() {
        ConsoleApp spyApp = spy(consoleApp);

        spyApp.operations(9);

        String output = outContent.toString();

        assertTrue(output.contains("Invalid menu item"));
    }


}
