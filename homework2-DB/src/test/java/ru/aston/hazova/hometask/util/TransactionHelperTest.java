package ru.aston.hazova.hometask.util;

import net.bytebuddy.implementation.bytecode.Throw;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.JDBCConnectionException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.hazova.hometask.exception.DataAccessException;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionHelperTest {
    @Mock
    SessionFactory sessionFactoryMock;

    @Mock
    Session sessionMock;

    @Mock
    Transaction transactionMock;

    MockedStatic<HibernateUtil> hibernateUtilMockedStatic;

    @BeforeEach
    void setUp(){
        when(sessionFactoryMock.openSession()).thenReturn(sessionMock);
        when(sessionMock.beginTransaction()).thenReturn(transactionMock);
        //when(transactionMock.isActive()).thenReturn(true);

        hibernateUtilMockedStatic = mockStatic(HibernateUtil.class);
        hibernateUtilMockedStatic.when(HibernateUtil::getSessionFactory).thenReturn(sessionFactoryMock);
    }

    @AfterEach
    void tearDown(){
        hibernateUtilMockedStatic.close();
    }

    @Test
    @DisplayName("При успешном выполнении вызывается commit")
    void executeTransaction_success_callsCommit(){
        Consumer<Session> action = session -> {};

        TransactionHelper.executeTransactionWithoutResult(action);

        verify(transactionMock).commit();
        verify(transactionMock, never()).rollback();
    }

    @Test
    @DisplayName("При ошибке действия rollback")
    void executeTransaction_exception_callsRollback(){
        when(transactionMock.isActive()).thenReturn(true);
        Consumer<Session> action = session -> {
            throw new RuntimeException("Test");
        };

        assertThrows(RuntimeException.class, () -> {
            TransactionHelper.executeTransactionWithoutResult(action);
        });

        verify(transactionMock).rollback();
        verify(transactionMock, never()).commit();
    }

    @Test
    @DisplayName("При ConstraintViolationException выбрасывается DataAccessException")
    void executeTransaction_constraintViolation_throwsDataAccessException() {
        Consumer<Session> action = session -> {
            throw new ConstraintViolationException("Test constraint", null, "test_sql");
        };

        assertThrows(DataAccessException.class, () -> {
            TransactionHelper.executeTransactionWithoutResult(action);
        });

        verify(transactionMock, never()).rollback();
        verify(transactionMock, never()).commit();
    }

}
