package ru.aston.hazova.hometask.dao;

import org.junit.jupiter.api.*;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import ru.aston.hazova.hometask.exception.DataAccessException;
import ru.aston.hazova.hometask.model.User;
import ru.aston.hazova.hometask.util.HibernateUtil;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserDaoTest {

    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:16");
    static UserDao userDao;

    @BeforeAll
    static void startContainer(){
        postgreSQLContainer.start();

        Configuration configuration = new Configuration();

        configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        configuration.setProperty("hibernate.connection.url", postgreSQLContainer.getJdbcUrl());
        configuration.setProperty("hibernate.connection.username", postgreSQLContainer.getUsername());
        configuration.setProperty("hibernate.connection.password", postgreSQLContainer.getPassword());
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");

        configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");

        configuration.addAnnotatedClass(User.class);

        SessionFactory sessionFactory = configuration.buildSessionFactory();

        HibernateUtil.setSessionFactory(sessionFactory);

        userDao = new UserDaoImpl();
    }

    @BeforeEach
    void cleanTable() throws Exception{
        List<User> users = userDao.findAll();
        for(User user:users){
            userDao.delete(user);
        }
    }

    @AfterAll
    static void stopContainer(){
        HibernateUtil.shutdown();
        postgreSQLContainer.stop();
    }

    @Test
    @DisplayName("Мы можем найти юзера по ID")
    void inputValidID_findById_returnsValidUser(){
        User user = new User("Anna", "anna@gmail.com", 35);
        userDao.save(user);

        assertNotNull(user.getId(), "ID должен быть присвоен после сохранения");

        User found = userDao.findById(user.getId());
        assertNotNull(found, "Пользователь должен быть найден");

        assertEquals(user.getName(), found.getName());
        assertEquals(user.getEmail(), found.getEmail());
        assertEquals(user.getAge(), found.getAge());
    }

    @Test
    @DisplayName("Мы можем получить список всех пользователей нашей БД")
    void findAll_returnsListOfAllUsers(){
        User user1 = new User("user1", "email1", 20);
        User user2 = new User("user2", "email2", 20);
        User user3 = new User("user3", "email3", 20);

        userDao.save(user1);
        userDao.save(user2);
        userDao.save(user3);

        List<User> users = userDao.findAll();

        assertEquals(3, users.size());
    }

    @Test
    @DisplayName("Мы можем обновить данные юзера")
    void oldUser_updateUser_oldUserWithNewData(){
        User oldUser = new User("user1", "email1", 20);
        userDao.save(oldUser);

        oldUser.setName("newName");
        oldUser.setEmail("newEmail");
        oldUser.setAge(30);
        userDao.update(oldUser);

        User newUser = userDao.findById(oldUser.getId());

        assertEquals("newName", newUser.getName());
        assertEquals("newEmail", newUser.getEmail());
        assertEquals(30, newUser.getAge());
    }

    @Test
    @DisplayName("Мы можем удалять юзеров по ID")
    void inputValidID_deleteById_DBCleanedIt(){
        User user1 = new User("user1", "email1", 20);
        User user2 = new User("user2", "email2", 20);
        User user3 = new User("user3", "email3", 20);

        userDao.save(user1);
        userDao.save(user2);
        userDao.save(user3);

        long id = user2.getId();
        long size = userDao.findAll().size();

        userDao.delete(user2);

        assertEquals(size-1, userDao.findAll().size());
        assertNull(userDao.findById(id));
    }

    @Test
    @DisplayName("Поле email должно быть уникальным")
    void userWithEmail_addUserWithSameEmail_ThrowsException(){
        User user1 = new User("user1", "email1", 20);
        userDao.save(user1);
        User user2 = new User("user2", "email1", 20);

        assertThrows(DataAccessException.class,
                ()->userDao.save(user2));
    }

    @Test
    @DisplayName("Если искать по несуществующему ID, то будет возвращено null")
    void tableUsers_findByIncorrectId_ReturnsNull(){
        User user1 = new User("user1", "email1", 20);
        userDao.save(user1);
        assertNull(userDao.findById(user1.getId()+1));
    }
}
