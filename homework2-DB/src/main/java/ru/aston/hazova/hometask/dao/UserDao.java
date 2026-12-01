package ru.aston.hazova.hometask.dao;

import ru.aston.hazova.hometask.model.User;

import java.util.List;

public interface UserDao {
    void save(User user);
    void update(User user);
    void delete(User user);
    User findById(Long id);
    List<User> findAll();
}
