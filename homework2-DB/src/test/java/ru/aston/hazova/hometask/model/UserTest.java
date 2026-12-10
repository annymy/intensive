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
    @DisplayName("Нельзя менять email на пустое")
    void setEmail_withEmptyValue_throwsException(){
        User user = new User("Anna", "anna@mail.com", 31);
        assertThrows(IllegalArgumentException.class,
                ()->user.setEmail(""));
    }

    @Test
    @DisplayName("Пробелы по краям обрезаются")
    void setName_trimsLeadingAndTrailingSpaces(){
        User user = new User("   Anna   ", "anna@mail.com", 31);
        assertEquals("Anna", user.getName());
    }

}
