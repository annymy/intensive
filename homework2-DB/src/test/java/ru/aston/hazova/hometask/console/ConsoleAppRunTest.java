package ru.aston.hazova.hometask.console;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.hazova.hometask.dao.UserDao;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ConsoleAppRunTest {
    ConsoleApp consoleApp;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    @Mock
    private Scanner scanner;

    @Mock
    private UserDao userDao;

    @Mock
    Menu menu;

    @BeforeEach
    void setUp() {
        consoleApp = new ConsoleApp(scanner, userDao, menu);
        System.setOut(new PrintStream(outContent));
    }

    @Test
    @DisplayName("0 закрывает программу")
    void run_inputZero_appClosed(){
        when(scanner.nextLine()).thenReturn("0");

        consoleApp.run();

        verify(menu, times(1)).printMenu();
        verify(scanner, times(1)).nextLine();
        verify(scanner).close();
    }

    @Test
    @DisplayName("Выбор действия, затем выход")
    void run_inputCommandMenu_makeCommand(){
        when(scanner.nextLine())
                .thenReturn("3")
                .thenReturn("0");
        when(userDao.findAll()).thenReturn(List.of());

        consoleApp.run();

        verify(scanner, times(2)).nextLine();
        verify(userDao).findAll();
        verify(menu, times(2)).printMenu();
    }

    @Test
    @DisplayName("При некорректном вводе программа не падает, просит повторить ввод")
    void run_invalidInput_printsErrorAndContinues(){
        when(scanner.nextLine())
                .thenReturn("abc")
                .thenReturn("0");

        consoleApp.run();

        verify(scanner, times(2)).nextLine();

        String output = outContent.toString();

        assertTrue(output.contains("Please, enter the number"));
    }
}
