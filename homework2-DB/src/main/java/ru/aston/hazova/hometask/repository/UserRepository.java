package ru.aston.hazova.hometask.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.aston.hazova.hometask.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
