package ru.aston.hazova.hometask.dao;

import ru.aston.hazova.hometask.model.User;
import ru.aston.hazova.hometask.util.TransactionHelper;

import java.util.List;

public class UserDaoImpl implements UserDao{
    @Override
    public void save(User user) {
        TransactionHelper.executeTransactionWithoutResult(session -> session.persist(user));
    }

    @Override
    public void update(User user) {
        TransactionHelper.executeTransaction(session -> session.merge(user));
    }

    @Override
    public void delete(User user) {
        TransactionHelper.executeTransactionWithoutResult(session -> session.remove(user));
    }

    @Override
    public User findById(Long id) {
        return TransactionHelper.executeTransaction(session -> session.get(User.class, id));
    }

    @Override
    public List<User> findAll() {
        return TransactionHelper.executeTransaction(session ->
                session.createQuery("from User", User.class).list());
    }
}
