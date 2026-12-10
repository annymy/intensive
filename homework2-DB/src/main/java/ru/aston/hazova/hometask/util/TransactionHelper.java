package ru.aston.hazova.hometask.util;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.JDBCConnectionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.aston.hazova.hometask.exception.DataAccessException;

import java.util.function.Consumer;
import java.util.function.Function;

public class TransactionHelper {
    private static final Logger logger = LoggerFactory.getLogger(TransactionHelper.class);


    public static <T> T executeTransaction(Function<Session, T> action) throws DataAccessException {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            T result = action.apply(session);
            transaction.commit();
            return result;
        } catch (ConstraintViolationException e) {
            logger.error("Violation of DB constraint (uniqueness/NOT NULL): {}", e.getConstraintName());
            throw new DataAccessException("Database constraint violation: " + e.getConstraintName(), e);
        } catch (JDBCConnectionException e) {
            logger.error("Database connection error", e);
            throw new DataAccessException("Database connection error.", e);
        } catch (HibernateException e) {
            logger.error("Hibernate Error", e);
            throw new DataAccessException("Hibernate Error: " + e.getMessage(), e);
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            logger.error("An unexpected error occurred while executing a transaction.и", e);
            throw new RuntimeException("An unexpected error: " + e.getMessage(), e);
        }
    }

    public static void executeTransactionWithoutResult(Consumer<Session> action) throws DataAccessException {
        executeTransaction(session -> {
            action.accept(session);
            return null;
        });
    }
}
