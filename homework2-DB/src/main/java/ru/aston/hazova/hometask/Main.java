package ru.aston.hazova.hometask;

import ru.aston.hazova.hometask.console.ConsoleApp;
import ru.aston.hazova.hometask.util.HibernateUtil;

public class Main {
    public static void main(String[] args) {
        ConsoleApp app = new ConsoleApp();
        app.run();
        HibernateUtil.shutdown();
    }
}
