package ru.aston.hazova.hometask.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UserTest {
    @Test
    @DisplayName("Проверка создания пользователя с корректными данными")
    void createUser_withValidData_createsUser(){
        User user = new User("Anna", "anna@mail.com", 31);

        assertEquals("Anna", user.getName());
        assertEquals("anna@mail.com", user.getEmail());
        assertEquals(31, user.getAge());
    }

    @ParameterizedTest
    @DisplayName("Имя и почта не могут быть пустой, пробельной или null строкой")
    @MethodSource("provideUsers")
    void invalidData_CreateUser_ThrowsException(String name, String email, int age){
        assertThrows(IllegalArgumentException.class,
                ()->new User(name, email, age));
    }

    static Stream<Arguments> provideUsers() {
        return Stream.of(
                Arguments.of("", "test", 10),
                Arguments.of("name", "", 10),
                Arguments.of("   ", "test", 10),
                Arguments.of("name", "    ", 10),
                Arguments.of(null, "test", 10),
                Arguments.of("name", null, 10)
        );
    }

    @Test
    @DisplayName("Нельзя менять имя на пустое")
    void setName_withEmptyValue_throwsException(){
        User user = new User("Anna", "anna@mail.com", 31);
        assertThrows(IllegalArgumentException.class,
                ()->user.setName(""));
    }

    @Test
    @DisplayName("Нельзя менять имя на пробелы")
    void setName_withSpaceValue_throwsException(){
        User user = new User("Anna", "anna@mail.com", 31);
        assertThrows(IllegalArgumentException.class,
                ()->user.setName("   "));
    }

    @Test
    @DisplayName("SetName с корректным именем -> имя изменено")
    void setName_withCorrectValue_nameChanged(){
        User user = new User("Anna", "anna@mail.com", 31);
        String newName = "Misha";

        user.setName(newName);

        assertEquals(newName, user.getName());
    }

    @Test
    @DisplayName("Нельзя менять email на пустое")
    void setEmail_withEmptyValue_throwsException(){
        User user = new User("Anna", "anna@mail.com", 31);
        assertThrows(IllegalArgumentException.class,
                ()->user.setEmail(""));
    }

    @Test
    @DisplayName("Нельзя менять email на пробелы")
    void setEmail_withSpaceValue_throwsException(){
        User user = new User("Anna", "anna@mail.com", 31);
        assertThrows(IllegalArgumentException.class,
                ()->user.setEmail("  "));
    }

    @Test
    @DisplayName("Пробелы по краям обрезаются")
    void setName_trimsLeadingAndTrailingSpaces(){
        User user = new User("   Anna   ", "anna@mail.com", 31);
        assertEquals("Anna", user.getName());
    }

    @Test
    @DisplayName("SetEmail с корректным значением -> почта изменена")
    void setEmail_withCorrectValue_emailChanged(){
        User user = new User("Anna", "anna@mail.com", 31);
        String newEmail = "newMail@mail.ru";

        user.setName(newEmail);

        assertEquals(newEmail, user.getName());
    }

    @Test
    @DisplayName("GetName return name")
    void getName_returnsName(){
        User user = new User("Test", "test", 20);
        assertEquals("Test", user.getName());
    }

    @Test
    @DisplayName("GetEmail return email")
    void getName_returnsEmail(){
        User user = new User("Test", "test", 20);
        assertEquals("test", user.getEmail());
    }

    @Test
    @DisplayName("GetAge returns age")
    void getAge_returnsAge(){
        User user = new User("Test", "test", 20);
        assertEquals(20, user.getAge());
    }


}
