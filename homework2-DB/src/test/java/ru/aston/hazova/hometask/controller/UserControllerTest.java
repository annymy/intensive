package ru.aston.hazova.hometask.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.aston.hazova.hometask.dto.UserDto;
import ru.aston.hazova.hometask.dto.UserRequestDto;
import ru.aston.hazova.hometask.service.UserService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    @DisplayName("GET /users возвращает список пользователей")
    void getAll_returnsList() throws Exception {
        UserDto dto = new UserDto();
        dto.setId(1L);
        dto.setName("Anna");
        dto.setEmail("anna@test.ru");
        dto.setAge(30);

        when(userService.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Anna"))
                .andExpect(jsonPath("$[0].email").value("anna@test.ru"));
    }

    @Test
    @DisplayName("GET /users/{id} возвращает нужного пользователя")
    void getByID_returnsUser() throws Exception {
        UserDto dto = new UserDto();
        dto.setId(1L);
        dto.setName("Anna");
        dto.setEmail("anna@test.ru");
        dto.setAge(30);

        when(userService.findById(1L)).thenReturn(dto);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Anna"))
                .andExpect(jsonPath("$.email").value("anna@test.ru"))
                .andExpect(jsonPath("$.age").value(30));
    }

    @Test
    @DisplayName("POST /users создаёт пользователя и возвращает 201")
    void create_returnsCreated() throws Exception {
        UserRequestDto request = new UserRequestDto();
        request.setName("Anna");
        request.setEmail("anna@test.ru");
        request.setAge(30);

        UserDto created = new UserDto();
        created.setId(1L);
        created.setName("Anna");
        created.setEmail("anna@test.ru");
        created.setAge(30);

        when(userService.create(any(UserRequestDto.class))).thenReturn(created);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Anna"));


    }

    @Test
    @DisplayName("GET /users/{id} возвращает 404, если пользователь не найден")
    void getById_notFound() throws Exception {
        when(userService.findById(99L)).thenThrow(new RuntimeException("User not found"));

        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE вызывает delete()")
    void delete_userDeleted() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).delete(1L);
    }

    @Test
    @DisplayName("PUT вызывает update(), возвращает обновленные данные")
    void put_userUpdated() throws Exception {

        UserRequestDto request = new UserRequestDto();
        request.setName("Anna");
        request.setEmail("anna@test.ru");
        request.setAge(30);

        UserDto user = new UserDto();
        user.setId(1L);
        user.setName("Anna");
        user.setEmail("anna@test.ru");
        user.setAge(30);


        when(userService.update(eq(1L), any(UserRequestDto.class))).thenReturn(user);

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Anna"))
                .andExpect(jsonPath("$.email").value("anna@test.ru"))
                .andExpect(jsonPath("$.age").value(30));

        verify(userService).update(eq(1L), any(UserRequestDto.class));

    }
}
