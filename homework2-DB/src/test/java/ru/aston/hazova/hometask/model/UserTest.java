package ru.aston.hazova.hometask.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UserTest {
    @Test
    @DisplayName("Проверка создания пользователя с корректными данными")
    void whenCreateUserWithValidData_thenUserCreated(){
        User user = new User("Anna", "anna@mail.com", 31);

        assertEquals("Anna", user.getName());
        assertEquals("anna@mail.com", user.getEmail());
        assertEquals(31, user.getAge());
    }

    @Test
    @DisplayName("Нельзя создать пользователя с пустым именем")
    void whenCreateUserWithEmptyName_thenThrowsException(){
        assertThrows(IllegalArgumentException.class,
                ()->new User("", "test", 10));
    }

    @Test
    @DisplayName("Нельзя создать пользователя с пустым email")
    void whenCreateUserWithEmptyEmail_thenThrowsException(){
        assertThrows(IllegalArgumentException.class,
                ()->new User("name", "", 10));
    }

    @Test
    @DisplayName("Нельзя создать пользователя с именем из пробелов")
    void whenCreateUserWithBlankName_thenThrowsException(){
        assertThrows(IllegalArgumentException.class,
                ()->new User("   ", "test", 10));
    }

    @Test
    @DisplayName("Нельзя создать пользователя с email из пробелов")
    void whenCreateUserWithBlankEmail_thenThrowsException(){
        assertThrows(IllegalArgumentException.class,
                ()->new User("name", "    ", 10));
    }

    @Test
    @DisplayName("Нельзя менять имя на пустое")
    void whenSetEmptyName_thenThrowsException(){
        User user = new User("Anna", "anna@mail.com", 31);
        assertThrows(IllegalArgumentException.class,
                ()->user.setName(""));
    }

    @Test
    @DisplayName("Нельзя менять email на пустое")
    void whenSetEmptyEmail_thenThrowsException(){
        User user = new User("Anna", "anna@mail.com", 31);
        assertThrows(IllegalArgumentException.class,
                ()->user.setEmail(""));
    }

    @Test
    @DisplayName("Пробелы по краям обрезаются")
    void whenSpaceInBeginOrEndName_thenTrim(){
        User user = new User("   Anna   ", "anna@mail.com", 31);
        assertEquals("Anna", user.getName());
    }
}
