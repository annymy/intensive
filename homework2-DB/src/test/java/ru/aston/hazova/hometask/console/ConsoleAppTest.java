package ru.aston.hazova.hometask.console;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.hazova.hometask.dao.UserDao;
import ru.aston.hazova.hometask.model.User;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ConsoleAppTest {
    @Mock
    private Scanner scanner;

    @Mock
    private UserDao userDao;

    ConsoleApp consoleApp;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() {
        consoleApp = new ConsoleApp(scanner, userDao);
        System.setOut(new PrintStream(outContent));
    }

    @Test
    @DisplayName("Вводимый пользователь будет сохранен")
    void inputUser_save_SaveUser(){
        when(scanner.nextLine())
                .thenReturn("Ivan")
                .thenReturn("ivan@gmail.com")
                .thenReturn("30");

        consoleApp.inputUser();

        verify(scanner, times(3)).nextLine();
        verify(userDao).save(any());

        String output = outContent.toString();

        assertTrue(output.contains("Enter the name"));
        assertTrue(output.contains("Enter the email"));
        assertTrue(output.contains("User save! ID"));
    }

    @Test
    @DisplayName("Пользователь сохраняется с теми данными, которые вводились")
    void inputUser_save_saveCorrectUser(){
        when(scanner.nextLine())
                .thenReturn("Ivan")
                .thenReturn("ivan@gmail.com")
                .thenReturn("30");

        consoleApp.inputUser();

        ArgumentCaptor<User> userArgumentCaptor = ArgumentCaptor.forClass(User.class);
        verify(userDao).save(userArgumentCaptor.capture());

        User savedUser = userArgumentCaptor.getValue();

        assertEquals("Ivan", savedUser.getName());
        assertEquals("ivan@gmail.com", savedUser.getEmail());
        assertEquals(30, savedUser.getAge());
    }

    @Test
    @DisplayName("Нельзя ввести пустое имя")
    void inputUser_withEmptyNameThenValidName_saveUser(){
        when(scanner.nextLine())
                .thenReturn("")
                .thenReturn("Ivan")
                .thenReturn("ivan@gmail.com")
                .thenReturn("30");

        consoleApp.inputUser();

        verify(scanner, times(4)).nextLine();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDao).save(captor.capture());

        assertEquals("Ivan", captor.getValue().getName());
    }

    @Test
    @DisplayName("Нельзя ввести пустой email")
    void inputUser_withEmptyEmailThenValidEmail_saveUser(){
        when(scanner.nextLine())
                .thenReturn("Ivan")
                .thenReturn("")
                .thenReturn("ivan@gmail.com")
                .thenReturn("30");

        consoleApp.inputUser();

        verify(scanner, times(4)).nextLine();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDao).save(captor.capture());

        assertEquals("ivan@gmail.com", captor.getValue().getEmail());
    }

    @Test
    @DisplayName("Возраст должен быть числом")
    void inputUser_withNonIntegerAge_notSaveUser(){
        when(scanner.nextLine())
                .thenReturn("Ivan")
                .thenReturn("ivan@gmail.com")
                .thenReturn("abc");

        consoleApp.inputUser();

        verify(scanner, times(3)).nextLine();

        verify(userDao, never()).save(any(User.class));

        String output = outContent.toString();

        assertTrue(output.contains("Age must be Integer"));
    }

    @Test
    @DisplayName("Можно вывести список пользователей на экран")
    void outAllUsers_outputListUsers(){
        User user1 = new User("user1", "mail1", 10);
        User user2 = new User("user2", "mail2", 10);

        when(userDao.findAll()).thenReturn(List.of(user1, user2));
        consoleApp.outAllUsers();
        verify(userDao).findAll();

        String output = outContent.toString();
        assertTrue(output.contains(user1.getName()));
        assertTrue(output.contains(user2.getName()));
        assertTrue(output.contains("Users list"));
    }

    @Test
    @DisplayName("Вывод на экран пустого списка - List users is empty")
    void emptyList_outAllUsers_ListUsersIsEmpty(){
        when(userDao.findAll()).thenReturn(List.of());
        consoleApp.outAllUsers();
        verify(userDao).findAll();

        String output = outContent.toString();
        assertTrue(output.contains("List users is empty"));
    }

    @Test
    @DisplayName("Поиск пользователя по ID - найден")
    void outOneUser_userExists_printsUser(){
        when(scanner.nextLine()).thenReturn("1");

        User user = new User("user1", "mail1", 10);
        when(userDao.findById(1L)).thenReturn(user);

        consoleApp.outOneUser();

        verify(userDao).findById(1L);

        String output = outContent.toString();
        assertTrue(output.contains(user.getName()));
        assertTrue(output.contains(user.getEmail()));
    }

    @Test
    @DisplayName("Если пользователя с ID не существует, он не будет выведен")
    void outOneUser_userNotFound_printsMessage(){
        when(scanner.nextLine()).thenReturn("99");

        when(userDao.findById(99L)).thenReturn(null);

        consoleApp.outOneUser();

        verify(userDao).findById(99L);

        String output = outContent.toString();
        assertTrue(output.contains("doesn`t find"));
    }

    @Test
    @DisplayName("Удаление пользователя по ID - найден")
    void deleteUser_userExists_printsIDUser(){
        when(scanner.nextLine()).thenReturn("1");

        User user = new User("user1", "mail1", 10);

        when(userDao.findById(1L)).thenReturn(user);

        consoleApp.deleteOneUser();

        verify(userDao).delete(any(User.class));

        String output = outContent.toString();
        assertTrue(output.contains("User 1 was delete"));
    }

    @Test
    @DisplayName("Если пользователя с ID не существует, он не будет удален")
    void deleteUser_userNotFound_printsMessage(){
        when(scanner.nextLine()).thenReturn("99");

        when(userDao.findById(99L)).thenReturn(null);

        consoleApp.deleteOneUser();

        verify(userDao, never()).delete(any(User.class));

        String output = outContent.toString();
        assertTrue(output.contains("doesn`t find"));
    }

    @Test
    @DisplayName("Если ввели некорректный ID, то нужно будет ввести его снова")
    void deleteUser_incorrectId_inputAgain(){
        when(scanner.nextLine())
                .thenReturn("abc")
                .thenReturn("1");

        User user = new User("user1", "mail1", 10);
        when(userDao.findById(1L)).thenReturn(user);

        consoleApp.deleteOneUser();

        verify(scanner, times(2)).nextLine();

        verify(userDao).findById(1L);

        verify(userDao).delete(user);

        String output = outContent.toString();
        assertTrue(output.contains("ID must be number. Try again"));
    }

    @Test
    @DisplayName("Обновление пользователя с валидными данными успешно")
    void updateUser_validData_userUpdated(){
        User oldUser = new User("OldName", "old@mail.ru", 30);
        User newUser = new User("NewName", "new@mail.ru", 20);

        when(scanner.nextLine())
                .thenReturn("1")
                .thenReturn(newUser.getName())
                .thenReturn(newUser.getEmail())
                .thenReturn(String.valueOf(newUser.getAge()));


        when(userDao.findById(1L)).thenReturn(oldUser);

        consoleApp.updateUser();

        verify(scanner, times(4)).nextLine();
        verify(userDao).findById(1L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDao).update(captor.capture());

        User updatedUser = captor.getValue();
        assertEquals("NewName", updatedUser.getName());
        assertEquals("new@mail.ru", updatedUser.getEmail());
        assertEquals(20, updatedUser.getAge());
    }

    @Test
    @DisplayName("Если пользователя не существует, то он не будет обновлен")
    void updateUser_invalidID_userNotUpdated(){
        when(scanner.nextLine())
                .thenReturn("1");

        when(userDao.findById(1L)).thenReturn(null);

        consoleApp.updateUser();

        String output = outContent.toString();
        assertTrue(output.contains("User with ID 1 doesn`t find"));
    }

    @Test
    @DisplayName("При обновлении можно оставить имя пользователя пустым, тогда останется старое значение")
    void updateUser_emptyName_userUpdated(){
        User oldUser = new User("OldName", "old@mail.ru", 30);

        when(scanner.nextLine())
                .thenReturn("1")
                .thenReturn("")
                .thenReturn("new@mail.ru")
                .thenReturn("20");


        when(userDao.findById(1L)).thenReturn(oldUser);

        consoleApp.updateUser();

        verify(scanner, times(4)).nextLine();
        verify(userDao).findById(1L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDao).update(captor.capture());

        User updatedUser = captor.getValue();
        assertEquals("OldName", updatedUser.getName());
        assertEquals("new@mail.ru", updatedUser.getEmail());
        assertEquals(20, updatedUser.getAge());
    }

    @Test
    @DisplayName("При обновлении можно оставить email пустым, тогда останется старое значение")
    void updateUser_emptyEmail_userUpdated(){
        User oldUser = new User("OldName", "old@mail.ru", 30);

        when(scanner.nextLine())
                .thenReturn("1")
                .thenReturn("NewName")
                .thenReturn("")
                .thenReturn("20");


        when(userDao.findById(1L)).thenReturn(oldUser);

        consoleApp.updateUser();

        verify(scanner, times(4)).nextLine();
        verify(userDao).findById(1L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDao).update(captor.capture());

        User updatedUser = captor.getValue();
        assertEquals("NewName", updatedUser.getName());
        assertEquals("old@mail.ru", updatedUser.getEmail());
        assertEquals(20, updatedUser.getAge());
    }

    @Test
    @DisplayName("При обновлении можно оставить возраст пустым, тогда останется старое значение")
    void updateUser_emptyAge_userUpdated(){
        User oldUser = new User("OldName", "old@mail.ru", 30);

        when(scanner.nextLine())
                .thenReturn("1")
                .thenReturn("NewName")
                .thenReturn("new@mail.ru")
                .thenReturn("");


        when(userDao.findById(1L)).thenReturn(oldUser);

        consoleApp.updateUser();

        verify(scanner, times(4)).nextLine();
        verify(userDao).findById(1L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDao).update(captor.capture());

        User updatedUser = captor.getValue();
        assertEquals("NewName", updatedUser.getName());
        assertEquals("new@mail.ru", updatedUser.getEmail());
        assertEquals(30, updatedUser.getAge());
    }

    @Test
    @DisplayName("При обновлении возраста нельзя вводить буквы вместо числа")
    void updateUser_stringAge_printMessage(){
        User oldUser = new User("OldName", "old@mail.ru", 30);

        when(scanner.nextLine())
                .thenReturn("1")
                .thenReturn("NewName")
                .thenReturn("new@mail.ru")
                .thenReturn("abc");


        when(userDao.findById(1L)).thenReturn(oldUser);

        consoleApp.updateUser();

        verify(scanner, times(4)).nextLine();
        verify(userDao).findById(1L);

        String outPut = outContent.toString();

        assertTrue(outPut.contains("Error, age must be integer."));
    }

}
