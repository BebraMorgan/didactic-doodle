package ru.calvian.totalcraft.lib.repository;

import org.hibernate.SessionFactory;
import ru.calvian.totalcraft.utils.HibernateExecutor;

public abstract class AbstractRepository {

    protected final HibernateExecutor db;

    protected AbstractRepository(SessionFactory sessionFactory) {
        this.db = new HibernateExecutor(sessionFactory);
    }
}