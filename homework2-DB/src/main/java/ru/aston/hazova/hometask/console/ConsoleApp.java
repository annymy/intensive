package ru.aston.hazova.hometask.console;

import ru.aston.hazova.hometask.dao.UserDao;
import ru.aston.hazova.hometask.dao.UserDaoImpl;
import ru.aston.hazova.hometask.exception.DataAccessException;
import ru.aston.hazova.hometask.model.User;
import ru.aston.hazova.hometask.util.HibernateUtil;

import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    Menu menu;
    private final Scanner scanner;
    UserDao userDao;

    public ConsoleApp() {
        this(new Scanner(System.in));
    }

    public ConsoleApp(Scanner scanner) {
        this.menu = new Menu();
        this.scanner = scanner;
        userDao = new UserDaoImpl();
    }

    public ConsoleApp(Scanner scanner, UserDao userDao){
        this.menu = new Menu();
        this.scanner = scanner;
        this.userDao = userDao;
    }

    public ConsoleApp(Scanner scanner, UserDao userDao, Menu menu) {
        this.scanner = scanner;
        this.userDao = userDao;
        this.menu = menu;
    }

    public void run() {
        boolean running = true;

        while (running) {
            menu.printMenu();
            try {
                int answer = Integer.parseInt(scanner.nextLine());
                if (answer == 0) {
                    running = false;
                } else {
                    operations(answer);
                }
            } catch (NumberFormatException e) {
                System.out.println("Please, enter the number");
            }
        }
        scanner.close();
        HibernateUtil.shutdown();
    }

    void operations(int answer) {
        switch (answer) {
            case 1 -> inputUser();
            case 2 -> outOneUser();
            case 3 -> outAllUsers();
            case 4 -> deleteOneUser();
            case 5 -> updateUser();
            default -> System.out.println("Invalid menu item. Please try again");
        }
    }

    void inputUser() {
        System.out.println("Enter the name ...");
        String name = scanner.nextLine();
        while (name.trim().isEmpty()) {
            System.out.println("Name must not be empty. Try again:");
            name = scanner.nextLine();
        }
        System.out.println("Enter the email ...");
        String email = scanner.nextLine();
        while (email.trim().isEmpty()) {
            System.out.println("Email must not be empty. Try again:");
            email = scanner.nextLine();
        }
        System.out.println("Enter the age ...");
        int age;
        try {
            age = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Age must be Integer");
            return;
        }
        User user = new User(name, email, age);

        try {
            userDao.save(user);
            System.out.println("User save! ID " + user.getId());
        } catch (DataAccessException e){
            System.out.println("DB error " + e.getMessage());
        }

    }

    void outOneUser() {
        long id = enterId();

        try {
            User user = userDao.findById(id);

            if (user != null) {
                System.out.println("User find:");
                System.out.println(user);
            } else {
                System.out.println("User with ID " + id + " doesn`t find");
            }
        } catch (DataAccessException e){
            System.out.println("DB error " + e.getMessage());
        }
    }

    void outAllUsers() {
        try {
            List<User> users = userDao.findAll();
            if (users.isEmpty()) {
                System.out.println("List users is empty");
            } else {
                System.out.println("Users list:");
                for (User user : users) {
                    System.out.println(user);
                }
            }
        } catch (DataAccessException e){
            System.out.println("DB error " + e.getMessage());
        }
    }

    void deleteOneUser() {
        long id = enterId();

        try {
            User deleted = userDao.findById(id);
            if (deleted != null) {
                userDao.delete(deleted);
                System.out.println("User " + id + " was delete");
            } else {
                System.out.println("User with ID " + id + " doesn`t find");
            }
        } catch (DataAccessException e){
            System.out.println("DB error " + e.getMessage());
        }
    }

    void updateUser() {
        long id = enterId();

        try {
            User user = userDao.findById(id);
            if (user == null) {
                System.out.println("User with ID " + id + " doesn`t find");
                return;
            }

            System.out.println("Current user:");
            System.out.println(user);

            System.out.println("Enter new name ...");
            String name = scanner.nextLine();
            if (!name.isEmpty()) user.setName(name);

            System.out.println("Enter new email ...");
            String email = scanner.nextLine();
            if (!email.isEmpty()) user.setEmail(email);

            System.out.println("Enter new age ...");
            int age;
            try {
                String ageStr = scanner.nextLine();
                if (!ageStr.isEmpty()) {
                    age = Integer.parseInt(ageStr);
                    user.setAge(age);
                }
            } catch (NumberFormatException e) {
                System.out.println("Error, age must be integer.");
            }


            userDao.update(user);
            System.out.println("User " + id + " updated");
        } catch (DataAccessException e){
            System.out.println("DB error " + e.getMessage());
        }

    }

    private long enterId() {
        while (true) {
            System.out.println("Enter ID user ...");
            try {
                return Long.parseLong(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("ID must be number. Try again");
                return enterId();
            }
        }
    }
}
