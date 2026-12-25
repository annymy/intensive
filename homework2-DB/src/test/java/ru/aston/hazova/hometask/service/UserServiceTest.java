package ru.aston.hazova.hometask.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import ru.aston.hazova.hometask.dto.UserDto;
import ru.aston.hazova.hometask.dto.UserRequestDto;
import ru.aston.hazova.hometask.event.UserEvent;
import ru.aston.hazova.hometask.model.User;
import ru.aston.hazova.hometask.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Mock
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Test
    @DisplayName("findAll returns List DTO")
    void findAll_returnsListOfDto(){
        User user1 = new User("user1", "mail1", 10);
        User user2 = new User("user2", "mail2", 20);

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        List<UserDto> result = userService.findAll();

        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getName());
        assertEquals("user2", result.get(1).getName());
    }

    @Test
    @DisplayName("FindById returns User, если пользователь найден")
    void findById_userFound_returnsUser(){
        User user = new User("Name", "mail", 10);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDto result = userService.findById(1L);

        assertEquals("Name", result.getName());
        assertEquals("mail", result.getEmail());
    }

    @Test
    @DisplayName("FindById returns Null, если пользователь не найден")
    void findById_userNotFound_throwsException(){
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                ()-> userService.findById(1L));

        assertTrue(ex.getMessage().contains("User not found"));
    }

    @Test
    @DisplayName("Create сохраняет пользователя, возвращает dto")
    void create_saveUser_returnsDto(){
        UserRequestDto request = new UserRequestDto();
        request.setName("Name");
        request.setEmail("Email");
        request.setAge(20);

        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDto result = userService.create(request);

        assertEquals("Name", result.getName());
        assertEquals("Email", result.getEmail());

        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Update обновляет пользователя, возвращает dto")
    void update_updateUser_returnsDto(){
        User oldUser = new User("OldName", "oldMail", 10);

        when(userRepository.findById(1L)).thenReturn(Optional.of(oldUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserRequestDto request = new UserRequestDto();
        request.setName("newName");
        request.setEmail("newMail");
        request.setAge(20);

        UserDto result = userService.update(1L, request);

        assertEquals("newName", result.getName());
        assertEquals("newMail", result.getEmail());
        assertEquals(20, result.getAge());
        verify(userRepository).save(oldUser);
    }

    @Test
    @DisplayName("Update бросает исключение, если пользователь не найден")
    void update_userNotFound_throwsException(){
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        UserRequestDto request = new UserRequestDto();

        assertThrows(RuntimeException.class,
                ()->userService.update(1L, request));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Delete вызывает deleteById")
    void delete_callsDeleteById(){
        User user = new User("Name", "mail", 10);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        userService.delete(1L);

        verify(userRepository).deleteById(1L);
        verify(kafkaTemplate).send(eq("user-events"), any(UserEvent.class));
    }
}
