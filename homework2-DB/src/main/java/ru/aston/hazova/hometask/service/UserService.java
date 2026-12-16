package ru.aston.hazova.hometask.service;

import org.springframework.stereotype.Service;
import ru.aston.hazova.hometask.dto.UserDto;
import ru.aston.hazova.hometask.dto.UserRequestDto;
import ru.aston.hazova.hometask.model.User;
import ru.aston.hazova.hometask.repository.UserRepository;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserDto> findAll(){
        return userRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public UserDto findById(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found " + id));
        return toDto(user);
    }

    public UserDto create(UserRequestDto dto){
        User user = new User(dto.getName(), dto.getEmail(), dto.getAge());
        userRepository.save(user);
        return toDto(user);
    }

    public void delete(Long id){
        userRepository.deleteById(id);
    }

    public UserDto update(Long id, UserRequestDto newDto){
        User oldUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found " + id));

        oldUser.setName(newDto.getName());
        oldUser.setEmail(newDto.getEmail());
        oldUser.setAge(newDto.getAge());

        userRepository.save(oldUser);

        return toDto(oldUser);
    }

    private UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setAge(user.getAge());
        return dto;
    }
}
