package ru.calvian.totalcraft.utils;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.function.Function;

public class HibernateExecutor {

    private final SessionFactory sessionFactory;

    public HibernateExecutor(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Для операций с транзакцией (save, update, delete)
     */
    public <T> T execute(Function<Session, T> action) {
        Transaction tx = null;

        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            T result = action.apply(session);

            tx.commit();
            return result;

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Hibernate execution failed", e);
        }
    }

    /**
     * Для read-only операций
     */
    public <T> T query(Function<Session, T> action) {
        try (Session session = sessionFactory.openSession()) {
            return action.apply(session);
        }
    }
}