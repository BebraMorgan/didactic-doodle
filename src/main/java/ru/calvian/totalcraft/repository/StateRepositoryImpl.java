package ru.calvian.totalcraft.repository;

import org.hibernate.*;
import ru.calvian.totalcraft.lib.repository.StateRepository;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.model.State;

import java.util.List;
import java.util.Optional;


import ru.calvian.totalcraft.lib.repository.AbstractRepository;

public class StateRepositoryImpl extends AbstractRepository implements StateRepository {

    public StateRepositoryImpl(SessionFactory sessionFactory) {
        super(sessionFactory);
    }

    @Override
    public State save(State state) {
        return db.execute(session -> session.merge(state));
    }

    @Override
    public Optional<State> findById(Long id) {
        return db.query(session ->
                Optional.ofNullable(session.get(State.class, id))
        );
    }

    @Override
    public Optional<State> findByName(String name) {
        return db.query(session ->
                session.createQuery(
                                "FROM State WHERE LOWER(name) = LOWER(:name)", State.class)
                        .setParameter("name", name)
                        .uniqueResultOptional()
        );
    }

    @Override
    public List<State> findAll() {
        return db.query(session ->
                session.createQuery("FROM State", State.class).list()
        );
    }

    public List<State> findAllWithCitiesAndProvinces() {
        return db.query(session ->
                session.createQuery(
                        "SELECT DISTINCT s FROM State s LEFT JOIN FETCH s.cities LEFT JOIN FETCH s.provinces",
                        State.class
                ).list()
        );
    }

    @Override
    public Optional<State> findByLeader(GamePlayer leader) {
        return db.query(session ->
                session.createQuery("FROM State s WHERE s.leader = :leader", State.class)
                        .setParameter("leader", leader)
                        .uniqueResultOptional()
        );
    }

    @Override
    public void delete(Long id) {
        db.execute(session -> {
            State state = session.get(State.class, id);
            if (state != null) session.remove(state);
            return null;
        });
    }

    @Override
    public boolean existsByName(String name) {
        return db.query(session -> {
            Long count = session.createQuery(
                            "SELECT COUNT(s) FROM State s WHERE LOWER(s.name) = LOWER(:name)", Long.class)
                    .setParameter("name", name)
                    .uniqueResult();

            return count != null && count > 0;
        });
    }

    @Override
    public long count() {
        return db.query(session -> {
            Long count = session.createQuery("SELECT COUNT(s) FROM State s", Long.class)
                    .uniqueResult();
            return count != null ? count : 0;
        });
    }
}